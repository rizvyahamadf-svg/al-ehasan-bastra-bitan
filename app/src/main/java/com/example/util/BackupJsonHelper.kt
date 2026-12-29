package com.example.util

import android.content.Context
import com.example.data.DailyCashEntity
import com.example.data.KhataPhotoEntity
import com.example.data.PartyEntity
import com.example.data.ShopDeviceEntity
import com.example.data.StaffEntity
import com.example.data.TransactionEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class ParsedBackup(
    val staff: List<StaffEntity>,
    val transactions: List<TransactionEntity>,
    val photos: List<KhataPhotoEntity>,
    val dailyCash: List<DailyCashEntity> = emptyList(),
    val parties: List<PartyEntity> = emptyList(),
    val devices: List<ShopDeviceEntity> = emptyList(),
)

object BackupJsonHelper {
    fun buildBackupJson(
        staff: List<StaffEntity>,
        transactions: List<TransactionEntity>,
        photos: List<KhataPhotoEntity>,
        dailyCash: List<DailyCashEntity> = emptyList(),
        parties: List<PartyEntity> = emptyList(),
        devices: List<ShopDeviceEntity> = emptyList(),
    ): String {
        val root = JSONObject()
        root.put("app", "Al-Ehasan Bastra Bitan")
        root.put("version", 4)
        root.put("exportedAt", System.currentTimeMillis())

        val staffArr = JSONArray()
        staff.forEach { s ->
            staffArr.put(
                JSONObject()
                    .put("syncId", s.syncId)
                    .put("name", s.name)
                    .put("phone", s.phone)
                    .put("role", s.role)
                    .put("monthlySalary", s.monthlySalary)
                    .put("createdAt", s.createdAt)
                    .put("updatedAt", s.updatedAt)
                    .put("isDeleted", s.isDeleted)
            )
        }
        root.put("staff", staffArr)

        val txArr = JSONArray()
        transactions.forEach { t ->
            txArr.put(
                JSONObject()
                    .put("syncId", t.syncId)
                    .put("date", t.date)
                    .put("monthKey", t.monthKey)
                    .put("type", t.type)
                    .put("amount", t.amount)
                    .put("note", t.note)
                    .put("staffSyncId", t.staffSyncId ?: "")
                    .put("staffName", t.staffName ?: "")
                    .put("addedBy", t.addedBy)
                    .put("timestamp", t.timestamp)
                    .put("updatedAt", t.updatedAt)
                    .put("isDeleted", t.isDeleted)
                    .put("itemsJson", t.itemsJson ?: "")
                    .put("addedByDeviceId", t.addedByDeviceId ?: "")
            )
        }
        root.put("transactions", txArr)

        val photoArr = JSONArray()
        photos.forEach { p ->
            val obj = JSONObject()
                .put("syncId", p.syncId)
                .put("date", p.date)
                .put("monthKey", p.monthKey)
                .put("remoteUrl", p.remoteUrl ?: "")
                .put("addedBy", p.addedBy)
                .put("timestamp", p.timestamp)
                .put("updatedAt", p.updatedAt)
                .put("isDeleted", p.isDeleted)
            if (!p.isDeleted && p.localPath.isNotBlank()) {
                val base64 = ImageCompressor.encodeFileToBase64(File(p.localPath))
                if (base64 != null) obj.put("imageBase64", base64)
            }
            photoArr.put(obj)
        }
        root.put("khataPhotos", photoArr)

        val cashArr = JSONArray()
        dailyCash.forEach { c ->
            cashArr.put(
                JSONObject()
                    .put("date", c.date)
                    .put("amount", c.amount)
                    .put("updatedBy", c.updatedBy)
                    .put("updatedAt", c.updatedAt)
                    .put("isDeleted", c.isDeleted)
            )
        }
        root.put("dailyCash", cashArr)

        val partyArr = JSONArray()
        parties.forEach { p ->
            partyArr.put(
                JSONObject()
                    .put("syncId", p.syncId)
                    .put("name", p.name)
                    .put("createdAt", p.createdAt)
                    .put("updatedAt", p.updatedAt)
                    .put("isDeleted", p.isDeleted)
            )
        }
        root.put("parties", partyArr)

        val deviceArr = JSONArray()
        devices.forEach { d ->
            deviceArr.put(
                JSONObject()
                    .put("deviceId", d.deviceId)
                    .put("userName", d.userName)
                    .put("deviceModel", d.deviceModel)
                    .put("photoBase64", d.photoBase64 ?: "")
                    .put("lastActiveAt", d.lastActiveAt)
                    .put("isActive", d.isActive)
                    .put("updatedAt", d.updatedAt)
                    .put("isDeleted", d.isDeleted)
            )
        }
        root.put("shopDevices", deviceArr)

        return root.toString(2)
    }

