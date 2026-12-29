package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DailyItemSummary
import com.example.data.DailySummary
import com.example.data.KhataPhotoEntity
import com.example.data.MonthlySummary
import com.example.data.PartyEntity
import com.example.data.ShopDeviceEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.i18n.AppStrings
import com.example.ui.components.AddExpenseDialog
import com.example.ui.components.AddSaleDialog
import com.example.ui.components.AutoShrinkAmountText
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DailySoldSummaryCard
import com.example.ui.components.EditSabekCashDialog
import com.example.ui.components.KhataPhotoImage
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.TransactionEntryCard
import com.example.ui.theme.LocalSemanticColors
import com.example.util.ExpenseCategory
import com.example.util.FormatUtils
import com.example.util.KhataImageCache
import com.example.util.SaleItemCategory
import com.example.util.TransactionNoteHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class HistoryFilter {
    ALL, SALES, RETURNS, EXCHANGES, EXPENSES, THREE_PIECE, LUNGI, CHADOR, GOJ_KAPOR, PARTY, SOMITI
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    monthlySummary: MonthlySummary,
    allTransactions: List<TransactionEntity>,
    parties: List<PartyEntity>,
    devicesById: Map<String, ShopDeviceEntity> = emptyMap(),
    strings: AppStrings,
    isBengali: Boolean,
    onShiftMonth: (Int) -> Unit,
    onSetMonth: (String) -> Unit,
    onLookupDate: (String) -> DailySummary,
    onUpdateEntry: (
        existing: TransactionEntity,
        newDate: String,
        newAmount: Double,
        newNote: String,
        newType: TransactionType?,
        newItemsJson: String?,
    ) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onAddParty: (name: String, onCreated: (PartyEntity) -> Unit) -> Unit,
    onDeleteParty: (String) -> Unit,
    onSetSabekCash: (dateIso: String, amount: Double) -> Unit,
    onGetPreviousDayClosing: (dateIso: String) -> Double,
    onViewPhoto: (KhataPhotoEntity) -> Unit,
    onTakePhotoForDate: (String) -> Unit,
    onPickGalleryForDate: (String) -> Unit,
) {
    val semantic = LocalSemanticColors.current
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDateIso by remember { mutableStateOf<String?>(null) }
    var editingSabekDay by remember { mutableStateOf<DailySummary?>(null) }
    var editingSale by remember { mutableStateOf<TransactionEntity?>(null) }
    var editingExpense by remember { mutableStateOf<TransactionEntity?>(null) }
    var pendingDeleteTx by remember { mutableStateOf<TransactionEntity?>(null) }

    // Search & Filter state
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(HistoryFilter.ALL) }
    var selectedPartyFilter by remember { mutableStateOf<String?>(null) } // null = All Parties
    var searchAllTime by remember { mutableStateOf(false) }

    val isFiltering by remember {
        derivedStateOf { searchQuery.isNotBlank() || activeFilter != HistoryFilter.ALL }
    }

    val allPartyNames by produceState(
        initialValue = emptyList<String>(),
        key1 = parties,
        key2 = allTransactions,
    ) {
        value = withContext(Dispatchers.Default) {
            val fromDb = parties.map { it.name.trim() }
            val fromTx = allTransactions
                .filter { TransactionType.fromCode(it.type) == TransactionType.EXPENSE_GENERAL }
                .map { TransactionNoteHelper.parseExpenseNote(it.note) }
                .filter { it.category == ExpenseCategory.PARTY && it.partyName.isNotBlank() }
                .map { it.partyName.trim() }
            (fromDb + fromTx).distinctBy { it.lowercase() }.sortedBy { it.lowercase() }
        }
    }

    val filterResult by produceState(
        initialValue = Pair(emptyList<TransactionEntity>(), Triple(0.0, 0.0, DailyItemSummary())),
        key1 = allTransactions to devicesById,
        key2 = Triple(monthlySummary.monthKey, searchQuery, activeFilter),
        key3 = Triple(selectedPartyFilter, searchAllTime, isBengali),
    ) {
        value = withContext(Dispatchers.Default) {
            if (searchQuery.isBlank() && activeFilter == HistoryFilter.ALL) {
                return@withContext Pair(emptyList(), Triple(0.0, 0.0, DailyItemSummary()))
            }
            val q = searchQuery.trim().lowercase()
            val list = allTransactions
                .filter { tx ->
                    val type = TransactionType.fromCode(tx.type)
                    if (type.isStaffPayout) return@filter false
                    if (!searchAllTime && tx.monthKey != monthlySummary.monthKey) return@filter false

                    // Category/type filter
                    val matchesFilter = when (activeFilter) {
                        HistoryFilter.ALL -> true
                        HistoryFilter.SALES -> type.isSaleFamily
                        HistoryFilter.RETURNS -> type == TransactionType.RETURN
                        HistoryFilter.EXCHANGES -> type == TransactionType.EXCHANGE
                        HistoryFilter.EXPENSES -> type == TransactionType.EXPENSE_GENERAL
                        HistoryFilter.THREE_PIECE -> TransactionNoteHelper.matchesSaleCategoryFilter(tx, SaleItemCategory.THREE_PIECE)
                        HistoryFilter.LUNGI -> TransactionNoteHelper.matchesSaleCategoryFilter(tx, SaleItemCategory.LUNGI)
                        HistoryFilter.CHADOR -> TransactionNoteHelper.matchesSaleCategoryFilter(tx, SaleItemCategory.CHADOR)
                        HistoryFilter.GOJ_KAPOR -> TransactionNoteHelper.matchesSaleCategoryFilter(tx, SaleItemCategory.GOJ_KAPOR)
                        HistoryFilter.PARTY -> {
                            if (type != TransactionType.EXPENSE_GENERAL) false
                            else {
                                val parsed = TransactionNoteHelper.parseExpenseNote(tx.note)
                                parsed.category == ExpenseCategory.PARTY && (
                                    selectedPartyFilter.isNullOrBlank() ||
                                        parsed.partyName.equals(selectedPartyFilter, ignoreCase = true)
                                    )
                            }
                        }
                        HistoryFilter.SOMITI -> type == TransactionType.EXPENSE_GENERAL &&
                            TransactionNoteHelper.parseExpenseNote(tx.note).category == ExpenseCategory.SOMITI
                    }
                    if (!matchesFilter) return@filter false

                    // Text search (includes user name & device model!)
                    if (q.isEmpty()) true
                    else {
                        val displayNote = FormatUtils.normalizeExpenseNote(tx.note, isBengali).lowercase()
                        val device = tx.addedByDeviceId?.let { devicesById[it] }
                        tx.note.lowercase().contains(q) ||
                            displayNote.contains(q) ||
                            tx.addedBy.lowercase().contains(q) ||
                            (device?.userName?.lowercase()?.contains(q) == true) ||
                            (device?.deviceModel?.lowercase()?.contains(q) == true) ||
                            tx.date.contains(q)
                    }
                }
                .sortedWith(compareByDescending<TransactionEntity> { it.date }.thenByDescending { it.timestamp })

            val sales = TransactionNoteHelper.computeNetSales(list)
            val expenses = list
                .filter { TransactionType.fromCode(it.type) == TransactionType.EXPENSE_GENERAL }
                .sumOf { it.amount }
            val qtySummary = TransactionNoteHelper.computeDailyItemSummary(list)
            Pair(list, Triple(sales, expenses, qtySummary))
        }
    }
    val filteredTransactions = filterResult.first
    val filteredTotals = filterResult.second

    val selectedDaySummary = remember(selectedDateIso, monthlySummary, allTransactions) {
        selectedDateIso?.let { dateIso ->
            onLookupDate(dateIso)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = strings.historyTabTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("history_date_picker_button"),
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.pickDateButton, maxLines = 1)
                }
            }
        }

        // Month selector
        item {
            MonthSelectorBar(
                monthIso = monthlySummary.monthKey,
                isBengali = isBengali,
                onPrevMonth = { onShiftMonth(-1) },
                onNextMonth = { onShiftMonth(1) },
            )
        }

        // Search bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = strings.historySearchHint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.closeLabel,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_search_input"),
            )
        }

        // Scrollable Category Filter Chips
        item {
            val chipItems = remember(strings) {
                listOf(
                    HistoryFilter.ALL to strings.filterAll,
                    HistoryFilter.SALES to strings.filterSales,
                    HistoryFilter.RETURNS to strings.filterReturns,
                    HistoryFilter.EXCHANGES to strings.filterExchanges,
                    HistoryFilter.EXPENSES to strings.filterExpenses,
                    HistoryFilter.THREE_PIECE to strings.shortThreePiece,
                    HistoryFilter.LUNGI to strings.shortLungi,
                    HistoryFilter.CHADOR to strings.shortChador,
                    HistoryFilter.GOJ_KAPOR to strings.shortGoj,
                    HistoryFilter.PARTY to strings.filterParty,
                    HistoryFilter.SOMITI to strings.filterSomiti,
                )
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    items = chipItems,
                    key = { it.first.name },
                    contentType = { "filter_chip" },
                ) { (filter, label) ->
                    val selected = activeFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = {
                            activeFilter = filter
                            if (filter != HistoryFilter.PARTY) {
                                selectedPartyFilter = null
                            }
                        },
                        label = { Text(label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = when (filter) {
                                HistoryFilter.PARTY, HistoryFilter.SOMITI -> semantic.goldContainer
                                HistoryFilter.RETURNS -> semantic.warningContainer
                                HistoryFilter.EXCHANGES -> semantic.exchangeContainer
                                HistoryFilter.EXPENSES -> semantic.expenseContainer
                                HistoryFilter.ALL -> MaterialTheme.colorScheme.primaryContainer
                                else -> semantic.saleContainer
                            },
                            selectedLabelColor = when (filter) {
                                HistoryFilter.PARTY, HistoryFilter.SOMITI -> semantic.onGoldContainer
                                HistoryFilter.RETURNS -> semantic.warning
                                HistoryFilter.EXCHANGES -> semantic.exchange
                                HistoryFilter.EXPENSES -> semantic.expenseNegative
                                HistoryFilter.ALL -> MaterialTheme.colorScheme.primary
                                else -> semantic.salePositive
                            },
                        ),
                        modifier = Modifier.testTag("history_filter_${filter.name.lowercase()}"),
                    )
                }
            }
        }

        // Saved Party name chips underneath when "পার্টি" filter is active
        item {
            AnimatedVisibility(visible = activeFilter == HistoryFilter.PARTY) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = semantic.onGoldContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = strings.selectPartyLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = semantic.onGoldContainer,
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedPartyFilter == null,
                                onClick = { selectedPartyFilter = null },
                                label = { Text(strings.allPartiesFilter, maxLines = 1) },
                                modifier = Modifier.testTag("history_party_filter_all"),
                            )
                        }
                        items(
                            items = allPartyNames,
                            key = { it.lowercase() },
                            contentType = { "party_chip" },
                        ) { partyName ->
                            val selected = selectedPartyFilter.equals(partyName, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedPartyFilter = if (selected) null else partyName
                                },
                                label = { Text(partyName, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier.testTag("history_party_chip_$partyName"),
                            )
                        }
                    }
                }
            }
        }

        // Filtered Total Taka Summary Bar + Scope Toggle (This Month / All Time)
        if (isFiltering) {
            item {
                val (fSales, fExpenses, qtySummary) = filteredTotals
                val isExpenseFocus = activeFilter == HistoryFilter.EXPENSES ||
                    activeFilter == HistoryFilter.PARTY ||
                    activeFilter == HistoryFilter.SOMITI
                val isSaleFocus = activeFilter == HistoryFilter.SALES ||
                    activeFilter == HistoryFilter.RETURNS ||
                    activeFilter == HistoryFilter.EXCHANGES ||
                    activeFilter == HistoryFilter.THREE_PIECE ||
                    activeFilter == HistoryFilter.LUNGI ||
                    activeFilter == HistoryFilter.CHADOR ||
                    activeFilter == HistoryFilter.GOJ_KAPOR
                val primaryTotal = when {
                    isExpenseFocus -> fExpenses
                    isSaleFocus -> fSales
                    else -> fSales - fExpenses
                }
                val accent = when {
                    activeFilter == HistoryFilter.RETURNS -> semantic.warning
                    activeFilter == HistoryFilter.EXCHANGES -> semantic.exchange
                    isExpenseFocus -> semantic.expenseNegative
                    isSaleFocus -> if (primaryTotal >= 0) semantic.salePositive else semantic.expenseNegative
                    else -> if (primaryTotal >= 0) semantic.salePositive else semantic.expenseNegative
                }
                val bg = when {
                    activeFilter == HistoryFilter.PARTY || activeFilter == HistoryFilter.SOMITI -> semantic.goldContainer.copy(alpha = 0.55f)
                    activeFilter == HistoryFilter.RETURNS -> semantic.warningContainer.copy(alpha = 0.55f)
                    activeFilter == HistoryFilter.EXCHANGES -> semantic.exchangeContainer.copy(alpha = 0.55f)
                    isExpenseFocus -> semantic.expenseContainer.copy(alpha = 0.55f)
                    else -> semantic.saleContainer.copy(alpha = 0.55f)
                }

                val qtyBadgeText = when (activeFilter) {
                    HistoryFilter.THREE_PIECE -> "${FormatUtils.formatNumber(qtySummary.threePiecePcs, isBengali)} ${strings.pcsUnit}"
                    HistoryFilter.LUNGI -> "${FormatUtils.formatNumber(qtySummary.lungiPcs, isBengali)} ${strings.pcsUnit}"
                    HistoryFilter.CHADOR -> "${FormatUtils.formatNumber(qtySummary.chadorPcs, isBengali)} ${strings.pcsUnit}"
                    HistoryFilter.GOJ_KAPOR -> "${FormatUtils.formatDecimal(qtySummary.gojKaporTotal, isBengali)} ${strings.gojUnit}"
                    else -> null
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_filtered_total_bar"),
                    shape = MaterialTheme.shapes.large,
                    color = bg,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FilterList,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = buildString {
                                            append(strings.filteredTotalLabel)
                                            if (activeFilter == HistoryFilter.PARTY && !selectedPartyFilter.isNullOrBlank()) {
                                                append(" • ")
                                                append(selectedPartyFilter)
                                            }
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = buildString {
                                        append("${FormatUtils.formatNumber(filteredTransactions.size, isBengali)} ${strings.entriesCountSuffix}")
                                        if (qtyBadgeText != null) {
                                            append("  •  $qtyBadgeText")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            AutoShrinkAmountText(
                                text = FormatUtils.formatTaka(primaryTotal, isBengali),
                                baseStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                minFontSize = MaterialTheme.typography.titleSmall.fontSize,
                                color = accent,
                            )
                        }

                        // Scope Toggle (This Month vs All Time)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !searchAllTime,
                                onClick = { searchAllTime = false },
                                label = { Text(strings.scopeThisMonth, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("history_scope_month"),
                            )
                            FilterChip(
                                selected = searchAllTime,
                                onClick = { searchAllTime = true },
                                label = { Text(strings.scopeAllTime, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("history_scope_all"),
                            )
                        }
                    }
                }
            }

            if (filteredTransactions.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(32.dp),
                            )
                            Text(
                                text = strings.noFilterMatches,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filteredTransactions,
                    key = { it.syncId },
                    contentType = { "transaction" },
                ) { tx ->
                    val isSaleFamily = TransactionType.fromCode(tx.type).isSaleFamily
                    TransactionEntryCard(
                        item = tx,
                        strings = strings,
                        isBengali = isBengali,
                        devicesById = devicesById,
                        showDateBadge = true,
                        onEdit = {
                            if (isSaleFamily) editingSale = tx else editingExpense = tx
                        },
                        onDelete = { pendingDeleteTx = tx },
                    )
                }
            }
        } else {
            // Default Monthly Summary + Daily Cards View
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    tonalElevation = 1.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "${strings.monthlySummaryTitle} • ${FormatUtils.formatDisplayMonth(monthlySummary.monthKey, isBengali)}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            SummaryPill(
                                label = strings.monthlySales,
                                value = FormatUtils.formatTaka(monthlySummary.totalSales, isBengali),
                                color = semantic.salePositive,
                                modifier = Modifier.weight(1f),
                            )
                            SummaryPill(
                                label = strings.monthlyExpenses,
                                value = FormatUtils.formatTaka(monthlySummary.totalExpenses, isBengali),
                                color = semantic.expenseNegative,
                                modifier = Modifier.weight(1f),
                            )
                            SummaryPill(
                                label = strings.monthlyNetCash,
                                value = FormatUtils.formatTaka(monthlySummary.netCash, isBengali),
                                color = if (monthlySummary.netCash >= 0) semantic.salePositive else semantic.expenseNegative,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            if (monthlySummary.dailySummaries.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Text(
                                text = strings.noHistoryTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = strings.noHistorySubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(
                    items = monthlySummary.dailySummaries,
                    key = { it.date },
                    contentType = { "day_card" },
                ) { day ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedDateIso = day.date }
                            .testTag("history_day_card"),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(
                                    text = FormatUtils.formatDisplayDate(day.date, isBengali),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${strings.sabekCashLabel}: ${FormatUtils.formatTaka(day.sabekCash, isBengali)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = semantic.onGoldContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = "${strings.filterSales}: ${FormatUtils.formatTaka(day.totalSales, isBengali)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = semantic.salePositive,
                                    )
                                    Text(
                                        text = "${strings.filterExpenses}: ${FormatUtils.formatTaka(day.totalExpenses, isBengali)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = semantic.expenseNegative,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "${FormatUtils.formatNumber(day.entryCount, isBengali)} ${strings.entriesCountSuffix}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                    if (day.photoCount > 0) {
                                        Surface(color = semantic.goldContainer, shape = RoundedCornerShape(6.dp)) {
                                            Text(
                                                text = "${FormatUtils.formatNumber(day.photoCount, isBengali)} ${strings.photosCountSuffix}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = semantic.onGoldContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = FormatUtils.formatTaka(day.cashInHand, isBengali),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (day.cashInHand >= 0) semantic.salePositive else semantic.expenseNegative,
                                )
                                Text(
                                    text = strings.cashInHand,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val pickedIso = FormatUtils.dateIsoFromMillis(millis)
                            onSetMonth(FormatUtils.monthFromDate(pickedIso))
                            selectedDateIso = pickedIso
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("date_picker_confirm_button"),
                ) {
                    Text(strings.saveButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancelButton)
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    selectedDaySummary?.let { day ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedDateIso = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(
                        text = strings.dailyBreakdownTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = FormatUtils.formatDisplayDate(day.date, isBengali),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(semantic.goldContainer.copy(alpha = 0.5f))
                                    .minimumInteractiveComponentSize()
                                    .clickable { editingSabekDay = day }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("history_edit_sabek_cash"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = strings.sabekCashLabel,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = semantic.onGoldContainer,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = strings.editSabekCashTitle,
                                        tint = semantic.onGoldContainer,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                                Text(
                                    text = FormatUtils.formatTaka(day.sabekCash, isBengali),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = semantic.onGoldContainer,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                SummaryPill(
                                    label = strings.filterSales,
                                    value = FormatUtils.formatTaka(day.totalSales, isBengali),
                                    color = semantic.salePositive,
                                    modifier = Modifier.weight(1f),
                                )
                                SummaryPill(
                                    label = strings.filterExpenses,
                                    value = FormatUtils.formatTaka(day.totalExpenses, isBengali),
                                    color = semantic.expenseNegative,
                                    modifier = Modifier.weight(1f),
                                )
                                SummaryPill(
                                    label = strings.cashInHand,
                                    value = FormatUtils.formatTaka(day.cashInHand, isBengali),
                                    color = if (day.cashInHand >= 0) semantic.salePositive else semantic.expenseNegative,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                // Daily Sold Item Summary Card inside History Day Breakdown
                item {
                    DailySoldSummaryCard(
                        itemSummary = day.itemSummary,
                        strings = strings,
                        isBengali = isBengali,
                    )
                }

                // Khata Photos for that day
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = strings.khataPhotosTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onTakePhotoForDate(day.date) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            OutlinedButton(
                                onClick = { onPickGalleryForDate(day.date) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    if (day.photos.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(
                                items = day.photos,
                                key = { it.syncId },
                                contentType = { "khata_photo" },
                            ) { photo ->
                                Box(
                                    modifier = Modifier
                                        .size(width = 92.dp, height = 110.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onViewPhoto(photo) },
                                ) {
                                    KhataPhotoImage(
                                        photo = photo,
                                        contentDescription = strings.photoViewerTitle,
                                        contentScale = ContentScale.Crop,
                                        maxSizePx = KhataImageCache.THUMBNAIL_MAX_PX,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                        }
                    }
                }

                item { HorizontalDivider() }

                if (day.transactions.isEmpty() && day.photos.isEmpty()) {
                    item {
                        Text(
                            text = strings.noDataForSelectedDate,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    items(
                        items = day.transactions,
                        key = { it.syncId },
                        contentType = { "transaction" },
                    ) { tx ->
                        val isSaleFamily = TransactionType.fromCode(tx.type).isSaleFamily
                        TransactionEntryCard(
                            item = tx,
                            strings = strings,
                            isBengali = isBengali,
                            devicesById = devicesById,
                            onEdit = {
                                if (isSaleFamily) editingSale = tx else editingExpense = tx
                            },
                            onDelete = { pendingDeleteTx = tx },
                        )
                    }
                }
            }
        }
    }

    editingSabekDay?.let { target ->
        EditSabekCashDialog(
            dateIso = target.date,
            currentAmount = target.sabekCash,
            previousDayClosing = onGetPreviousDayClosing(target.date),
            strings = strings,
            isBengali = isBengali,
            onDismiss = { editingSabekDay = null },
            onSave = { amount -> onSetSabekCash(target.date, amount) },
        )
    }

    editingSale?.let { existing ->
        AddSaleDialog(
            strings = strings,
            isBengali = isBengali,
            initialDate = existing.date,
            editingTransaction = existing,
            onDismiss = { editingSale = null },
            onSave = { txType, amt, note, dateIso, itemsJson ->
                onUpdateEntry(existing, dateIso, amt, note, txType, itemsJson)
            },
        )
    }

    editingExpense?.let { existing ->
        AddExpenseDialog(
            strings = strings,
            isBengali = isBengali,
            parties = parties,
            initialDate = existing.date,
            editingTransaction = existing,
            onAddParty = onAddParty,
            onDeleteParty = onDeleteParty,
            onDismiss = { editingExpense = null },
            onSave = { amt, note, dateIso ->
                onUpdateEntry(existing, dateIso, amt, note, null, existing.itemsJson)
            },
        )
    }

    pendingDeleteTx?.let { tx ->
        ConfirmDeleteDialog(
            title = strings.confirmDeleteTitle,
            message = strings.confirmDeleteEntry,
            confirmText = strings.deleteButton,
            cancelText = strings.cancelButton,
            onConfirm = { onDeleteEntry(tx.syncId) },
            onDismiss = { pendingDeleteTx = null },
        )
    }
}

@Composable
private fun SummaryPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        AutoShrinkAmountText(
            text = value,
            baseStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            minFontSize = MaterialTheme.typography.labelSmall.fontSize,
            color = color,
        )
    }
}
