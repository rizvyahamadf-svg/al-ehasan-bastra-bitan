package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE isDeleted = 0 ORDER BY timestamp DESC")
    fun observeAllActive(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions")
    suspend fun getAllIncludingDeleted(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE isDeleted = 0 AND date = :date ORDER BY timestamp DESC")
    fun observeByDate(date: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE isDeleted = 0 AND monthKey = :monthKey ORDER BY date DESC, timestamp DESC")
    fun observeByMonth(monthKey: String): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<TransactionEntity>)

    @Query("UPDATE transactions SET isDeleted = 1, updatedAt = :updatedAt WHERE syncId = :syncId")
    suspend fun softDelete(syncId: String, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM transactions WHERE syncId = :syncId LIMIT 1")
    suspend fun getById(syncId: String): TransactionEntity?
}

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff WHERE isDeleted = 0 ORDER BY name COLLATE NOCASE ASC")
    fun observeAllActive(): Flow<List<StaffEntity>>

    @Query("SELECT * FROM staff")
    suspend fun getAllIncludingDeleted(): List<StaffEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: StaffEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<StaffEntity>)

    @Query("UPDATE staff SET isDeleted = 1, updatedAt = :updatedAt WHERE syncId = :syncId")
    suspend fun softDelete(syncId: String, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM staff WHERE syncId = :syncId LIMIT 1")
    suspend fun getById(syncId: String): StaffEntity?
}

@Dao
interface KhataPhotoDao {
    @Query("SELECT * FROM khata_photos WHERE isDeleted = 0 ORDER BY timestamp DESC")
    fun observeAllActive(): Flow<List<KhataPhotoEntity>>

    @Query("SELECT * FROM khata_photos")
    suspend fun getAllIncludingDeleted(): List<KhataPhotoEntity>

    @Query("SELECT * FROM khata_photos WHERE isDeleted = 0 AND date = :date ORDER BY timestamp DESC")
    fun observeByDate(date: String): Flow<List<KhataPhotoEntity>>

    @Query("SELECT * FROM khata_photos WHERE isDeleted = 0 AND monthKey = :monthKey ORDER BY date DESC, timestamp DESC")
    fun observeByMonth(monthKey: String): Flow<List<KhataPhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: KhataPhotoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<KhataPhotoEntity>)

    @Query("UPDATE khata_photos SET isDeleted = 1, updatedAt = :updatedAt WHERE syncId = :syncId")
    suspend fun softDelete(syncId: String, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM khata_photos WHERE syncId = :syncId LIMIT 1")
    suspend fun getById(syncId: String): KhataPhotoEntity?
}

@Dao
interface DailyCashDao {
    @Query("SELECT * FROM daily_cash WHERE isDeleted = 0 ORDER BY date DESC")
    fun observeAllActive(): Flow<List<DailyCashEntity>>

    @Query("SELECT * FROM daily_cash")
    suspend fun getAllIncludingDeleted(): List<DailyCashEntity>

    @Query("SELECT * FROM daily_cash WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): DailyCashEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: DailyCashEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<DailyCashEntity>)
}

@Dao
interface PartyDao {
    @Query("SELECT * FROM parties WHERE isDeleted = 0 ORDER BY name COLLATE NOCASE ASC")
    fun observeAllActive(): Flow<List<PartyEntity>>

    @Query("SELECT * FROM parties")
    suspend fun getAllIncludingDeleted(): List<PartyEntity>

    @Query("SELECT * FROM parties WHERE syncId = :syncId LIMIT 1")
    suspend fun getById(syncId: String): PartyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: PartyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<PartyEntity>)

    @Query("UPDATE parties SET isDeleted = 1, updatedAt = :updatedAt WHERE syncId = :syncId")
    suspend fun softDelete(syncId: String, updatedAt: Long = System.currentTimeMillis())
}

@Dao
interface ShopDeviceDao {
    @Query("SELECT * FROM shop_devices WHERE isDeleted = 0 ORDER BY lastActiveAt DESC")
    fun observeAllActive(): Flow<List<ShopDeviceEntity>>

    @Query("SELECT * FROM shop_devices")
    suspend fun getAllIncludingDeleted(): List<ShopDeviceEntity>

    @Query("SELECT * FROM shop_devices WHERE deviceId = :deviceId LIMIT 1")
    suspend fun getById(deviceId: String): ShopDeviceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(device: ShopDeviceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(devices: List<ShopDeviceEntity>)

    @Query("UPDATE shop_devices SET isDeleted = 1, isActive = 0, updatedAt = :updatedAt WHERE deviceId = :deviceId")
    suspend fun softDelete(deviceId: String, updatedAt: Long = System.currentTimeMillis())
}
