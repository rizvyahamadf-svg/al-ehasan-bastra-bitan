package com.example.data

import android.content.Context
import com.example.util.ImageCompressor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class CloudSyncResult(
    val success: Boolean,
    val remotePasswordHash: String? = null,
    val remotePasswordUpdatedAt: Long = 0L,
    val mergedStaff: List<StaffEntity> = emptyList(),
    val mergedTransactions: List<TransactionEntity> = emptyList(),
    val mergedPhotos: List<KhataPhotoEntity> = emptyList(),
    val mergedDailyCash: List<DailyCashEntity> = emptyList(),
    val mergedParties: List<PartyEntity> = emptyList(),
    val mergedDevices: List<ShopDeviceEntity> = emptyList(),
    val errorMessage: String? = null,
)

class FirestoreRestSyncClient(private val context: Context) {

    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .writeTimeout(18, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    private fun baseUrl(config: FirebaseWebConfig): String =
        "https://firestore.googleapis.com/v1/projects/${config.projectId.trim()}/databases/(default)/documents"

    private fun extractFirestoreError(code: Int, rawBody: String): String {
        val trimmed = rawBody.trim()
        val parsed = try {
            val errObj = JSONObject(trimmed).optJSONObject("error")
            val status = errObj?.optString("status").orEmpty()
            val message = errObj?.optString("message").orEmpty()
            listOf(status, message).filter { it.isNotBlank() }.joinToString(": ")
        } catch (_: Exception) {
            trimmed.take(180)
        }
        return if (parsed.isNotBlank()) "HTTP $code ($parsed)" else "HTTP $code"
    }

    private fun isMissingDatabase404(rawBody: String): Boolean {
        val lower = rawBody.lowercase()
        return lower.contains("database (default) does not exist") ||
            lower.contains("project ") && lower.contains("does not exist")
    }

    suspend fun pushPasswordHash(
        config: FirebaseWebConfig,
        passwordHash: String,
        updatedAt: Long,
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            pushPasswordHashOrThrow(config, passwordHash, updatedAt)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun pushPasswordHashOrThrow(
        config: FirebaseWebConfig,
        passwordHash: String,
        updatedAt: Long,
    ) {
        val fields = JSONObject()
            .put("passwordHash", strField(passwordHash))
            .put("updatedAt", intField(updatedAt))
        val body = JSONObject().put("fields", fields).toString()
        val url = "${baseUrl(config)}/shop_config/security?key=${config.apiKey.trim()}"
        val req = Request.Builder().url(url).patch(body.toRequestBody(jsonMedia)).build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string().orEmpty()
                throw IllegalStateException("shop_config/security PATCH ${extractFirestoreError(resp.code, errBody)}")
            }
        }
    }

