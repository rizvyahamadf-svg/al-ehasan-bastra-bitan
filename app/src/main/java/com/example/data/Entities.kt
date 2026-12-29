package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class TransactionType(val code: String) {
    SALE("SALE"),
    EXPENSE_GENERAL("EXPENSE_GENERAL"),
    EXPENSE_STAFF_SHAPTA("EXPENSE_STAFF_SHAPTA"),
    EXPENSE_STAFF_BETON("EXPENSE_STAFF_BETON");

    val isExpense: Boolean get() = this == EXPENSE_GENERAL
    val isStaffPayout: Boolean get() = this == EXPENSE_STAFF_SHAPTA || this == EXPENSE_STAFF_BETON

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
    val amount: Double,
    val note: String,
    val staffSyncId: String? = null,
    val staffName: String? = null,
    val addedBy: String,
    val timestamp: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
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
