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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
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
    onDelete: (() -> Unit)? = null,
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

    val amountColor = if (txType == TransactionType.SALE) {
        semantic.salePositive
    } else {
        semantic.expenseNegative
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = if (onDelete != null) 4.dp else 14.dp, top = 12.dp, bottom = 12.dp),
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

            val displayNote = if (txType == TransactionType.EXPENSE_GENERAL) {
                FormatUtils.normalizeExpenseNote(item.note, isBengali).ifBlank { typeLabel }
            } else {
                item.note.ifBlank { typeLabel }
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
                            style = MaterialTheme.typography.labelSmall,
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
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${FormatUtils.formatTime(item.timestamp, isBengali)}  •  ${strings.addedByPrefix} ${item.addedBy}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (txType == TransactionType.SALE) {
                        FormatUtils.formatTaka(item.amount, isBengali, showSign = true)
                    } else {
                        "-${FormatUtils.formatTaka(item.amount, isBengali)}"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = amountColor,
                    maxLines = 1,
                )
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
                        modifier = Modifier.size(20.dp),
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
