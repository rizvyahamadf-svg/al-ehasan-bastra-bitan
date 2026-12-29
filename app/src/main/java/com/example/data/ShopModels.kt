package com.example.data

enum class SyncStatus {
    LOCAL_MODE,
    ONLINE_SYNCED,
    OFFLINE_SAVED,
    SYNCING,
}

data class StaffMonthlySummary(
    val staff: StaffEntity,
    val monthKey: String,
    val totalTaken: Double,
    val payouts: List<TransactionEntity>,
) {
    val remainingPayable: Double get() = staff.monthlySalary - totalTaken
    val isOverdrawn: Boolean get() = remainingPayable < 0.0
    val isSettled: Boolean get() = remainingPayable == 0.0 && staff.monthlySalary > 0.0
    val progressFraction: Float
        get() = if (staff.monthlySalary <= 0.0) 0f
        else (totalTaken / staff.monthlySalary).toFloat().coerceAtLeast(0f)
}

data class DailyItemSummary(
    val threePiecePcs: Int = 0,
    val lungiPcs: Int = 0,
    val chadorPcs: Int = 0,
    val gojKaporTotal: Double = 0.0,
) {
    val hasAnyItem: Boolean
        get() = threePiecePcs != 0 || lungiPcs != 0 || chadorPcs != 0 || kotlin.math.abs(gojKaporTotal) > 0.0001
}

data class DailySummary(
    val date: String,
    val totalSales: Double,
    val totalExpenses: Double,
    val entryCount: Int,
    val photoCount: Int,
    val transactions: List<TransactionEntity>,
    val photos: List<KhataPhotoEntity>,
    val sabekCash: Double = 0.0,
    val itemSummary: DailyItemSummary = DailyItemSummary(),
) {
    val cashInHand: Double get() = sabekCash + totalSales - totalExpenses
}

data class MonthlySummary(
    val monthKey: String,
    val totalSales: Double,
    val totalExpenses: Double,
    val dailySummaries: List<DailySummary>,
) {
    val netCash: Double get() = totalSales - totalExpenses
}