    fun parseBackupJson(context: Context, rawJson: String): ParsedBackup {
        val root = JSONObject(rawJson)

        val staffList = mutableListOf<StaffEntity>()
        val staffArr = root.optJSONArray("staff") ?: JSONArray()
        for (i in 0 until staffArr.length()) {
            val o = staffArr.getJSONObject(i)
            staffList.add(
                StaffEntity(
                    syncId = o.getString("syncId"),
                    name = o.optString("name"),
                    phone = o.optString("phone"),
                    role = o.optString("role"),
                    monthlySalary = o.optDouble("monthlySalary", 0.0),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                    isDeleted = o.optBoolean("isDeleted", false),
                )
            )
        }

        val txList = mutableListOf<TransactionEntity>()
        val txArr = root.optJSONArray("transactions") ?: JSONArray()
        for (i in 0 until txArr.length()) {
            val o = txArr.getJSONObject(i)
            txList.add(
                TransactionEntity(
                    syncId = o.getString("syncId"),
                    date = o.optString("date"),
                    monthKey = o.optString("monthKey"),
                    type = o.optString("type"),
                    amount = o.optDouble("amount", 0.0),
                    note = o.optString("note"),
                    staffSyncId = o.optString("staffSyncId").takeIf { it.isNotBlank() },
                    staffName = o.optString("staffName").takeIf { it.isNotBlank() },
                    addedBy = o.optString("addedBy"),
                    timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                    isDeleted = o.optBoolean("isDeleted", false),
                    itemsJson = o.optString("itemsJson").takeIf { it.isNotBlank() },
                    addedByDeviceId = o.optString("addedByDeviceId").takeIf { it.isNotBlank() },
                )
            )
        }

        val photoList = mutableListOf<KhataPhotoEntity>()
        val photoArr = root.optJSONArray("khataPhotos") ?: JSONArray()
        for (i in 0 until photoArr.length()) {
            val o = photoArr.getJSONObject(i)
            val syncId = o.getString("syncId")
            val isDeleted = o.optBoolean("isDeleted", false)
            val base64 = o.optString("imageBase64").takeIf { it.isNotBlank() }
            val localPath = if (!isDeleted && base64 != null) {
                ImageCompressor.decodeBase64ToFile(context, syncId, base64)?.absolutePath.orEmpty()
            } else ""
            photoList.add(
                KhataPhotoEntity(
                    syncId = syncId,
                    date = o.optString("date"),
                    monthKey = o.optString("monthKey"),
                    localPath = localPath,
                    remoteUrl = o.optString("remoteUrl").takeIf { it.isNotBlank() },
                    addedBy = o.optString("addedBy"),
                    timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                    isDeleted = isDeleted,
                )
            )
        }

        val cashList = mutableListOf<DailyCashEntity>()
        val cashArr = root.optJSONArray("dailyCash") ?: JSONArray()
        for (i in 0 until cashArr.length()) {
            val o = cashArr.getJSONObject(i)
            val date = o.optString("date")
            if (date.isNotBlank()) {
                cashList.add(
                    DailyCashEntity(
                        date = date,
                        amount = o.optDouble("amount", 0.0),
                        updatedBy = o.optString("updatedBy"),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                        isDeleted = o.optBoolean("isDeleted", false),
                    )
                )
            }
        }

        val partyList = mutableListOf<PartyEntity>()
        val partyArr = root.optJSONArray("parties") ?: JSONArray()
        for (i in 0 until partyArr.length()) {
            val o = partyArr.getJSONObject(i)
            val syncId = o.optString("syncId")
            val name = o.optString("name")
            if (syncId.isNotBlank() && name.isNotBlank()) {
                partyList.add(
                    PartyEntity(
                        syncId = syncId,
                        name = name,
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                        isDeleted = o.optBoolean("isDeleted", false),
                    )
                )
            }
        }

        val deviceList = mutableListOf<ShopDeviceEntity>()
        val deviceArr = root.optJSONArray("shopDevices") ?: JSONArray()
        for (i in 0 until deviceArr.length()) {
            val o = deviceArr.getJSONObject(i)
            val devId = o.optString("deviceId")
            if (devId.isNotBlank()) {
                deviceList.add(
                    ShopDeviceEntity(
                        deviceId = devId,
                        userName = o.optString("userName"),
                        deviceModel = o.optString("deviceModel"),
                        photoBase64 = o.optString("photoBase64").takeIf { it.isNotBlank() },
                        lastActiveAt = o.optLong("lastActiveAt", System.currentTimeMillis()),
                        isActive = o.optBoolean("isActive", true),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                        isDeleted = o.optBoolean("isDeleted", false),
                    )
                )
            }
        }

        return ParsedBackup(staffList, txList, photoList, cashList, partyList, deviceList)
    }

    fun writeExportFile(context: Context, json: String): File {
        val dir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val file = File(dir, "AlEhasan_Backup_${FormatUtils.todayIso()}.json")
        file.writeText(json, Charsets.UTF_8)
        return file
    }
}
