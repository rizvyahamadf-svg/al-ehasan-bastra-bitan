package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class TransactionType(val code: String) {
    SALE("SALE"),
    RETURN("RETURN"),
    EXCHANGE("EXCHANGE"),
    EXPENSE_GENERAL("EXPENSE_GENERAL"),
    EXPENSE_STAFF_SHAPTA("EXPENSE_STAFF_SHAPTA"),
    EXPENSE_STAFF_BETON("EXPENSE_STAFF_BETON");

    val isExpense: Boolean get() = this == EXPENSE_GENERAL
    val isStaffPayout: Boolean get() = this == EXPENSE_STAFF_SHAPTA || this == EXPENSE_STAFF_BETON
    val isSaleFamily: Boolean get() = this == SALE || this == RETURN || this == EXCHANGE

    companion object {
        fun fromCode(code: String): TransactionType =
            entries.firstOrNull { it.code == code } ?: EXPENSE_GENERAL
    }
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val syncId: String = UUID.randomUUID().toString(),
    val date: String,           // YYYY-MM-DD
    val monthKey: String,       // YYYY-MM
    val type: String,           // TransactionType.code
    val amount: Double,         // Positive for SALE/RETURN/EXPENSE; signed delta for EXCHANGE (+extra / -refund / 0)
    val note: String,
    val staffSyncId: String? = null,
    val staffName: String? = null,
    val addedBy: String,
    val timestamp: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
    val itemsJson: String? = null,       // Structured items JSON for multi-item sales, returns, exchanges
    val addedByDeviceId: String? = null, // Device UUID that recorded this entry
)

@Entity(tableName = "staff")
data class StaffEntity(
    @PrimaryKey val syncId: String = UUID.randomUUID().toString(),
    val name: String,
    val phone: String = "",
    val role: String = "",
    val monthlySalary: Double,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
)

@Entity(tableName = "khata_photos")
data class KhataPhotoEntity(
    @PrimaryKey val syncId: String = UUID.randomUUID().toString(),
    val date: String,           // YYYY-MM-DD
    val monthKey: String,       // YYYY-MM
    val localPath: String,      // Path under filesDir/khata_photos/
    val remoteUrl: String? = null,
    val addedBy: String,
    val timestamp: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
)

@Entity(tableName = "daily_cash")
data class DailyCashEntity(
    @PrimaryKey val date: String, // YYYY-MM-DD
    val amount: Double,
    val updatedBy: String,
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
)

@Entity(tableName = "parties")
data class PartyEntity(
    @PrimaryKey val syncId: String = UUID.randomUUID().toString(),
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
)

@Entity(tableName = "shop_devices")
data class ShopDeviceEntity(
    @PrimaryKey val deviceId: String,
    val userName: String,
    val deviceModel: String,
    val photoBase64: String? = null,
    val lastActiveAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
)