    suspend fun syncAll(
        config: FirebaseWebConfig,
        localPasswordHash: String,
        localPasswordUpdatedAt: Long,
        localStaff: List<StaffEntity>,
        localTransactions: List<TransactionEntity>,
        localPhotos: List<KhataPhotoEntity>,
        localDailyCash: List<DailyCashEntity>,
        localParties: List<PartyEntity>,
        localDevices: List<ShopDeviceEntity>,
    ): CloudSyncResult = withContext(Dispatchers.IO) {
        try {
            // 1. Check remote password config at shop_config/security (cross-device auto-lock)
            val remoteSec = fetchDocument(config, "shop_config/security")
            var remoteHash: String? = null
            var remoteHashUpdatedAt = 0L
            if (remoteSec != null) {
                val fields = remoteSec.optJSONObject("fields")
                remoteHash = fields?.optStringVal("passwordHash")
                remoteHashUpdatedAt = fields?.optLongVal("updatedAt") ?: 0L
                if (remoteHash.isNullOrBlank()) {
                    val ts = if (localPasswordUpdatedAt > 0L) localPasswordUpdatedAt else System.currentTimeMillis()
                    pushPasswordHashOrThrow(config, localPasswordHash, ts)
                    remoteHash = localPasswordHash
                    remoteHashUpdatedAt = ts
                } else if (remoteHash != localPasswordHash && localPasswordUpdatedAt > remoteHashUpdatedAt) {
                    // Local password was changed more recently (e.g., while offline) — push it up
                    pushPasswordHashOrThrow(config, localPasswordHash, localPasswordUpdatedAt)
                    remoteHash = localPasswordHash
                    remoteHashUpdatedAt = localPasswordUpdatedAt
                }
            } else {
                // Seed shop_config/security on first-ever cloud connect
                val ts = if (localPasswordUpdatedAt > 0L) localPasswordUpdatedAt else System.currentTimeMillis()
                pushPasswordHashOrThrow(config, localPasswordHash, ts)
                remoteHash = localPasswordHash
                remoteHashUpdatedAt = ts
            }

            // 2. Sync Staff
            val remoteStaffDocs = listCollection(config, "staff")
            val remoteStaffMap = remoteStaffDocs.mapNotNull { doc ->
                val id = docIdFromName(doc.optString("name"))
                val f = doc.optJSONObject("fields") ?: return@mapNotNull null
                id to StaffEntity(
                    syncId = id,
                    name = f.optStringVal("name").orEmpty(),
                    phone = f.optStringVal("phone").orEmpty(),
                    role = f.optStringVal("role").orEmpty(),
                    monthlySalary = f.optDoubleVal("monthlySalary"),
                    createdAt = f.optLongVal("createdAt"),
                    updatedAt = f.optLongVal("updatedAt"),
                    isDeleted = f.optBoolVal("isDeleted"),
                )
            }.toMap()

            val staffToUpsertLocal = mutableListOf<StaffEntity>()
            val localStaffMap = localStaff.associateBy { it.syncId }
            for (local in localStaff) {
                val remote = remoteStaffMap[local.syncId]
                if (remote == null || local.updatedAt > remote.updatedAt) {
                    patchDocument(config, "staff/${local.syncId}", staffToFields(local))
                } else if (remote.updatedAt > local.updatedAt) {
                    staffToUpsertLocal.add(remote)
                }
            }
            for ((id, remote) in remoteStaffMap) {
                if (id !in localStaffMap) {
                    staffToUpsertLocal.add(remote)
                }
            }

            // 3. Sync Transactions
            val remoteTxDocs = listCollection(config, "transactions")
            val remoteTxMap = remoteTxDocs.mapNotNull { doc ->
                val id = docIdFromName(doc.optString("name"))
                val f = doc.optJSONObject("fields") ?: return@mapNotNull null
                id to TransactionEntity(
                    syncId = id,
                    date = f.optStringVal("date").orEmpty(),
                    monthKey = f.optStringVal("monthKey").orEmpty(),
                    type = f.optStringVal("type") ?: TransactionType.EXPENSE_GENERAL.code,
                    amount = f.optDoubleVal("amount"),
                    note = f.optStringVal("note").orEmpty(),
                    staffSyncId = f.optStringVal("staffSyncId")?.takeIf { it.isNotEmpty() },
                    staffName = f.optStringVal("staffName")?.takeIf { it.isNotEmpty() },
                    addedBy = f.optStringVal("addedBy").orEmpty(),
                    timestamp = f.optLongVal("timestamp"),
                    updatedAt = f.optLongVal("updatedAt"),
                    isDeleted = f.optBoolVal("isDeleted"),
                    itemsJson = f.optStringVal("itemsJson")?.takeIf { it.isNotEmpty() },
                    addedByDeviceId = f.optStringVal("addedByDeviceId")?.takeIf { it.isNotEmpty() },
                )
            }.toMap()

            val txToUpsertLocal = mutableListOf<TransactionEntity>()
            val localTxMap = localTransactions.associateBy { it.syncId }
            for (local in localTransactions) {
                val remote = remoteTxMap[local.syncId]
                if (remote == null || local.updatedAt > remote.updatedAt) {
                    patchDocument(config, "transactions/${local.syncId}", txToFields(local))
                } else if (remote.updatedAt > local.updatedAt) {
                    txToUpsertLocal.add(remote)
                }
            }
            for ((id, remote) in remoteTxMap) {
                if (id !in localTxMap) {
                    txToUpsertLocal.add(remote)
                }
            }

            // 4. Sync Khata Photos
            val remotePhotoDocs = listCollection(config, "khata_photos")
            val remotePhotoMap = remotePhotoDocs.mapNotNull { doc ->
                val id = docIdFromName(doc.optString("name"))
                val f = doc.optJSONObject("fields") ?: return@mapNotNull null
                val remoteUrl = f.optStringVal("remoteUrl")?.takeIf { it.isNotEmpty() }
                val base64 = f.optStringVal("imageBase64")?.takeIf { it.isNotEmpty() }
                id to Triple(
                    KhataPhotoEntity(
                        syncId = id,
                        date = f.optStringVal("date").orEmpty(),
                        monthKey = f.optStringVal("monthKey").orEmpty(),
                        localPath = "",
                        remoteUrl = remoteUrl,
                        addedBy = f.optStringVal("addedBy").orEmpty(),
                        timestamp = f.optLongVal("timestamp"),
                        updatedAt = f.optLongVal("updatedAt"),
                        isDeleted = f.optBoolVal("isDeleted"),
                    ),
                    base64,
                    remoteUrl,
                )
            }.toMap()

            val photosToUpsertLocal = mutableListOf<KhataPhotoEntity>()
            val localPhotoMap = localPhotos.associateBy { it.syncId }
            for (local in localPhotos) {
                val remoteEntry = remotePhotoMap[local.syncId]
                val localMissing = local.localPath.isBlank() || !File(local.localPath).exists()
                if (remoteEntry == null || local.updatedAt > remoteEntry.first.updatedAt) {
                    val base64 = if (local.remoteUrl.isNullOrBlank() && !local.isDeleted && !localMissing) {
                        ImageCompressor.encodeFileToBase64(File(local.localPath))
                    } else null
                    patchDocument(config, "khata_photos/${local.syncId}", photoToFields(local, base64))
                } else if (remoteEntry.first.updatedAt > local.updatedAt || (!remoteEntry.first.isDeleted && localMissing && remoteEntry.second != null)) {
                    val r = remoteEntry.first
                    val savedPath = if (!r.isDeleted && localMissing && remoteEntry.second != null) {
                        ImageCompressor.decodeBase64ToFile(context, r.syncId, remoteEntry.second!!)?.absolutePath.orEmpty()
                    } else local.localPath
                    photosToUpsertLocal.add(r.copy(localPath = savedPath))
                }
            }
            for ((id, triple) in remotePhotoMap) {
                if (id !in localPhotoMap) {
                    val r = triple.first
                    val savedPath = if (!r.isDeleted && triple.second != null) {
                        ImageCompressor.decodeBase64ToFile(context, r.syncId, triple.second!!)?.absolutePath.orEmpty()
                    } else ""
                    photosToUpsertLocal.add(r.copy(localPath = savedPath))
                }
            }

            // 5. Sync Daily Cash (Sabek Cash per date: daily_cash/{date})
            val remoteCashDocs = listCollection(config, "daily_cash")
            val remoteCashMap = remoteCashDocs.mapNotNull { doc ->
                val id = docIdFromName(doc.optString("name"))
                val f = doc.optJSONObject("fields") ?: return@mapNotNull null
                val date = f.optStringVal("date")?.takeIf { it.isNotBlank() } ?: id
                date to DailyCashEntity(
                    date = date,
                    amount = f.optDoubleVal("amount"),
                    updatedBy = f.optStringVal("updatedBy").orEmpty(),
                    updatedAt = f.optLongVal("updatedAt"),
                    isDeleted = f.optBoolVal("isDeleted"),
                )
            }.toMap()

            val cashToUpsertLocal = mutableListOf<DailyCashEntity>()
            val localCashMap = localDailyCash.associateBy { it.date }
            for (local in localDailyCash) {
                val remote = remoteCashMap[local.date]
                if (remote == null || local.updatedAt > remote.updatedAt) {
                    patchDocument(config, "daily_cash/${local.date}", dailyCashToFields(local))
                } else if (remote.updatedAt > local.updatedAt) {
                    cashToUpsertLocal.add(remote)
                }
            }
            for ((date, remote) in remoteCashMap) {
                if (date !in localCashMap) {
                    cashToUpsertLocal.add(remote)
                }
            }

            // 6. Sync Custom Parties (parties/{syncId})
            val remotePartyDocs = listCollection(config, "parties")
            val remotePartyMap = remotePartyDocs.mapNotNull { doc ->
                val id = docIdFromName(doc.optString("name"))
                val f = doc.optJSONObject("fields") ?: return@mapNotNull null
                val name = f.optStringVal("name").orEmpty()
                if (name.isBlank()) return@mapNotNull null
                id to PartyEntity(
                    syncId = id,
                    name = name,
                    createdAt = f.optLongVal("createdAt"),
                    updatedAt = f.optLongVal("updatedAt"),
                    isDeleted = f.optBoolVal("isDeleted"),
                )
            }.toMap()

            val partiesToUpsertLocal = mutableListOf<PartyEntity>()
            val localPartyMap = localParties.associateBy { it.syncId }
            for (local in localParties) {
                val remote = remotePartyMap[local.syncId]
                if (remote == null || local.updatedAt > remote.updatedAt) {
                    patchDocument(config, "parties/${local.syncId}", partyToFields(local))
                } else if (remote.updatedAt > local.updatedAt) {
                    partiesToUpsertLocal.add(remote)
                }
            }
            for ((id, remote) in remotePartyMap) {
                if (id !in localPartyMap) {
                    partiesToUpsertLocal.add(remote)
                }
            }

            // 7. Sync Logged-in Shop Devices (shop_devices/{deviceId})
            val remoteDeviceDocs = listCollection(config, "shop_devices")
            val remoteDeviceMap = remoteDeviceDocs.mapNotNull { doc ->
                val id = docIdFromName(doc.optString("name"))
                val f = doc.optJSONObject("fields") ?: return@mapNotNull null
                val devId = f.optStringVal("deviceId")?.takeIf { it.isNotBlank() } ?: id
                devId to ShopDeviceEntity(
                    deviceId = devId,
                    userName = f.optStringVal("userName").orEmpty(),
                    deviceModel = f.optStringVal("deviceModel").orEmpty(),
                    photoBase64 = f.optStringVal("photoBase64")?.takeIf { it.isNotEmpty() },
                    lastActiveAt = f.optLongVal("lastActiveAt"),
                    isActive = if (f.has("isActive")) f.optBoolVal("isActive") else true,
                    updatedAt = f.optLongVal("updatedAt"),
                    isDeleted = f.optBoolVal("isDeleted"),
                )
            }.toMap()

            val devicesToUpsertLocal = mutableListOf<ShopDeviceEntity>()
            val localDeviceMap = localDevices.associateBy { it.deviceId }
            for (local in localDevices) {
                val remote = remoteDeviceMap[local.deviceId]
                if (remote == null || local.updatedAt > remote.updatedAt) {
                    patchDocument(config, "shop_devices/${local.deviceId}", deviceToFields(local))
                } else if (remote.updatedAt > local.updatedAt) {
                    devicesToUpsertLocal.add(remote)
                }
            }
            for ((id, remote) in remoteDeviceMap) {
                if (id !in localDeviceMap) {
                    devicesToUpsertLocal.add(remote)
                }
            }

            CloudSyncResult(
                success = true,
                remotePasswordHash = remoteHash,
                remotePasswordUpdatedAt = remoteHashUpdatedAt,
                mergedStaff = staffToUpsertLocal,
                mergedTransactions = txToUpsertLocal,
                mergedPhotos = photosToUpsertLocal,
                mergedDailyCash = cashToUpsertLocal,
                mergedParties = partiesToUpsertLocal,
                mergedDevices = devicesToUpsertLocal,
            )
        } catch (e: Exception) {
            val detail = e.message?.takeIf { it.isNotBlank() } ?: e::class.java.simpleName
            CloudSyncResult(success = false, errorMessage = detail)
        }
    }

