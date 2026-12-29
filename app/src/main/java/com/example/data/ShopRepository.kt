package com.example.data

import android.content.Context
import android.net.Uri
import com.example.i18n.AppLanguage
import com.example.util.BackupJsonHelper
import com.example.util.FormatUtils
import com.example.util.ImageCompressor
import com.example.util.KhataImageCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class ShopRepository(private val context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val txDao = db.transactionDao()
    private val staffDao = db.staffDao()
    private val photoDao = db.khataPhotoDao()
    private val dailyCashDao = db.dailyCashDao()
    private val partyDao = db.partyDao()
    private val deviceDao = db.shopDeviceDao()
    val prefs = ShopPreferences(context)
    val syncClient = FirestoreRestSyncClient(context)
    private val syncMutex = Mutex()

    val allTransactions: Flow<List<TransactionEntity>> = txDao.observeAllActive()
    val allStaff: Flow<List<StaffEntity>> = staffDao.observeAllActive()
    val allPhotos: Flow<List<KhataPhotoEntity>> = photoDao.observeAllActive()
    val allDailyCash: Flow<List<DailyCashEntity>> = dailyCashDao.observeAllActive()
    val allParties: Flow<List<PartyEntity>> = partyDao.observeAllActive()
    val allDevices: Flow<List<ShopDeviceEntity>> = deviceDao.observeAllActive()
    val prefsFlow: Flow<ShopPrefsState> = prefs.state

    suspend fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)

    suspend fun unlock(name: String) = prefs.unlockSession(name)

    suspend fun lock(fromRemoteChange: Boolean = false) = prefs.lockSession(fromRemoteChange)

    suspend fun updateUserName(name: String) = prefs.updateUserName(name)

    suspend fun updatePassword(newPassword: String): Boolean {
        val now = System.currentTimeMillis()
        val hash = FormatUtils.sha256(newPassword)
        prefs.updatePasswordHash(hash, now)
        val config = prefs.state.first().firebaseConfig
        return if (config != null && config.isValid) {
            syncClient.pushPasswordHash(config, hash, now)
        } else {
            true
        }
    }

    suspend fun addTransaction(
        date: String,
        type: TransactionType,
        amount: Double,
        note: String,
        staff: StaffEntity? = null,
        addedBy: String,
        itemsJson: String? = null,
        addedByDeviceId: String? = null,
    ) {
        val now = System.currentTimeMillis()
        txDao.upsert(
            TransactionEntity(
                syncId = UUID.randomUUID().toString(),
                date = date,
                monthKey = FormatUtils.monthFromDate(date),
                type = type.code,
                amount = amount,
                note = note.trim(),
                staffSyncId = staff?.syncId,
                staffName = staff?.name,
                addedBy = addedBy.ifBlank { "Staff" },
                timestamp = now,
                updatedAt = now,
                isDeleted = false,
                itemsJson = itemsJson,
                addedByDeviceId = addedByDeviceId?.takeIf { it.isNotBlank() },
            )
        )
    }

    suspend fun updateTransaction(
        existing: TransactionEntity,
        newDate: String,
        newAmount: Double,
        newNote: String,
        newType: TransactionType? = null,
        newItemsJson: String? = existing.itemsJson,
    ) {
        val now = System.currentTimeMillis()
        txDao.upsert(
            existing.copy(
                date = newDate,
                monthKey = FormatUtils.monthFromDate(newDate),
                type = newType?.code ?: existing.type,
                amount = newAmount,
                note = newNote.trim(),
                updatedAt = now,
                isDeleted = false,
                itemsJson = newItemsJson,
            )
        )
    }

    suspend fun deleteTransaction(syncId: String) {
        txDao.softDelete(syncId)
    }

    suspend fun upsertStaff(
        existingSyncId: String? = null,
        name: String,
        phone: String,
        role: String,
        monthlySalary: Double,
    ) {
        val now = System.currentTimeMillis()
        val existing = existingSyncId?.let { staffDao.getById(it) }
        staffDao.upsert(
            StaffEntity(
                syncId = existing?.syncId ?: UUID.randomUUID().toString(),
                name = name.trim(),
                phone = phone.trim(),
                role = role.trim(),
                monthlySalary = monthlySalary,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
                isDeleted = false,
            )
        )
    }

    suspend fun deleteStaff(syncId: String) {
        staffDao.softDelete(syncId)
    }

    suspend fun saveKhataPhoto(
        date: String,
        sourceUri: Uri,
        addedBy: String,
        cloudinaryCloudName: String,
        cloudinaryPreset: String,
    ): KhataPhotoEntity {
        val syncId = UUID.randomUUID().toString()
        val compressedFile = ImageCompressor.compressAndSave(context, sourceUri, syncId)
        val remoteUrl = if (cloudinaryCloudName.isNotBlank() && cloudinaryPreset.isNotBlank()) {
            ImageCompressor.uploadToCloudinary(
                httpClient = syncClient.httpClient,
                file = compressedFile,
                cloudName = cloudinaryCloudName,
                uploadPreset = cloudinaryPreset,
            )
        } else null

        val now = System.currentTimeMillis()
        val entity = KhataPhotoEntity(
            syncId = syncId,
            date = date,
            monthKey = FormatUtils.monthFromDate(date),
            localPath = compressedFile.absolutePath,
            remoteUrl = remoteUrl,
            addedBy = addedBy.ifBlank { "Staff" },
            timestamp = now,
            updatedAt = now,
            isDeleted = false,
        )
        photoDao.upsert(entity)
        return entity
    }

    suspend fun deleteKhataPhoto(syncId: String) = withContext(Dispatchers.IO) {
        photoDao.softDelete(syncId)
        KhataImageCache.evictBySyncId(syncId)
    }

    suspend fun setDailyCash(date: String, amount: Double, updatedBy: String) {
        val now = System.currentTimeMillis()
        dailyCashDao.upsert(
            DailyCashEntity(
                date = date,
                amount = amount,
                updatedBy = updatedBy.ifBlank { "Staff" },
                updatedAt = now,
                isDeleted = false,
            )
        )
    }

    suspend fun addParty(name: String): PartyEntity {
        val trimmed = name.trim()
        val now = System.currentTimeMillis()
        val existing = partyDao.getAllIncludingDeleted()
            .firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
        val entity = if (existing != null) {
            existing.copy(
                name = trimmed,
                updatedAt = now,
                isDeleted = false,
            )
        } else {
            PartyEntity(
                syncId = UUID.randomUUID().toString(),
                name = trimmed,
                createdAt = now,
                updatedAt = now,
                isDeleted = false,
            )
        }
        partyDao.upsert(entity)
        return entity
    }

    suspend fun deleteParty(syncId: String) {
        partyDao.softDelete(syncId)
    }

    suspend fun ensureCurrentDevice(userName: String, forceHeartbeat: Boolean = false): ShopDeviceEntity =
        withContext(Dispatchers.IO) {
            val devId = prefs.getOrCreateDeviceId()
            val model = ShopPreferences.getDeviceModelName()
            val now = System.currentTimeMillis()
            val existing = deviceDao.getById(devId)
            val resolvedName = userName.trim().ifBlank { existing?.userName.orEmpty().ifBlank { "Shop User" } }
            val needsUpdate = existing == null ||
                existing.isDeleted ||
                existing.userName != resolvedName ||
                existing.deviceModel != model ||
                forceHeartbeat ||
                (now - existing.lastActiveAt) > 5 * 60_000L

            if (needsUpdate) {
                val updated = ShopDeviceEntity(
                    deviceId = devId,
                    userName = resolvedName,
                    deviceModel = model,
                    photoBase64 = existing?.photoBase64,
                    lastActiveAt = now,
                    isActive = true,
                    updatedAt = now,
                    isDeleted = false,
                )
                deviceDao.upsert(updated)
                updated
            } else {
                existing!!
            }
        }

    suspend fun updateDeviceLabel(deviceId: String, newName: String, isCurrentDevice: Boolean) =
        withContext(Dispatchers.IO) {
            val trimmed = newName.trim()
            if (trimmed.isEmpty()) return@withContext
            val now = System.currentTimeMillis()
            val existing = deviceDao.getById(deviceId)
            val model = existing?.deviceModel?.ifBlank { ShopPreferences.getDeviceModelName() }
                ?: ShopPreferences.getDeviceModelName()
            val updated = ShopDeviceEntity(
                deviceId = deviceId,
                userName = trimmed,
                deviceModel = model,
                photoBase64 = existing?.photoBase64,
                lastActiveAt = if (isCurrentDevice) now else (existing?.lastActiveAt ?: now),
                isActive = existing?.isActive ?: true,
                updatedAt = now,
                isDeleted = false,
            )
            deviceDao.upsert(updated)
            if (isCurrentDevice) {
                prefs.updateUserName(trimmed)
            }
        }

    suspend fun updateDevicePhoto(deviceId: String, photoUri: Uri, isCurrentDevice: Boolean): Boolean =
        withContext(Dispatchers.IO) {
            val base64 = ImageCompressor.compressProfilePhotoToBase64(context, photoUri, targetSizePx = 200)
                ?: return@withContext false
            val now = System.currentTimeMillis()
            val existing = deviceDao.getById(deviceId)
            val curName = prefs.state.first().userName.ifBlank { "Shop User" }
            val updated = ShopDeviceEntity(
                deviceId = deviceId,
                userName = existing?.userName?.ifBlank { curName } ?: curName,
                deviceModel = existing?.deviceModel?.ifBlank { ShopPreferences.getDeviceModelName() }
                    ?: ShopPreferences.getDeviceModelName(),
                photoBase64 = base64,
                lastActiveAt = if (isCurrentDevice) now else (existing?.lastActiveAt ?: now),
                isActive = existing?.isActive ?: true,
                updatedAt = now,
                isDeleted = false,
            )
            KhataImageCache.evictAvatar(deviceId)
            deviceDao.upsert(updated)
            true
        }

    suspend fun deleteDevice(deviceId: String) = withContext(Dispatchers.IO) {
        KhataImageCache.evictAvatar(deviceId)
        deviceDao.softDelete(deviceId)
    }

    suspend fun syncWithCloud(silent: Boolean = false): CloudSyncResult = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            val currentPrefs = prefs.state.first()
            val config = currentPrefs.firebaseConfig
                ?: return@withLock CloudSyncResult(success = false, errorMessage = "No Firebase config")

            // Keep current device record registered with throttled heartbeat
            if (currentPrefs.isUnlocked) {
                ensureCurrentDevice(currentPrefs.userName, forceHeartbeat = false)
            }

            val result = syncClient.syncAll(
                config = config,
                localPasswordHash = currentPrefs.passwordHash,
                localPasswordUpdatedAt = currentPrefs.passwordUpdatedAt,
                localStaff = staffDao.getAllIncludingDeleted(),
                localTransactions = txDao.getAllIncludingDeleted(),
                localPhotos = photoDao.getAllIncludingDeleted(),
                localDailyCash = dailyCashDao.getAllIncludingDeleted(),
                localParties = partyDao.getAllIncludingDeleted(),
                localDevices = deviceDao.getAllIncludingDeleted(),
            )

            if (result.success) {
                val hasDataChanges = result.mergedStaff.isNotEmpty() ||
                    result.mergedTransactions.isNotEmpty() ||
                    result.mergedPhotos.isNotEmpty() ||
                    result.mergedDailyCash.isNotEmpty() ||
                    result.mergedParties.isNotEmpty() ||
                    result.mergedDevices.isNotEmpty()

                if (result.mergedStaff.isNotEmpty()) staffDao.upsertAll(result.mergedStaff)
                if (result.mergedTransactions.isNotEmpty()) txDao.upsertAll(result.mergedTransactions)
                if (result.mergedPhotos.isNotEmpty()) photoDao.upsertAll(result.mergedPhotos)
                if (result.mergedDailyCash.isNotEmpty()) dailyCashDao.upsertAll(result.mergedDailyCash)
                if (result.mergedParties.isNotEmpty()) partyDao.upsertAll(result.mergedParties)
                if (result.mergedDevices.isNotEmpty()) deviceDao.upsertAll(result.mergedDevices)

                // Auto-lock if shop password changed on another connected device
                val remotePassDiffers = !result.remotePasswordHash.isNullOrBlank() &&
                    result.remotePasswordHash != currentPrefs.passwordHash &&
                    (result.remotePasswordUpdatedAt >= currentPrefs.passwordUpdatedAt || currentPrefs.passwordUpdatedAt == 0L)
                val remotePassTsNewer = result.remotePasswordHash == currentPrefs.passwordHash &&
                    result.remotePasswordUpdatedAt > currentPrefs.passwordUpdatedAt

                if (remotePassDiffers) {
                    prefs.updatePasswordHash(result.remotePasswordHash!!, result.remotePasswordUpdatedAt)
                    if (currentPrefs.isUnlocked) {
                        prefs.lockSession(fromRemotePasswordChange = true)
                    }
                } else if (remotePassTsNewer) {
                    prefs.updatePasswordHash(currentPrefs.passwordHash, result.remotePasswordUpdatedAt)
                }

                // Skip DataStore write on no-op silent background polls to prevent redundant root recompositions
                if (!silent || hasDataChanges || remotePassDiffers || remotePassTsNewer || currentPrefs.lastSyncTimestamp == 0L) {
                    prefs.updateLastSyncTimestamp(System.currentTimeMillis())
                }
            }
            result
        }
    }

    suspend fun exportBackupFile(): File = withContext(Dispatchers.IO) {
        val json = BackupJsonHelper.buildBackupJson(
            staff = staffDao.getAllIncludingDeleted(),
            transactions = txDao.getAllIncludingDeleted(),
            photos = photoDao.getAllIncludingDeleted(),
            dailyCash = dailyCashDao.getAllIncludingDeleted(),
            parties = partyDao.getAllIncludingDeleted(),
            devices = deviceDao.getAllIncludingDeleted(),
        )
        BackupJsonHelper.writeExportFile(context, json)
    }

    suspend fun importBackupJson(rawJson: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val parsed = BackupJsonHelper.parseBackupJson(context, rawJson)
            if (parsed.staff.isNotEmpty()) staffDao.upsertAll(parsed.staff)
            if (parsed.transactions.isNotEmpty()) txDao.upsertAll(parsed.transactions)
            if (parsed.photos.isNotEmpty()) photoDao.upsertAll(parsed.photos)
            if (parsed.dailyCash.isNotEmpty()) dailyCashDao.upsertAll(parsed.dailyCash)
            if (parsed.parties.isNotEmpty()) partyDao.upsertAll(parsed.parties)
            if (parsed.devices.isNotEmpty()) deviceDao.upsertAll(parsed.devices)
            true
        } catch (_: Exception) {
            false
        }
    }
}
