package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DailyCashEntity
import com.example.data.DailySummary
import com.example.data.FirebaseWebConfig
import com.example.data.KhataPhotoEntity
import com.example.data.MonthlySummary
import com.example.data.PartyEntity
import com.example.data.ShopDeviceEntity
import com.example.data.ShopPrefsState
import com.example.data.ShopRepository
import com.example.data.StaffEntity
import com.example.data.StaffMonthlySummary
import com.example.data.SyncStatus
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import com.example.util.FormatUtils
import com.example.util.TransactionNoteHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class BottomTab {
    TODAY, EXPENSES, STAFF, HISTORY, SETTINGS
}

class ShopViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = ShopRepository(application)

    val prefs: StateFlow<ShopPrefsState> = repo.prefsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShopPrefsState(),
    )

    val allTransactions: StateFlow<List<TransactionEntity>> = repo.allTransactions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val allStaff: StateFlow<List<StaffEntity>> = repo.allStaff.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val allPhotos: StateFlow<List<KhataPhotoEntity>> = repo.allPhotos.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val allDailyCash: StateFlow<List<DailyCashEntity>> = repo.allDailyCash.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val allParties: StateFlow<List<PartyEntity>> = repo.allParties.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val allDevices: StateFlow<List<ShopDeviceEntity>> = repo.allDevices.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    private val _currentDeviceId = MutableStateFlow("")
    val currentDeviceId: StateFlow<String> = _currentDeviceId.asStateFlow()

    private val _selectedTab = MutableStateFlow(BottomTab.TODAY)
    val selectedTab: StateFlow<BottomTab> = _selectedTab.asStateFlow()

    private val _todayDate = MutableStateFlow(FormatUtils.todayIso())
    val todayDate: StateFlow<String> = _todayDate.asStateFlow()

    private val _selectedDate = MutableStateFlow(FormatUtils.todayIso())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    val isViewingToday: StateFlow<Boolean> = combine(_selectedDate, _todayDate) { sel, today ->
        sel == today
    }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true,
        )

    private val _staffMonth = MutableStateFlow(FormatUtils.currentMonthIso())
    val staffMonth: StateFlow<String> = _staffMonth.asStateFlow()

    private val _historyMonth = MutableStateFlow(FormatUtils.currentMonthIso())
    val historyMonth: StateFlow<String> = _historyMonth.asStateFlow()

    private val _syncStatus = MutableStateFlow(SyncStatus.LOCAL_MODE)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    private val _lastSyncError = MutableStateFlow<String?>(null)
    val lastSyncError: StateFlow<String?> = _lastSyncError.asStateFlow()

    private val _isUploadingPhoto = MutableStateFlow(false)
    val isUploadingPhoto: StateFlow<Boolean> = _isUploadingPhoto.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val todaySummary: StateFlow<DailySummary> = combine(
        _selectedDate,
        allTransactions,
        allPhotos,
        allDailyCash,
    ) { date, txList, photoList, cashList ->
        buildDailySummary(date, txList, photoList, cashList)
    }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DailySummary(FormatUtils.todayIso(), 0.0, 0.0, 0, 0, emptyList(), emptyList(), 0.0),
        )

    val todayStaffPayouts: StateFlow<List<TransactionEntity>> = combine(
        _selectedDate,
        allTransactions,
    ) { date, txList ->
        txList.filter { it.date == date && TransactionType.fromCode(it.type).isStaffPayout }
            .sortedByDescending { it.timestamp }
    }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val staffSummaries: StateFlow<List<StaffMonthlySummary>> = combine(
        _staffMonth,
        allStaff,
        allTransactions,
    ) { month, staffList, txList ->
        val monthPayouts = txList.filter {
            it.monthKey == month && TransactionType.fromCode(it.type).isStaffPayout
        }.groupBy { it.staffSyncId }

        staffList.map { staff ->
            val payouts = monthPayouts[staff.syncId].orEmpty().sortedByDescending { it.timestamp }
            StaffMonthlySummary(
                staff = staff,
                monthKey = month,
                totalTaken = payouts.sumOf { it.amount },
                payouts = payouts,
            )
        }
    }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val currentMonthStaffBalances: StateFlow<Map<String, Double>> = combine(
        _todayDate,
        allStaff,
        allTransactions,
    ) { date, staffList, txList ->
        val month = FormatUtils.monthFromDate(date)
        val takenByStaff = txList
            .filter { it.monthKey == month && TransactionType.fromCode(it.type).isStaffPayout }
            .groupBy { it.staffSyncId }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
        staffList.associate { staff ->
            staff.syncId to (staff.monthlySalary - (takenByStaff[staff.syncId] ?: 0.0))
        }
    }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap(),
        )

    val historySummary: StateFlow<MonthlySummary> = combine(
        _historyMonth,
        allTransactions,
        allPhotos,
        allDailyCash,
    ) { month, txList, photoList, cashList ->
        val monthTx = txList.filter {
            it.monthKey == month && !TransactionType.fromCode(it.type).isStaffPayout
        }
        val monthPhotos = photoList.filter { it.monthKey == month }
        val monthCashDates = cashList
            .filter { FormatUtils.monthFromDate(it.date) == month && it.amount != 0.0 }
            .map { it.date }
        val allDates = (monthTx.map { it.date } + monthPhotos.map { it.date } + monthCashDates)
            .distinct()
            .sortedDescending()
        val daily = allDates.map { d -> buildDailySummary(d, monthTx, monthPhotos, cashList) }
        MonthlySummary(
            monthKey = month,
            totalSales = TransactionNoteHelper.computeNetSales(monthTx),
            totalExpenses = monthTx.filter { TransactionType.fromCode(it.type) == TransactionType.EXPENSE_GENERAL }.sumOf { it.amount },
            dailySummaries = daily,
        )
    }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MonthlySummary(FormatUtils.currentMonthIso(), 0.0, 0.0, emptyList()),
        )

    init {
        // Initialize unique device ID & register current device profile
        viewModelScope.launch {
            val initial = repo.prefsFlow.first()
            val devId = repo.prefs.getOrCreateDeviceId()
            _currentDeviceId.value = devId
            if (initial.isUnlocked) {
                repo.ensureCurrentDevice(initial.userName, forceHeartbeat = true)
            }
        }

        // Keep today's date fresh if app stays open across midnight
        viewModelScope.launch {
            while (isActive) {
                val nowIso = FormatUtils.todayIso()
                val oldToday = _todayDate.value
                if (oldToday != nowIso) {
                    _todayDate.value = nowIso
                    if (_selectedDate.value == oldToday) {
                        _selectedDate.value = nowIso
                    }
                }
                delay(60_000L)
            }
        }

        // Immediately check built-in cloud config and keep real-time sync running every 25 seconds
        viewModelScope.launch {
            val initial = repo.prefsFlow.first()
            if (initial.isCloudConfigured) {
                triggerCloudSync(silent = true)
            } else {
                _syncStatus.value = SyncStatus.LOCAL_MODE
            }
            prefs.collect { state ->
                if (!state.isCloudConfigured) {
                    _syncStatus.value = SyncStatus.LOCAL_MODE
                } else if (_syncStatus.value == SyncStatus.LOCAL_MODE) {
                    triggerCloudSync(silent = true)
                }
            }
        }

        viewModelScope.launch {
            while (isActive) {
                delay(25_000L)
                val current = repo.prefsFlow.first()
                if (current.isCloudConfigured && _syncStatus.value != SyncStatus.SYNCING) {
                    triggerCloudSync(silent = true)
                }
            }
        }
    }

    private fun buildDailySummary(
        date: String,
        txList: List<TransactionEntity>,
        photoList: List<KhataPhotoEntity>,
        cashList: List<DailyCashEntity>,
    ): DailySummary {
        // Strictly exclude staff payouts (Shapta / Beton) from Daily Sales, Expenses & Cash in Hand
        val dayTx = txList.filter {
            it.date == date && !TransactionType.fromCode(it.type).isStaffPayout
        }.sortedByDescending { it.timestamp }
        val dayPhotos = photoList.filter { it.date == date }.sortedByDescending { it.timestamp }
        val sales = TransactionNoteHelper.computeNetSales(dayTx)
        val expenses = dayTx.filter { TransactionType.fromCode(it.type) == TransactionType.EXPENSE_GENERAL }.sumOf { it.amount }
        val sabek = cashList.firstOrNull { it.date == date }?.amount ?: 0.0
        val itemSummary = TransactionNoteHelper.computeDailyItemSummary(dayTx)
        return DailySummary(
            date = date,
            totalSales = sales,
            totalExpenses = expenses,
            entryCount = dayTx.size,
            photoCount = dayPhotos.size,
            transactions = dayTx,
            photos = dayPhotos,
            sabekCash = sabek,
            itemSummary = itemSummary,
        )
    }

    fun selectTab(tab: BottomTab) {
        _selectedTab.value = tab
    }

    fun selectDate(dateIso: String) {
        _selectedDate.value = dateIso
    }

    fun shiftSelectedDate(deltaDays: Int) {
        _selectedDate.value = FormatUtils.shiftDate(_selectedDate.value, deltaDays)
    }

    fun jumpToToday() {
        val today = FormatUtils.todayIso()
        _todayDate.value = today
        _selectedDate.value = today
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = prefs.value.language.toggle()
            repo.setLanguage(next)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repo.setLanguage(language) }
    }

    fun attemptUnlock(name: String, password: String): String? {
        val s = stringsFor(prefs.value.language)
        if (name.trim().isEmpty()) return s.errorNameRequired
        val enteredHash = FormatUtils.sha256(password)
        if (enteredHash != prefs.value.passwordHash) return s.errorWrongPassword
        viewModelScope.launch {
            repo.unlock(name)
            val devId = repo.prefs.getOrCreateDeviceId()
            _currentDeviceId.value = devId
            repo.ensureCurrentDevice(name, forceHeartbeat = true)
            if (prefs.value.isCloudConfigured) {
                triggerCloudSync(silent = true)
            }
        }
        return null
    }

    fun lockApp() {
        viewModelScope.launch { repo.lock(fromRemoteChange = false) }
    }

    fun updateUserName(newName: String) {
        val s = stringsFor(prefs.value.language)
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repo.updateUserName(trimmed)
            val devId = _currentDeviceId.value.ifBlank { repo.prefs.getOrCreateDeviceId() }
            _currentDeviceId.value = devId
            repo.updateDeviceLabel(devId, trimmed, isCurrentDevice = true)
            _messages.tryEmit(s.nameUpdatedMsg)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun updateDeviceProfile(deviceId: String, newName: String) {
        val s = stringsFor(prefs.value.language)
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        val isSelf = deviceId == _currentDeviceId.value
        viewModelScope.launch {
            repo.updateDeviceLabel(deviceId, trimmed, isCurrentDevice = isSelf)
            _messages.tryEmit(s.deviceUpdatedMsg)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun updateDevicePhoto(deviceId: String, uri: Uri) {
        val s = stringsFor(prefs.value.language)
        val isSelf = deviceId == _currentDeviceId.value
        viewModelScope.launch {
            val ok = repo.updateDevicePhoto(deviceId, uri, isCurrentDevice = isSelf)
            _messages.tryEmit(if (ok) s.profilePhotoUpdatedMsg else s.photoErrorMsg)
            if (ok && prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun deleteDevice(deviceId: String) {
        val s = stringsFor(prefs.value.language)
        if (deviceId == _currentDeviceId.value) return
        viewModelScope.launch {
            repo.deleteDevice(deviceId)
            _messages.tryEmit(s.deviceRemovedMsg)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun changePassword(current: String, next: String, confirm: String): String? {
        val s = stringsFor(prefs.value.language)
        if (FormatUtils.sha256(current) != prefs.value.passwordHash) {
            return s.errorCurrentPasswordWrong
        }
        if (next.length < 4) return s.errorPasswordTooShort
        if (next != confirm) return s.errorPasswordMismatch
        viewModelScope.launch {
            repo.updatePassword(next)
            _messages.tryEmit(s.passwordChangedMsg)
        }
        return null
    }

    fun addSaleEntry(
        type: TransactionType,
        amount: Double,
        note: String,
        date: String = _selectedDate.value,
        itemsJson: String? = null,
    ) {
        val s = stringsFor(prefs.value.language)
        _selectedDate.value = date
        viewModelScope.launch {
            val devId = _currentDeviceId.value.ifBlank { repo.prefs.getOrCreateDeviceId() }
            _currentDeviceId.value = devId
            val fallbackNote = when (type) {
                TransactionType.RETURN -> s.returnLabel
                TransactionType.EXCHANGE -> s.exchangeLabel
                else -> s.saleLabel
            }
            repo.addTransaction(
                date = date,
                type = type,
                amount = amount,
                note = note.ifBlank { fallbackNote },
                addedBy = prefs.value.userName,
                itemsJson = itemsJson,
                addedByDeviceId = devId,
            )
            val savedMsg = when (type) {
                TransactionType.RETURN -> s.returnSavedMsg
                TransactionType.EXCHANGE -> s.exchangeSavedMsg
                else -> s.saleSavedMsg
            }
            _messages.tryEmit(savedMsg)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun addSale(amount: Double, note: String, date: String = _selectedDate.value) {
        addSaleEntry(TransactionType.SALE, amount, note, date, itemsJson = null)
    }

    fun setSabekCash(date: String, amount: Double) {
        val s = stringsFor(prefs.value.language)
        viewModelScope.launch {
            repo.setDailyCash(
                date = date,
                amount = amount,
                updatedBy = prefs.value.userName,
            )
            _messages.tryEmit(s.sabekCashSavedMsg)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun getPreviousDayClosingBalance(dateIso: String): Double {
        val prevDate = FormatUtils.shiftDate(dateIso, -1)
        val prev = buildDailySummary(prevDate, allTransactions.value, allPhotos.value, allDailyCash.value)
        return prev.cashInHand
    }

    fun addGeneralExpense(amount: Double, note: String, date: String = _selectedDate.value) {
        val s = stringsFor(prefs.value.language)
        _selectedDate.value = date
        viewModelScope.launch {
            val devId = _currentDeviceId.value.ifBlank { repo.prefs.getOrCreateDeviceId() }
            _currentDeviceId.value = devId
            repo.addTransaction(
                date = date,
                type = TransactionType.EXPENSE_GENERAL,
                amount = amount,
                note = note.ifBlank { s.generalExpenseLabel },
                addedBy = prefs.value.userName,
                addedByDeviceId = devId,
            )
            _messages.tryEmit(s.expenseSavedMsg)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun updateTransaction(
        existing: TransactionEntity,
        newDate: String,
        newAmount: Double,
        newNote: String,
        newType: TransactionType? = null,
        newItemsJson: String? = existing.itemsJson,
    ) {
        val s = stringsFor(prefs.value.language)
        viewModelScope.launch {
            repo.updateTransaction(
                existing = existing,
                newDate = newDate,
                newAmount = newAmount,
                newNote = newNote,
                newType = newType,
                newItemsJson = newItemsJson,
            )
            _messages.tryEmit(s.entryUpdatedMsg)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun addParty(name: String, onCreated: (PartyEntity) -> Unit = {}) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val s = stringsFor(prefs.value.language)
        viewModelScope.launch {
            val saved = repo.addParty(trimmed)
            onCreated(saved)
            _messages.tryEmit(s.partySavedMsg)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun deleteParty(syncId: String) {
        val s = stringsFor(prefs.value.language)
        viewModelScope.launch {
            repo.deleteParty(syncId)
            _messages.tryEmit(s.partyDeletedMsg)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun addStaffPayout(
        staff: StaffEntity,
        isBeton: Boolean,
        amount: Double,
        note: String,
        date: String = _selectedDate.value,
    ) {
        val s = stringsFor(prefs.value.language)
        val txType = if (isBeton) TransactionType.EXPENSE_STAFF_BETON else TransactionType.EXPENSE_STAFF_SHAPTA
        val defaultNote = if (isBeton) "${staff.name} - ${s.betonLabel}" else "${staff.name} - ${s.shaptaLabel}"
        viewModelScope.launch {
            val devId = _currentDeviceId.value.ifBlank { repo.prefs.getOrCreateDeviceId() }
            _currentDeviceId.value = devId
            repo.addTransaction(
                date = date,
                type = txType,
                amount = amount,
                note = note.ifBlank { defaultNote },
                staff = staff,
                addedBy = prefs.value.userName,
                addedByDeviceId = devId,
            )
            _messages.tryEmit(s.payoutSavedMsg)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun deleteTransaction(syncId: String) {
        viewModelScope.launch {
            repo.deleteTransaction(syncId)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun saveStaff(
        existingSyncId: String? = null,
        name: String,
        phone: String,
        role: String,
        monthlySalary: Double,
    ) {
        val s = stringsFor(prefs.value.language)
        viewModelScope.launch {
            repo.upsertStaff(existingSyncId, name, phone, role, monthlySalary)
            _messages.tryEmit(s.staffSavedMsg)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun deleteStaff(syncId: String) {
        viewModelScope.launch {
            repo.deleteStaff(syncId)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun attachKhataPhoto(uri: Uri, date: String = _todayDate.value) {
        val s = stringsFor(prefs.value.language)
        viewModelScope.launch {
            _isUploadingPhoto.value = true
            try {
                val p = prefs.value
                repo.saveKhataPhoto(
                    date = date,
                    sourceUri = uri,
                    addedBy = p.userName,
                    cloudinaryCloudName = p.cloudinaryCloudName,
                    cloudinaryPreset = p.cloudinaryUploadPreset,
                )
                _messages.tryEmit(s.photoSavedMsg)
                if (p.isCloudConfigured) triggerCloudSync(silent = true)
            } catch (_: Exception) {
                _messages.tryEmit(s.photoErrorMsg)
            } finally {
                _isUploadingPhoto.value = false
            }
        }
    }

    fun deleteKhataPhoto(syncId: String) {
        viewModelScope.launch {
            repo.deleteKhataPhoto(syncId)
            if (prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
        }
    }

    fun shiftStaffMonth(delta: Int) {
        _staffMonth.value = FormatUtils.shiftMonth(_staffMonth.value, delta)
    }

    fun shiftHistoryMonth(delta: Int) {
        _historyMonth.value = FormatUtils.shiftMonth(_historyMonth.value, delta)
    }

    fun setHistoryMonth(monthIso: String) {
        _historyMonth.value = monthIso
    }

    fun connectFirebaseConfig(rawJson: String): Boolean {
        val s = stringsFor(prefs.value.language)
        val parsed = FirebaseWebConfig.parseJson(rawJson)
        if (parsed == null || !parsed.isValid) {
            _messages.tryEmit(s.cloudInvalidConfigMsg)
            return false
        }
        viewModelScope.launch {
            repo.prefs.updateFirebaseConfigJson(rawJson)
            _messages.tryEmit(s.cloudConnectedMsg)
            triggerCloudSync(silent = false)
        }
        return true
    }

    fun disconnectFirebase() {
        val s = stringsFor(prefs.value.language)
        viewModelScope.launch {
            repo.prefs.updateFirebaseConfigJson("")
            _syncStatus.value = SyncStatus.LOCAL_MODE
            _messages.tryEmit(s.cloudDisconnectedMsg)
        }
    }

    fun saveCloudinarySettings(cloudName: String, preset: String) {
        val s = stringsFor(prefs.value.language)
        viewModelScope.launch {
            repo.prefs.updateCloudinarySettings(cloudName, preset)
            _messages.tryEmit(s.cloudinarySavedMsg)
        }
    }

    fun triggerCloudSync(silent: Boolean = false) {
        viewModelScope.launch {
            val currentPrefs = repo.prefsFlow.first()
            val s = stringsFor(currentPrefs.language)
            if (!currentPrefs.isCloudConfigured) {
                _syncStatus.value = SyncStatus.LOCAL_MODE
                return@launch
            }
            if (!silent || _syncStatus.value != SyncStatus.ONLINE_SYNCED) {
                _syncStatus.value = SyncStatus.SYNCING
            }
            val result = repo.syncWithCloud(silent = silent)
            if (result.success) {
                _syncStatus.value = SyncStatus.ONLINE_SYNCED
                _lastSyncError.value = null
                if (!silent) _messages.tryEmit(s.syncSuccessMsg)
            } else {
                _syncStatus.value = SyncStatus.OFFLINE_SAVED
                val detail = result.errorMessage?.takeIf { it.isNotBlank() } ?: "Unknown error"
                _lastSyncError.value = detail
                if (!silent) _messages.tryEmit("${s.syncFailedMsg}\n$detail")
            }
        }
    }

    fun exportBackup(onReady: (File) -> Unit) {
        val s = stringsFor(prefs.value.language)
        viewModelScope.launch {
            try {
                val file = repo.exportBackupFile()
                _messages.tryEmit(s.exportSuccessMsg)
                onReady(file)
            } catch (_: Exception) {
                _messages.tryEmit(s.importFailedMsg)
            }
        }
    }

    fun importBackup(uri: Uri) {
        val s = stringsFor(prefs.value.language)
        viewModelScope.launch {
            try {
                val raw = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver
                        .openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                }
                val ok = repo.importBackupJson(raw)
                _messages.tryEmit(if (ok) s.importSuccessMsg else s.importFailedMsg)
                if (ok && prefs.value.isCloudConfigured) triggerCloudSync(silent = true)
            } catch (_: Exception) {
                _messages.tryEmit(s.importFailedMsg)
            }
        }
    }

    fun getDailySummaryForDate(dateIso: String): DailySummary {
        return buildDailySummary(dateIso, allTransactions.value, allPhotos.value, allDailyCash.value)
    }
}
