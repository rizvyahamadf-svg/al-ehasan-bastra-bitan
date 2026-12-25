package com.example.data

import android.content.Context
import android.net.Uri
import com.example.i18n.AppLanguage
import com.example.util.BackupJsonHelper
import com.example.util.FormatUtils
import com.example.util.ImageCompressor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.util.UUID

class ShopRepository(private val context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val txDao = db.transactionDao()
    private val staffDao = db.staffDao()
    private val photoDao = db.khataPhotoDao()
    private val dailyCashDao = db.dailyCashDao()
    val prefs = ShopPreferences(context)
    val syncClient = FirestoreRestSyncClient(context)
    private val syncMutex = Mutex()

    val allTransactions: Flow<List<TransactionEntity>> = txDao.observeAllActive()
    val allStaff: Flow<List<StaffEntity>> = staffDao.observeAllActive()
    val allPhotos: Flow<List<KhataPhotoEntity>> = photoDao.observeAllActive()
    val allDailyCash: Flow<List<DailyCashEntity>> = dailyCashDao.observeAllActive()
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

    suspend fun deleteKhataPhoto(syncId: String) {
        photoDao.softDelete(syncId)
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

    suspend fun syncWithCloud(): CloudSyncResult = syncMutex.withLock {
        val currentPrefs = prefs.state.first()
        val config = currentPrefs.firebaseConfig
            ?: return@withLock CloudSyncResult(success = false, errorMessage = "No Firebase config")

        val result = syncClient.syncAll(
            config = config,
            localPasswordHash = currentPrefs.passwordHash,
            localPasswordUpdatedAt = currentPrefs.passwordUpdatedAt,
            localStaff = staffDao.getAllIncludingDeleted(),
            localTransactions = txDao.getAllIncludingDeleted(),
            localPhotos = photoDao.getAllIncludingDeleted(),
            localDailyCash = dailyCashDao.getAllIncludingDeleted(),
        )

        if (result.success) {
            if (result.mergedStaff.isNotEmpty()) staffDao.upsertAll(result.mergedStaff)
            if (result.mergedTransactions.isNotEmpty()) txDao.upsertAll(result.mergedTransactions)
            if (result.mergedPhotos.isNotEmpty()) photoDao.upsertAll(result.mergedPhotos)
            if (result.mergedDailyCash.isNotEmpty()) dailyCashDao.upsertAll(result.mergedDailyCash)
            prefs.updateLastSyncTimestamp(System.currentTimeMillis())

            // Auto-lock if shop password changed on another connected device
            if (!result.remotePasswordHash.isNullOrBlank() &&
                result.remotePasswordHash != currentPrefs.passwordHash &&
                (result.remotePasswordUpdatedAt >= currentPrefs.passwordUpdatedAt || currentPrefs.passwordUpdatedAt == 0L)
            ) {
                prefs.updatePasswordHash(result.remotePasswordHash, result.remotePasswordUpdatedAt)
                if (currentPrefs.isUnlocked) {
                    prefs.lockSession(fromRemotePasswordChange = true)
                }
            } else if (result.remotePasswordHash == currentPrefs.passwordHash &&
                result.remotePasswordUpdatedAt > currentPrefs.passwordUpdatedAt
            ) {
                prefs.updatePasswordHash(currentPrefs.passwordHash, result.remotePasswordUpdatedAt)
            }
        }
        result
    }

    suspend fun exportBackupFile(): File {
        val json = BackupJsonHelper.buildBackupJson(
            staff = staffDao.getAllIncludingDeleted(),
            transactions = txDao.getAllIncludingDeleted(),
            photos = photoDao.getAllIncludingDeleted(),
            dailyCash = dailyCashDao.getAllIncludingDeleted(),
        )
        return BackupJsonHelper.writeExportFile(context, json)
    }

    suspend fun importBackupJson(rawJson: String): Boolean {
        return try {
            val parsed = BackupJsonHelper.parseBackupJson(context, rawJson)
            if (parsed.staff.isNotEmpty()) staffDao.upsertAll(parsed.staff)
            if (parsed.transactions.isNotEmpty()) txDao.upsertAll(parsed.transactions)
            if (parsed.photos.isNotEmpty()) photoDao.upsertAll(parsed.photos)
            if (parsed.dailyCash.isNotEmpty()) dailyCashDao.upsertAll(parsed.dailyCash)
            true
        } catch (_: Exception) {
            false
        }
    }
}
