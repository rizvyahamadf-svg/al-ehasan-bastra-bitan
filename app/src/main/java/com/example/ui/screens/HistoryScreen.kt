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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import coil.compose.AsyncImage
import com.example.data.DailySummary
import com.example.data.KhataPhotoEntity
import com.example.data.MonthlySummary
import com.example.i18n.AppStrings
import com.example.ui.components.AutoShrinkAmountText
import com.example.ui.components.EditSabekCashDialog
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.TransactionEntryCard
import com.example.ui.theme.LocalSemanticColors
import com.example.util.FormatUtils
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    monthlySummary: MonthlySummary,
    strings: AppStrings,
    isBengali: Boolean,
    onShiftMonth: (Int) -> Unit,
    onSetMonth: (String) -> Unit,
    onLookupDate: (String) -> DailySummary,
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

    val selectedDaySummary = remember(selectedDateIso, monthlySummary) {
        selectedDateIso?.let { dateIso ->
            monthlySummary.dailySummaries.firstOrNull { it.date == dateIso }
                ?: onLookupDate(dateIso)
        }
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

        item {
            MonthSelectorBar(
                monthIso = monthlySummary.monthKey,
                isBengali = isBengali,
                onPrevMonth = { onShiftMonth(-1) },
                onNextMonth = { onShiftMonth(1) },
            )
        }

        // Monthly Summary Card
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
            items(monthlySummary.dailySummaries, key = { it.date }) { day ->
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = FormatUtils.formatDisplayDate(day.date, isBengali),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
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
                            items(day.photos, key = { it.syncId }) { photo ->
                                val model: Any = remember(photo.localPath, photo.remoteUrl) {
                                    val f = File(photo.localPath)
                                    if (photo.localPath.isNotBlank() && f.exists()) f else photo.remoteUrl ?: f
                                }
                                Box(
                                    modifier = Modifier
                                        .size(width = 92.dp, height = 110.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onViewPhoto(photo) },
                                ) {
                                    AsyncImage(
                                        model = model,
                                        contentDescription = strings.photoViewerTitle,
                                        contentScale = ContentScale.Crop,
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
                    items(day.transactions, key = { it.syncId }) { tx ->
                        TransactionEntryCard(
                            item = tx,
                            strings = strings,
                            isBengali = isBengali,
                            onDelete = null,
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
