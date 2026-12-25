package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StaffEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.i18n.AppStrings
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.TransactionEntryCard
import com.example.ui.theme.LocalSemanticColors
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExpensesScreen(
    todayTransactions: List<TransactionEntity>,
    todayStaffPayouts: List<TransactionEntity>,
    staffList: List<StaffEntity>,
    staffMonthlyBalances: Map<String, Double>,
    strings: AppStrings,
    isBengali: Boolean,
    onAddGeneralExpense: (amount: Double, note: String) -> Unit,
    onAddStaffPayout: (staff: StaffEntity, isBeton: Boolean, amount: Double, note: String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onNavigateToStaffTab: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    var isStaffMode by remember { mutableStateOf(false) }

    // General expense fields
    var genNote by remember { mutableStateOf("") }
    var genAmount by remember { mutableStateOf("") }
    var genError by remember { mutableStateOf<String?>(null) }

    // Staff payout fields
    var selectedStaff by remember { mutableStateOf<StaffEntity?>(staffList.firstOrNull()) }
    var staffDropdownExpanded by remember { mutableStateOf(false) }
    var isBeton by remember { mutableStateOf(false) }
    var staffAmount by remember { mutableStateOf("") }
    var staffNote by remember { mutableStateOf("") }
    var staffError by remember { mutableStateOf<String?>(null) }

    var pendingDelete by remember { mutableStateOf<TransactionEntity?>(null) }

    LaunchedEffect(staffList) {
        if (selectedStaff == null || staffList.none { it.syncId == selectedStaff?.syncId }) {
            selectedStaff = staffList.firstOrNull()
        } else {
            selectedStaff = staffList.firstOrNull { it.syncId == selectedStaff?.syncId }
        }
    }

    val todayExpenses = remember(todayTransactions) {
        todayTransactions.filter { TransactionType.fromCode(it.type) == TransactionType.EXPENSE_GENERAL }
    }
    val todayExpenseTotal = remember(todayExpenses) { todayExpenses.sumOf { it.amount } }
    val todayStaffPayoutTotal = remember(todayStaffPayouts) { todayStaffPayouts.sumOf { it.amount } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = strings.expensesTabTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Surface(
                    color = if (isStaffMode) semantic.goldContainer else semantic.expenseContainer,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(
                        text = FormatUtils.formatTaka(
                            if (isStaffMode) todayStaffPayoutTotal else todayExpenseTotal,
                            isBengali,
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (isStaffMode) semantic.onGoldContainer else semantic.expenseNegative,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }

        // Mode Switcher
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !isStaffMode,
                    onClick = { isStaffMode = false },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = { Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("expense_mode_general"),
                ) {
                    Text(strings.tabGeneralExpense, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SegmentedButton(
                    selected = isStaffMode,
                    onClick = { isStaffMode = true },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = { Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("expense_mode_staff"),
                ) {
                    Text(strings.tabStaffPayout, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Form Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (!isStaffMode) {
                        // General Shop Expense Form
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            strings.quickNotesGeneral.forEach { preset ->
                                SuggestionChip(
                                    onClick = { genNote = preset },
                                    label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                                )
                            }
                        }

                        OutlinedTextField(
                            value = genNote,
                            onValueChange = { genNote = it },
                            label = { Text(strings.noteLabel) },
                            placeholder = { Text(strings.expenseNoteHint) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("general_expense_note_input"),
                        )

                        OutlinedTextField(
                            value = genAmount,
                            onValueChange = {
                                genAmount = it
                                genError = null
                            },
                            label = { Text(strings.amountLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            leadingIcon = {
                                Text("৳", style = MaterialTheme.typography.titleLarge, color = semantic.expenseNegative)
                            },
                            isError = genError != null,
                            supportingText = genError?.let { m -> { Text(m) } },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("general_expense_amount_input"),
                        )

                        Button(
                            onClick = {
                                val amt = FormatUtils.parseFlexibleDouble(genAmount)
                                if (amt == null || amt <= 0.0) {
                                    genError = strings.errorInvalidAmount
                                } else {
                                    onAddGeneralExpense(amt, genNote.trim())
                                    genNote = ""
                                    genAmount = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_general_expense_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = semantic.expenseNegative,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(strings.recordExpenseButton, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    } else {
                        // Staff Shapta / Beton Payout Form
                        if (staffList.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = strings.noStaffYetWarning,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Button(
                                    onClick = onNavigateToStaffTab,
                                    modifier = Modifier.testTag("go_to_staff_tab_button"),
                                ) {
                                    Text(strings.addStaffButton)
                                }
                            }
                        } else {
                            ExposedDropdownMenuBox(
                                expanded = staffDropdownExpanded,
                                onExpandedChange = { staffDropdownExpanded = it },
                            ) {
                                OutlinedTextField(
                                    value = selectedStaff?.let { st ->
                                        val bal = staffMonthlyBalances[st.syncId] ?: st.monthlySalary
                                        "${st.name} (${FormatUtils.formatTaka(bal, isBengali)})"
                                    } ?: "",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(strings.selectStaffLabel) },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = staffDropdownExpanded)
                                    },
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                        .testTag("staff_payout_dropdown"),
                                )
                                ExposedDropdownMenu(
                                    expanded = staffDropdownExpanded,
                                    onDismissRequest = { staffDropdownExpanded = false },
                                ) {
                                    staffList.forEach { st ->
                                        val bal = staffMonthlyBalances[st.syncId] ?: st.monthlySalary
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(st.name, fontWeight = FontWeight.SemiBold)
                                                    Text(
                                                        text = "${strings.remainingPayableLabel}: ${FormatUtils.formatTaka(bal, isBengali)}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = if (bal < 0) semantic.expenseNegative else semantic.salePositive,
                                                    )
                                                }
                                            },
                                            onClick = {
                                                selectedStaff = st
                                                staffDropdownExpanded = false
                                            },
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = selectedStaff != null) {
                                selectedStaff?.let { st ->
                                    val bal = staffMonthlyBalances[st.syncId] ?: st.monthlySalary
                                    Surface(
                                        color = if (bal < 0) semantic.expenseContainer else semantic.saleContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = strings.staffBalancePreview,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (bal < 0) semantic.expenseNegative else semantic.salePositive,
                                            )
                                            Text(
                                                text = FormatUtils.formatTaka(bal, isBengali),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (bal < 0) semantic.expenseNegative else semantic.salePositive,
                                            )
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = strings.payoutTypeLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    FilterChip(
                                        selected = !isBeton,
                                        onClick = { isBeton = false },
                                        leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        label = { Text(strings.shaptaFull, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("payout_type_shapta"),
                                    )
                                    FilterChip(
                                        selected = isBeton,
                                        onClick = { isBeton = true },
                                        leadingIcon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        label = { Text(strings.betonFull, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("payout_type_beton"),
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = staffAmount,
                                onValueChange = {
                                    staffAmount = it
                                    staffError = null
                                },
                                label = { Text(strings.amountLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                leadingIcon = {
                                    Text("৳", style = MaterialTheme.typography.titleLarge, color = semantic.goldAccent)
                                },
                                isError = staffError != null,
                                supportingText = staffError?.let { m -> { Text(m) } },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("staff_payout_amount_input"),
                            )

                            OutlinedTextField(
                                value = staffNote,
                                onValueChange = { staffNote = it },
                                label = { Text(strings.noteLabel) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("staff_payout_note_input"),
                            )

                            Surface(
                                color = semantic.goldContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = semantic.onGoldContainer,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = strings.autoDeductHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = semantic.onGoldContainer,
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    val staff = selectedStaff ?: return@Button
                                    val amt = FormatUtils.parseFlexibleDouble(staffAmount)
                                    if (amt == null || amt <= 0.0) {
                                        staffError = strings.errorInvalidAmount
                                    } else {
                                        onAddStaffPayout(staff, isBeton, amt, staffNote.trim())
                                        staffAmount = ""
                                        staffNote = ""
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("save_staff_payout_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                            ) {
                                Text(strings.recordPayoutButton, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }

        // List changes based on mode so Staff Payouts stay clearly separate from General Expenses
        item {
            Text(
                text = if (isStaffMode) strings.todayStaffPayoutsTitle else strings.todayExpenseListTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        val activeList = if (isStaffMode) todayStaffPayouts else todayExpenses
        val emptyMsg = if (isStaffMode) strings.noStaffPayoutsToday else strings.noExpensesToday
        if (activeList.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = emptyMsg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else {
            items(activeList, key = { it.syncId }) { entry ->
                TransactionEntryCard(
                    item = entry,
                    strings = strings,
                    isBengali = isBengali,
                    onDelete = { pendingDelete = entry },
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    pendingDelete?.let { tx ->
        ConfirmDeleteDialog(
            title = strings.confirmDeleteTitle,
            message = strings.confirmDeleteEntry,
            confirmText = strings.deleteButton,
            cancelText = strings.cancelButton,
            onConfirm = { onDeleteEntry(tx.syncId) },
            onDismiss = { pendingDelete = null },
        )
    }
}
