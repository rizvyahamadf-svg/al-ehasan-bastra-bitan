package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.rounded.AssignmentReturn
import androidx.compose.material.icons.rounded.SwapHoriz
import com.example.data.DailyItemSummary
import com.example.data.PartyEntity
import com.example.data.ShopDeviceEntity
import com.example.data.SyncStatus
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.i18n.AppStrings
import com.example.ui.theme.LocalSemanticColors
import com.example.util.FormatUtils

@Composable
fun SyncStatusBadge(
    status: SyncStatus,
    strings: AppStrings,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val (label, bg, fg, icon) = when (status) {
        SyncStatus.ONLINE_SYNCED -> Quad(
            strings.statusOnlineSynced,
            semantic.saleContainer,
            semantic.salePositive,
            Icons.Rounded.CloudDone
        )
        SyncStatus.OFFLINE_SAVED -> Quad(
            strings.statusOfflineSaved,
            semantic.warningContainer,
            semantic.warning,
            Icons.Rounded.CloudOff
        )
        SyncStatus.SYNCING -> Quad(
            strings.statusSyncing,
            semantic.goldContainer,
            semantic.onGoldContainer,
            Icons.Rounded.Sync
        )
        SyncStatus.LOCAL_MODE -> Quad(
            strings.statusLocalMode,
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.Smartphone
        )
    }

    val clickMod = if (onClick != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    } else Modifier

    Box(modifier = modifier.then(clickMod), contentAlignment = Alignment.Center) {
        Surface(
            color = bg,
            shape = CircleShape,
            border = BorderStroke(0.5.dp, fg.copy(alpha = 0.22f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (status == SyncStatus.SYNCING) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        strokeWidth = 1.6.dp,
                        color = fg,
                    )
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = fg,
                        modifier = Modifier.size(13.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun LanguageToggleChip(
    label: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onToggle)
            .testTag("language_toggle_button"),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
fun MonthSelectorBar(
    monthIso: String,
    isBengali: Boolean,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = onPrevMonth,
                modifier = Modifier.testTag("month_prev_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous month",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = FormatUtils.formatDisplayMonth(monthIso, isBengali),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            IconButton(
                onClick = onNextMonth,
                modifier = Modifier.testTag("month_next_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next month",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
fun TransactionEntryCard(
    item: TransactionEntity,
    strings: AppStrings,
    isBengali: Boolean,
    devicesById: Map<String, ShopDeviceEntity> = emptyMap(),
    onDelete: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
    showDateBadge: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val txType = TransactionType.fromCode(item.type)
    val (typeLabel, badgeBg, badgeFg, icon) = when (txType) {
        TransactionType.SALE -> Quad(
            strings.saleLabel,
            semantic.saleContainer,
            semantic.salePositive,
            Icons.Rounded.TrendingUp,
        )
        TransactionType.RETURN -> Quad(
            strings.returnBadge,
            semantic.warningContainer,
            semantic.warning,
            Icons.Rounded.AssignmentReturn,
        )
        TransactionType.EXCHANGE -> Quad(
            strings.exchangeBadge,
            semantic.exchangeContainer,
            semantic.exchange,
            Icons.Rounded.SwapHoriz,
        )
        TransactionType.EXPENSE_GENERAL -> Quad(
            strings.generalExpenseLabel,
            semantic.expenseContainer,
            semantic.expenseNegative,
            Icons.Rounded.ReceiptLong,
        )
        TransactionType.EXPENSE_STAFF_SHAPTA -> Quad(
            strings.shaptaLabel,
            semantic.goldContainer,
            semantic.onGoldContainer,
            Icons.Rounded.Payments,
        )
        TransactionType.EXPENSE_STAFF_BETON -> Quad(
            strings.betonLabel,
            semantic.warningContainer,
            semantic.onWarningContainer,
            Icons.Rounded.AccountBalanceWallet,
        )
    }

    val amountColor = when (txType) {
        TransactionType.SALE -> semantic.salePositive
        TransactionType.RETURN -> semantic.warning
        TransactionType.EXCHANGE -> when {
            item.amount > 0.0 -> semantic.salePositive
            item.amount < 0.0 -> semantic.expenseNegative
            else -> semantic.exchange
        }
        else -> semantic.expenseNegative
    }

    val formattedAmount = remember(txType, item.amount, isBengali) {
        when (txType) {
            TransactionType.SALE -> FormatUtils.formatTaka(item.amount, isBengali, showSign = true)
            TransactionType.RETURN -> "-${FormatUtils.formatTaka(item.amount, isBengali)}"
            TransactionType.EXCHANGE -> when {
                item.amount > 0.0 -> FormatUtils.formatTaka(item.amount, isBengali, showSign = true)
                item.amount < 0.0 -> "-${FormatUtils.formatTaka(-item.amount, isBengali)}"
                else -> FormatUtils.formatTaka(0.0, isBengali)
            }
            else -> "-${FormatUtils.formatTaka(item.amount, isBengali)}"
        }
    }

    val matchedDevice = remember(devicesById, item.addedByDeviceId) {
        item.addedByDeviceId?.takeIf { it.isNotBlank() }?.let { devicesById[it] }
    }
    val hasAuthor = item.addedBy.isNotBlank() || matchedDevice != null
    val authorDisplayName = remember(matchedDevice?.userName, item.addedBy) {
        matchedDevice?.userName?.takeIf { it.isNotBlank() } ?: item.addedBy.trim()
    }

    val cardClickMod = if (onEdit != null) {
        Modifier.clickable(onClick = onEdit)
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(cardClickMod),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = if (onDelete != null || onEdit != null) 4.dp else 14.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = typeLabel,
                    tint = badgeFg,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(Modifier.width(12.dp))

            val displayNote = remember(item.note, txType, typeLabel, isBengali) {
                if (txType == TransactionType.EXPENSE_GENERAL) {
                    FormatUtils.normalizeExpenseNote(item.note, isBengali).ifBlank { typeLabel }
                } else {
                    item.note.ifBlank { typeLabel }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayNote,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = typeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1,
                        )
                    }
                    if (!item.staffName.isNullOrBlank()) {
                        Text(
                            text = item.staffName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                val timePart = remember(item.date, item.timestamp, showDateBadge, isBengali) {
                    if (showDateBadge) {
                        "${FormatUtils.formatShortDisplayDate(item.date, isBengali)} • ${FormatUtils.formatTime(item.timestamp, isBengali)}"
                    } else {
                        FormatUtils.formatTime(item.timestamp, isBengali)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (hasAuthor) {
                        DeviceAvatar(
                            deviceId = matchedDevice?.deviceId ?: item.addedByDeviceId,
                            displayName = authorDisplayName,
                            photoBase64 = matchedDevice?.photoBase64,
                            updatedAt = matchedDevice?.updatedAt ?: 0L,
                            size = 17.dp,
                            borderWidth = 0.5.dp,
                            modifier = Modifier.size(17.dp),
                        )
                        Text(
                            text = "$authorDisplayName • $timePart",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        Text(
                            text = timePart,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(Modifier.width(6.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formattedAmount,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = amountColor,
                    maxLines = 1,
                )
            }

            if (onEdit != null) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_entry_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = strings.editButton,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_entry_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = strings.deleteButton,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickEntryDialog(
    isSale: Boolean,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (amount: Double, note: String) -> Unit,
) {
    val semantic = LocalSemanticColors.current
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val accent = if (isSale) semantic.salePositive else semantic.expenseNegative

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isSale) semantic.saleContainer else semantic.expenseContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isSale) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                    contentDescription = null,
                    tint = accent,
                )
            }
        },
        title = {
            Text(
                text = if (isSale) strings.addSale.removePrefix("+ ") else strings.addExpense.removePrefix("+ "),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!isSale) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        strings.quickNotesGeneral.forEach { preset ->
                            SuggestionChip(
                                onClick = { noteText = preset },
                                label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMsg = null
                    },
                    label = { Text(strings.amountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg -> { Text(msg) } },
                    leadingIcon = {
                        Text(
                            text = "৳",
                            style = MaterialTheme.typography.titleLarge,
                            color = accent,
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_entry_amount_input"),
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(strings.noteLabel) },
                    placeholder = {
                        Text(if (isSale) strings.saleNoteHint else strings.expenseNoteHint)
                    },
                    singleLine = false,
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_entry_note_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = FormatUtils.parseFlexibleDouble(amountText)
                    if (value == null || value <= 0.0) {
                        errorMsg = strings.errorInvalidAmount
                    } else {
                        onSave(value, noteText.trim())
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                modifier = Modifier.testTag("quick_entry_save_button"),
            ) {
                Text(strings.saveButton)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelButton)
            }
        },
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    confirmText: String,
    cancelText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = Color.White,
                ),
                modifier = Modifier.testTag("confirm_delete_button"),
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(cancelText)
            }
        },
    )
}

@Composable
fun AutoShrinkAmountText(
    text: String,
    baseStyle: TextStyle,
    minFontSize: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
) {
    var fontSize by remember(text, baseStyle.fontSize) { mutableStateOf(baseStyle.fontSize) }
    Text(
        text = text,
        style = baseStyle.copy(
            fontSize = fontSize,
            lineHeight = (fontSize.value * 1.25f).sp,
        ),
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        onTextLayout = { layoutResult ->
            if ((layoutResult.hasVisualOverflow || layoutResult.didOverflowWidth) && fontSize > minFontSize) {
                val next = (fontSize.value - 1.5f).coerceAtLeast(minFontSize.value)
                fontSize = next.sp
            }
        },
        modifier = modifier,
    )
}

@Composable
fun EditSabekCashDialog(
    dateIso: String,
    currentAmount: Double,
    previousDayClosing: Double,
    strings: AppStrings,
    isBengali: Boolean,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val prevDateIso = remember(dateIso) { FormatUtils.shiftDate(dateIso, -1) }
    var amountText by remember(dateIso, currentAmount) {
        mutableStateOf(
            if (currentAmount == 0.0) "" else FormatUtils.formatDecimal(currentAmount, isBengali = false)
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(semantic.goldContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    tint = semantic.onGoldContainer,
                )
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = strings.editSabekCashTitle,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = FormatUtils.formatShortDisplayDate(dateIso, isBengali),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMsg = null
                    },
                    label = { Text("${strings.sabekCashLabel} (৳)") },
                    placeholder = { Text(strings.sabekCashHint) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg -> { Text(msg) } },
                    leadingIcon = {
                        Text(
                            text = "৳",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sabek_cash_input"),
                )

                FilledTonalButton(
                    onClick = {
                        amountText = FormatUtils.formatDecimal(previousDayClosing, isBengali = false)
                        errorMsg = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("carry_prev_day_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = strings.carryFromPrevDay,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${FormatUtils.formatShortDisplayDate(prevDateIso, isBengali)}: ${FormatUtils.formatTaka(previousDayClosing, isBengali)}",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = amountText.trim()
                    if (trimmed.isEmpty()) {
                        onSave(0.0)
                        onDismiss()
                    } else {
                        val parsed = FormatUtils.parseFlexibleDouble(trimmed)
                        if (parsed == null) {
                            errorMsg = strings.errorInvalidAmount
                        } else {
                            onSave(parsed)
                            onDismiss()
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("sabek_cash_save_button"),
            ) {
                Text(strings.saveButton)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelButton)
            }
        },
    )
}

@Composable
fun DailySoldSummaryCard(
    itemSummary: DailyItemSummary,
    strings: AppStrings,
    isBengali: Boolean,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_sold_summary_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(semantic.saleContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = semantic.salePositive,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = strings.dailySoldSummaryTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SoldItemStatTile(
                    label = strings.shortThreePiece,
                    value = "${FormatUtils.formatNumber(itemSummary.threePiecePcs, isBengali)} ${strings.pcsUnit}",
                    accent = semantic.salePositive,
                    bg = semantic.saleContainer.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f),
                )
                SoldItemStatTile(
                    label = strings.shortLungi,
                    value = "${FormatUtils.formatNumber(itemSummary.lungiPcs, isBengali)} ${strings.pcsUnit}",
                    accent = MaterialTheme.colorScheme.primary,
                    bg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f),
                )
                SoldItemStatTile(
                    label = strings.shortChador,
                    value = "${FormatUtils.formatNumber(itemSummary.chadorPcs, isBengali)} ${strings.pcsUnit}",
                    accent = semantic.onGoldContainer,
                    bg = semantic.goldContainer.copy(alpha = 0.50f),
                    modifier = Modifier.weight(1f),
                )
                SoldItemStatTile(
                    label = strings.shortGoj,
                    value = "${FormatUtils.formatDecimal(itemSummary.gojKaporTotal, isBengali)} ${strings.gojUnit}",
                    accent = Color(0xFF1D4ED8),
                    bg = Color(0xFFEFF6FF),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SoldItemStatTile(
    label: String,
    value: String,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        AutoShrinkAmountText(
            text = value,
            baseStyle = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp,
            ),
            minFontSize = 10.sp,
            color = accent,
            modifier = Modifier,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun PartySelectorSection(
    parties: List<PartyEntity>,
    selectedPartyName: String,
    strings: AppStrings,
    onSelectParty: (String) -> Unit,
    onAddParty: (name: String, onCreated: (PartyEntity) -> Unit) -> Unit,
    onDeleteParty: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    var showAddPartyDialog by remember { mutableStateOf(false) }
    var partyPendingDelete by remember { mutableStateOf<PartyEntity?>(null) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = semantic.goldContainer.copy(alpha = 0.28f),
        border = BorderStroke(1.dp, semantic.goldAccent.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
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
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = semantic.onGoldContainer,
                )
            }

            if (parties.isEmpty()) {
                Text(
                    text = strings.noPartiesSavedHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                parties.forEach { party ->
                    val isSelected = selectedPartyName.equals(party.name, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .combinedClickable(
                                onClick = { onSelectParty(party.name) },
                                onLongClick = { partyPendingDelete = party },
                            )
                            .testTag("party_chip_${party.name}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = party.name,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable { partyPendingDelete = party },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = strings.deleteButton,
                                    tint = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                    },
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }

                // "+ Add Party" button chip
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showAddPartyDialog = true }
                        .testTag("add_new_party_chip"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = strings.addPartyButton,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }

    if (showAddPartyDialog) {
        var newName by remember { mutableStateOf("") }
        var nameError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showAddPartyDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            title = {
                Text(
                    text = strings.addPartyButton.removePrefix("+ "),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = {
                        newName = it
                        nameError = null
                    },
                    label = { Text(strings.partyCategoryLabel) },
                    placeholder = { Text(strings.newPartyNameHint) },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = nameError?.let { m -> { Text(m) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_party_name_input"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = newName.trim()
                        if (trimmed.isEmpty()) {
                            nameError = strings.errorNameRequired
                        } else {
                            onAddParty(trimmed) { created ->
                                onSelectParty(created.name)
                            }
                            showAddPartyDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_new_party_button"),
                ) {
                    Text(strings.saveButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPartyDialog = false }) {
                    Text(strings.cancelButton)
                }
            },
        )
    }

    partyPendingDelete?.let { party ->
        ConfirmDeleteDialog(
            title = strings.confirmDeleteTitle,
            message = "${strings.confirmDeleteParty}\n\"${party.name}\"",
            confirmText = strings.deleteButton,
            cancelText = strings.cancelButton,
            onConfirm = {
                onDeleteParty(party.syncId)
                if (selectedPartyName.equals(party.name, ignoreCase = true)) {
                    onSelectParty("")
                }
            },
            onDismiss = { partyPendingDelete = null },
        )
    }
}