    private fun fetchDocument(config: FirebaseWebConfig, docPath: String): JSONObject? {
        val url = "${baseUrl(config)}/$docPath?key=${config.apiKey.trim()}"
        val req = Request.Builder().url(url).get().build()
        return httpClient.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            when {
                resp.code == 404 && !isMissingDatabase404(raw) -> null
                resp.isSuccessful -> JSONObject(raw)
                else -> throw IllegalStateException("$docPath GET ${extractFirestoreError(resp.code, raw)}")
            }
        }
    }

    private fun listCollection(config: FirebaseWebConfig, collection: String): List<JSONObject> {
        val out = mutableListOf<JSONObject>()
        var pageToken: String? = null
        do {
            val tokenParam = if (pageToken != null) "&pageToken=$pageToken" else ""
            val url = "${baseUrl(config)}/$collection?pageSize=200$tokenParam&key=${config.apiKey.trim()}"
            val req = Request.Builder().url(url).get().build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (resp.code == 404 && !isMissingDatabase404(raw)) return emptyList()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("$collection LIST ${extractFirestoreError(resp.code, raw)}")
                }
                val json = JSONObject(raw)
                val arr: JSONArray? = json.optJSONArray("documents")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        out.add(arr.getJSONObject(i))
                    }
                }
                pageToken = json.optString("nextPageToken", "").takeIf { it.isNotBlank() }
            }
        } while (pageToken != null)
        return out
    }

    private fun patchDocument(config: FirebaseWebConfig, docPath: String, fields: JSONObject): Boolean {
        val url = "${baseUrl(config)}/$docPath?key=${config.apiKey.trim()}"
        val body = JSONObject().put("fields", fields).toString()
        val req = Request.Builder().url(url).patch(body.toRequestBody(jsonMedia)).build()
        return httpClient.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("$docPath PATCH ${extractFirestoreError(resp.code, raw)}")
            }
            true
        }
    }

    private fun staffToFields(s: StaffEntity) = JSONObject()
        .put("name", strField(s.name))
        .put("phone", strField(s.phone))
        .put("role", strField(s.role))
        .put("monthlySalary", doubleField(s.monthlySalary))
        .put("createdAt", intField(s.createdAt))
        .put("updatedAt", intField(s.updatedAt))
        .put("isDeleted", boolField(s.isDeleted))

    private fun txToFields(t: TransactionEntity) = JSONObject().apply {
        put("date", strField(t.date))
        put("monthKey", strField(t.monthKey))
        put("type", strField(t.type))
        put("amount", doubleField(t.amount))
        put("note", strField(t.note))
        put("staffSyncId", strField(t.staffSyncId.orEmpty()))
        put("staffName", strField(t.staffName.orEmpty()))
        put("addedBy", strField(t.addedBy))
        put("timestamp", intField(t.timestamp))
        put("updatedAt", intField(t.updatedAt))
        put("isDeleted", boolField(t.isDeleted))
        put("itemsJson", strField(t.itemsJson.orEmpty()))
        put("addedByDeviceId", strField(t.addedByDeviceId.orEmpty()))
    }

    private fun photoToFields(p: KhataPhotoEntity, base64: String?) = JSONObject().apply {
        put("date", strField(p.date))
        put("monthKey", strField(p.monthKey))
        put("remoteUrl", strField(p.remoteUrl.orEmpty()))
        put("addedBy", strField(p.addedBy))
        put("timestamp", intField(p.timestamp))
        put("updatedAt", intField(p.updatedAt))
        put("isDeleted", boolField(p.isDeleted))
        if (!base64.isNullOrBlank()) {
            put("imageBase64", strField(base64))
        }
    }

    private fun dailyCashToFields(c: DailyCashEntity) = JSONObject()
        .put("date", strField(c.date))
        .put("amount", doubleField(c.amount))
        .put("updatedBy", strField(c.updatedBy))
        .put("updatedAt", intField(c.updatedAt))
        .put("isDeleted", boolField(c.isDeleted))

    private fun partyToFields(p: PartyEntity) = JSONObject()
        .put("name", strField(p.name))
        .put("createdAt", intField(p.createdAt))
        .put("updatedAt", intField(p.updatedAt))
        .put("isDeleted", boolField(p.isDeleted))

    private fun deviceToFields(d: ShopDeviceEntity) = JSONObject()
        .put("deviceId", strField(d.deviceId))
        .put("userName", strField(d.userName))
        .put("deviceModel", strField(d.deviceModel))
        .put("photoBase64", strField(d.photoBase64.orEmpty()))
        .put("lastActiveAt", intField(d.lastActiveAt))
        .put("isActive", boolField(d.isActive))
        .put("updatedAt", intField(d.updatedAt))
        .put("isDeleted", boolField(d.isDeleted))

    private fun docIdFromName(fullName: String): String = fullName.substringAfterLast('/')

    private fun strField(v: String) = JSONObject().put("stringValue", v)
    private fun intField(v: Long) = JSONObject().put("integerValue", v.toString())
    private fun doubleField(v: Double) = JSONObject().put("doubleValue", v)
    private fun boolField(v: Boolean) = JSONObject().put("booleanValue", v)

    private fun JSONObject.optStringVal(key: String): String? =
        optJSONObject(key)?.takeIf { it.has("stringValue") }?.optString("stringValue")

    private fun JSONObject.optLongVal(key: String): Long {
        val obj = optJSONObject(key) ?: return 0L
        return obj.optString("integerValue", "0").toLongOrNull() ?: 0L
    }

    private fun JSONObject.optDoubleVal(key: String): Double {
        val obj = optJSONObject(key) ?: return 0.0
        return when {
            obj.has("doubleValue") -> obj.optDouble("doubleValue", 0.0)
            obj.has("integerValue") -> obj.optString("integerValue", "0").toDoubleOrNull() ?: 0.0
            else -> 0.0
        }
    }

    private fun JSONObject.optBoolVal(key: String): Boolean =
        optJSONObject(key)?.optBoolean("booleanValue", false) ?: false
}
