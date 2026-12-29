package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ShopDeviceEntity
import com.example.data.StaffEntity
import com.example.data.StaffMonthlySummary
import com.example.data.TransactionEntity
import com.example.i18n.AppStrings
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.TransactionEntryCard
import com.example.ui.theme.LocalSemanticColors
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffScreen(
    monthIso: String,
    summaries: List<StaffMonthlySummary>,
    devicesById: Map<String, ShopDeviceEntity> = emptyMap(),
    strings: AppStrings,
    isBengali: Boolean,
    onShiftMonth: (Int) -> Unit,
    onSaveStaff: (existingId: String?, name: String, phone: String, role: String, salary: Double) -> Unit,
    onDeleteStaff: (String) -> Unit,
    onQuickPayout: (staff: StaffEntity, isBeton: Boolean, amount: Double, note: String) -> Unit,
    onDeleteTransaction: (String) -> Unit,
) {
    val semantic = LocalSemanticColors.current
    var showStaffForm by remember { mutableStateOf(false) }
    var editingStaff by remember { mutableStateOf<StaffEntity?>(null) }
    var staffToDelete by remember { mutableStateOf<StaffEntity?>(null) }
    var ledgerStaffId by remember { mutableStateOf<String?>(null) }
    var quickPayoutStaff by remember { mutableStateOf<StaffEntity?>(null) }
    var txToDelete by remember { mutableStateOf<TransactionEntity?>(null) }

    val totalPayroll by remember(summaries) {
        derivedStateOf { summaries.sumOf { it.staff.monthlySalary } }
    }
    val totalTaken by remember(summaries) {
        derivedStateOf { summaries.sumOf { it.totalTaken } }
    }
    val totalRemaining by remember(totalPayroll, totalTaken) {
        derivedStateOf { totalPayroll - totalTaken }
    }

    val selectedLedgerSummary by remember(summaries) {
        derivedStateOf { summaries.firstOrNull { it.staff.syncId == ledgerStaffId } }
    }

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
                    text = strings.staffTabTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        editingStaff = null
                        showStaffForm = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("add_staff_button"),
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.addStaffButton, maxLines = 1)
                }
            }
        }

        item {
            MonthSelectorBar(
                monthIso = monthIso,
                isBengali = isBengali,
                onPrevMonth = { onShiftMonth(-1) },
                onNextMonth = { onShiftMonth(1) },
            )
        }

        // Monthly Payroll Overview Strip
        if (summaries.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        PayrollStatColumn(
                            label = strings.totalPayrollLabel,
                            value = FormatUtils.formatTaka(totalPayroll, isBengali),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        PayrollStatColumn(
                            label = strings.totalTakenLabel,
                            value = FormatUtils.formatTaka(totalTaken, isBengali),
                            color = semantic.goldAccent,
                            modifier = Modifier.weight(1f),
                        )
                        PayrollStatColumn(
                            label = strings.totalRemainingLabel,
                            value = FormatUtils.formatTaka(totalRemaining, isBengali),
                            color = if (totalRemaining < 0) semantic.expenseNegative else semantic.salePositive,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        if (summaries.isEmpty()) {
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
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Text(
                            text = strings.noStaffTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = strings.noStaffSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(
                items = summaries,
                key = { it.staff.syncId },
                contentType = { "staff" },
            ) { summary ->
                StaffCard(
                    summary = summary,
                    strings = strings,
                    isBengali = isBengali,
                    onClick = { ledgerStaffId = summary.staff.syncId },
                    onEdit = {
                        editingStaff = summary.staff
                        showStaffForm = true
                    },
                    onDelete = { staffToDelete = summary.staff },
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showStaffForm) {
        StaffFormDialog(
            existing = editingStaff,
            strings = strings,
            onDismiss = { showStaffForm = false },
            onSave = { name, phone, role, salary ->
                onSaveStaff(editingStaff?.syncId, name, phone, role, salary)
                showStaffForm = false
            },
        )
    }

    staffToDelete?.let { staff ->
        ConfirmDeleteDialog(
            title = strings.confirmDeleteTitle,
            message = strings.confirmDeleteStaff,
            confirmText = strings.deleteButton,
            cancelText = strings.cancelButton,
            onConfirm = { onDeleteStaff(staff.syncId) },
            onDismiss = { staffToDelete = null },
        )
    }

    // Staff Monthly Ledger Modal Bottom Sheet
    selectedLedgerSummary?.let { ledger ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { ledgerStaffId = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ledger.staff.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${strings.staffLedgerTitle} • ${FormatUtils.formatDisplayMonth(monthIso, isBengali)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = { quickPayoutStaff = ledger.staff },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("ledger_give_payout_button"),
                    ) {
                        Text(strings.giveShaptaBeton, maxLines = 1)
                    }
                }

                // Balance Summary Inside Sheet
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        PayrollStatColumn(
                            label = strings.monthlySalaryLabel.substringBefore(" ("),
                            value = FormatUtils.formatTaka(ledger.staff.monthlySalary, isBengali),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        PayrollStatColumn(
                            label = strings.takenSoFarLabel,
                            value = FormatUtils.formatTaka(ledger.totalTaken, isBengali),
                            color = semantic.goldAccent,
                            modifier = Modifier.weight(1f),
                        )
                        PayrollStatColumn(
                            label = strings.remainingPayableLabel,
                            value = FormatUtils.formatTaka(ledger.remainingPayable, isBengali),
                            color = if (ledger.isOverdrawn) semantic.expenseNegative else semantic.salePositive,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                HorizontalDivider()

                if (ledger.payouts.isEmpty()) {
                    Text(
                        text = strings.noPayoutsThisMonth,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 18.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(
                            items = ledger.payouts,
                            key = { it.syncId },
                            contentType = { "payout" },
                        ) { payout ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = FormatUtils.formatDisplayDate(payout.date, isBengali),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 4.dp),
                                )
                                TransactionEntryCard(
                                    item = payout,
                                    strings = strings,
                                    isBengali = isBengali,
                                    devicesById = devicesById,
                                    onDelete = { txToDelete = payout },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    quickPayoutStaff?.let { staff ->
        QuickStaffPayoutDialog(
            staff = staff,
            strings = strings,
            onDismiss = { quickPayoutStaff = null },
            onSave = { isBeton, amount, note ->
                onQuickPayout(staff, isBeton, amount, note)
                quickPayoutStaff = null
            },
        )
    }

    txToDelete?.let { tx ->
        ConfirmDeleteDialog(
            title = strings.confirmDeleteTitle,
            message = strings.confirmDeleteEntry,
            confirmText = strings.deleteButton,
            cancelText = strings.cancelButton,
            onConfirm = { onDeleteTransaction(tx.syncId) },
            onDismiss = { txToDelete = null },
        )
    }
}

@Composable
private fun PayrollStatColumn(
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
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StaffCard(
    summary: StaffMonthlySummary,
    strings: AppStrings,
    isBengali: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val progressColor = when {
        summary.isOverdrawn -> semantic.expenseNegative
        summary.progressFraction >= 0.85f -> semantic.warning
        else -> semantic.salePositive
    }
    val pct = (summary.progressFraction * 100f).toInt().coerceAtLeast(0)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("staff_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (summary.isOverdrawn) 1.5.dp else 1.dp,
            color = if (summary.isOverdrawn) semantic.expenseNegative.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = summary.staff.name.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = summary.staff.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (summary.isOverdrawn) {
                            Surface(color = semantic.expenseContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = strings.overdrawnBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = semantic.expenseNegative,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        } else if (summary.isSettled) {
                            Surface(color = semantic.saleContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = strings.settledBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = semantic.salePositive,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (summary.staff.role.isNotBlank()) {
                            Text(
                                text = summary.staff.role,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        if (summary.staff.phone.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = summary.staff.phone,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_staff_button")) {
                    Icon(Icons.Outlined.Edit, contentDescription = strings.editButton, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_staff_button")) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = strings.deleteButton,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    PayrollStatColumn(
                        label = strings.monthlySalaryLabel.substringBefore(" ("),
                        value = FormatUtils.formatTaka(summary.staff.monthlySalary, isBengali),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    PayrollStatColumn(
                        label = strings.takenSoFarLabel,
                        value = FormatUtils.formatTaka(summary.totalTaken, isBengali),
                        color = semantic.goldAccent,
                        modifier = Modifier.weight(1f),
                    )
                    PayrollStatColumn(
                        label = strings.remainingPayableLabel,
                        value = FormatUtils.formatTaka(summary.remainingPayable, isBengali),
                        color = if (summary.isOverdrawn) semantic.expenseNegative else semantic.salePositive,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Visual Salary Progress Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { summary.progressFraction.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(CircleShape),
                        color = progressColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                    )
                    Text(
                        text = "${FormatUtils.formatNumber(pct, isBengali)}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = progressColor,
                    )
                }

                Text(
                    text = strings.tapToViewLedger,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun StaffFormDialog(
    existing: StaffEntity?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, role: String, salary: Double) -> Unit,
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var phone by remember { mutableStateOf(existing?.phone.orEmpty()) }
    var role by remember { mutableStateOf(existing?.role.orEmpty()) }
    var salary by remember {
        mutableStateOf(
            existing?.monthlySalary?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }.orEmpty()
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) strings.addStaffTitle else strings.editStaffTitle,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text(strings.staffNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("staff_form_name_input"),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(strings.staffPhoneLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("staff_form_phone_input"),
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text(strings.staffRoleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("staff_form_role_input"),
                )
                OutlinedTextField(
                    value = salary,
                    onValueChange = { salary = it; errorMsg = null },
                    label = { Text(strings.monthlySalaryLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    leadingIcon = { Text("৳", style = MaterialTheme.typography.titleMedium) },
                    singleLine = true,
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { m -> { Text(m) } },
                    modifier = Modifier.fillMaxWidth().testTag("staff_form_salary_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sal = salary.trim().replace(",", "").toDoubleOrNull()
                    if (name.isBlank() || sal == null || sal <= 0.0) {
                        errorMsg = strings.errorStaffNameSalary
                    } else {
                        onSave(name.trim(), phone.trim(), role.trim(), sal)
                    }
                },
                modifier = Modifier.testTag("staff_form_save_button"),
            ) {
                Text(strings.saveButton)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        },
    )
}

@Composable
private fun QuickStaffPayoutDialog(
    staff: StaffEntity,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (isBeton: Boolean, amount: Double, note: String) -> Unit,
) {
    val semantic = LocalSemanticColors.current
    var isBeton by remember { mutableStateOf(false) }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("${staff.name} • ${strings.giveShaptaBeton.removePrefix("+ ")}", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isBeton,
                        onClick = { isBeton = false },
                        leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(strings.shaptaLabel) },
                        modifier = Modifier.weight(1f),
                    )
                    FilterChip(
                        selected = isBeton,
                        onClick = { isBeton = true },
                        leadingIcon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(strings.betonLabel) },
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it; errorMsg = null },
                    label = { Text(strings.amountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    leadingIcon = { Text("৳", style = MaterialTheme.typography.titleMedium, color = semantic.goldAccent) },
                    singleLine = true,
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { m -> { Text(m) } },
                    modifier = Modifier.fillMaxWidth().testTag("quick_payout_amount_input"),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.noteLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = strings.autoDeductHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amount.trim().replace(",", "").toDoubleOrNull()
                    if (amt == null || amt <= 0.0) {
                        errorMsg = strings.errorInvalidAmount
                    } else {
                        onSave(isBeton, amt, note.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("quick_payout_save_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.saveButton)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        },
    )
}
