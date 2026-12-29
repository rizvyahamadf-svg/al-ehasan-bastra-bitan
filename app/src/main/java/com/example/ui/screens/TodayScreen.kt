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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailySummary
import com.example.data.KhataPhotoEntity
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
import com.example.ui.components.TransactionEntryCard
import com.example.ui.theme.LocalSemanticColors
import com.example.util.FormatUtils
import com.example.util.KhataImageCache

private enum class TodayFilter { ALL, SALES, RETURNS, EXCHANGES, EXPENSES }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    summary: DailySummary,
    isViewingToday: Boolean,
    parties: List<PartyEntity>,
    devicesById: Map<String, ShopDeviceEntity> = emptyMap(),
    isUploadingPhoto: Boolean,
    strings: AppStrings,
    isBengali: Boolean,
    onShiftDate: (Int) -> Unit,
    onSelectDate: (String) -> Unit,
    onJumpToToday: () -> Unit,
    onAddSale: (type: TransactionType, amount: Double, note: String, dateIso: String, itemsJson: String?) -> Unit,
    onAddExpense: (amount: Double, note: String, dateIso: String) -> Unit,
    onUpdateEntry: (
        existing: TransactionEntity,
        newDate: String,
        newAmount: Double,
        newNote: String,
        newType: TransactionType?,
        newItemsJson: String?,
    ) -> Unit,
    onAddParty: (name: String, onCreated: (PartyEntity) -> Unit) -> Unit,
    onDeleteParty: (String) -> Unit,
    onSetSabekCash: (dateIso: String, amount: Double) -> Unit,
    onGetPreviousDayClosing: (dateIso: String) -> Double,
    onDeleteEntry: (String) -> Unit,
    onTakePhoto: (date: String) -> Unit,
    onPickGallery: (date: String) -> Unit,
    onViewPhoto: (KhataPhotoEntity) -> Unit,
) {
    val semantic = LocalSemanticColors.current
    var showDatePicker by remember { mutableStateOf(false) }
    var showSaleDialog by remember { mutableStateOf(false) }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var showSabekCashDialog by remember { mutableStateOf(false) }
    var editingSale by remember { mutableStateOf<TransactionEntity?>(null) }
    var editingExpense by remember { mutableStateOf<TransactionEntity?>(null) }
    var activeFilter by remember { mutableStateOf(TodayFilter.ALL) }
    var pendingDeleteTx by remember { mutableStateOf<TransactionEntity?>(null) }

    val filteredEntries by remember(summary.transactions) {
        derivedStateOf {
            when (activeFilter) {
                TodayFilter.ALL -> summary.transactions
                TodayFilter.SALES -> summary.transactions.filter { TransactionType.fromCode(it.type).isSaleFamily }
                TodayFilter.RETURNS -> summary.transactions.filter { TransactionType.fromCode(it.type) == TransactionType.RETURN }
                TodayFilter.EXCHANGES -> summary.transactions.filter { TransactionType.fromCode(it.type) == TransactionType.EXCHANGE }
                TodayFilter.EXPENSES -> summary.transactions.filter { TransactionType.fromCode(it.type) == TransactionType.EXPENSE_GENERAL }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Active Date Navigator Bar (< | tappable date badge | >) + Back to Today chip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isViewingToday) MaterialTheme.colorScheme.outlineVariant else semantic.goldAccent.copy(alpha = 0.6f),
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(
                            onClick = { onShiftDate(-1) },
                            modifier = Modifier.testTag("home_prev_date_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous day",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .minimumInteractiveComponentSize()
                                .clickable { showDatePicker = true }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("home_date_badge_button"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = if (isViewingToday) MaterialTheme.colorScheme.primary else semantic.onGoldContainer,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (isViewingToday) strings.todaySheetLabel else strings.selectedDaySheetLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isViewingToday) MaterialTheme.colorScheme.primary else semantic.onGoldContainer,
                                    maxLines = 1,
                                )
                            }
                            Text(
                                text = FormatUtils.formatDisplayDate(summary.date, isBengali),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        IconButton(
                            onClick = { onShiftDate(1) },
                            modifier = Modifier.testTag("home_next_date_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next day",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = !isViewingToday) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Surface(
                            color = semantic.goldContainer,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, semantic.goldAccent.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { onJumpToToday() }
                                .testTag("back_to_today_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Today,
                                    contentDescription = null,
                                    tint = semantic.onGoldContainer,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = strings.backToToday,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = semantic.onGoldContainer,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Hero Card: Cash in Hand = Sabek Cash + Sales - Expenses
        item {
            val isPositive = summary.cashInHand >= 0.0
            val heroGradient = if (isPositive) {
                Brush.linearGradient(listOf(Color(0xFF0F5C4A), Color(0xFF083C30)))
            } else {
                Brush.linearGradient(listOf(Color(0xFF991B1B), Color(0xFF6B1010)))
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = Color.Transparent,
                shadowElevation = 0.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(heroGradient)
                        .padding(18.dp),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = strings.cashInHand,
                                    tint = Color(0xFFE5BE67),
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            Text(
                                text = strings.cashInHand,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.88f),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        AutoShrinkAmountText(
                            text = FormatUtils.formatTaka(summary.cashInHand, isBengali),
                            baseStyle = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 28.sp,
                                lineHeight = 36.sp,
                                letterSpacing = 0.sp,
                            ),
                            minFontSize = 15.sp,
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .padding(vertical = 8.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // 1. Sabek Cash (tappable to edit)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .minimumInteractiveComponentSize()
                                    .clickable { showSabekCashDialog = true }
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                    .testTag("edit_sabek_cash_card"),
                                horizontalAlignment = Alignment.Start,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = strings.sabekCashLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFDE68A),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = strings.editSabekCashTitle,
                                        tint = Color(0xFFFDE68A),
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                AutoShrinkAmountText(
                                    text = FormatUtils.formatTaka(summary.sabekCash, isBengali),
                                    baseStyle = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.sp,
                                    ),
                                    minFontSize = 10.sp,
                                    color = Color.White,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(34.dp)
                                    .background(Color.White.copy(alpha = 0.2f))
                            )

                            // 2. Sales
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.Start,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TrendingUp,
                                        contentDescription = strings.totalSales,
                                        tint = Color(0xFF86EFAC),
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = strings.totalSales,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                AutoShrinkAmountText(
                                    text = FormatUtils.formatTaka(summary.totalSales, isBengali),
                                    baseStyle = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.sp,
                                    ),
                                    minFontSize = 10.sp,
                                    color = Color(0xFFBBF7D0),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(34.dp)
                                    .background(Color.White.copy(alpha = 0.2f))
                            )

                            // 3. Expenses
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.Start,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TrendingDown,
                                        contentDescription = strings.totalExpenses,
                                        tint = Color(0xFFFCA5A5),
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = strings.totalExpenses,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                AutoShrinkAmountText(
                                    text = FormatUtils.formatTaka(summary.totalExpenses, isBengali),
                                    baseStyle = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.sp,
                                    ),
                                    minFontSize = 10.sp,
                                    color = Color(0xFFFECACA),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { showSaleDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("quick_add_sale_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.salePositive,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = strings.addSale.removePrefix("+ "),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Button(
                    onClick = { showExpenseDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("quick_add_expense_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.expenseNegative,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = strings.addExpense.removePrefix("+ "),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Daily Sold Item Summary Strip (3 Piece, Lungi, Chador, Goj Kapor)
        item {
            DailySoldSummaryCard(
                itemSummary = summary.itemSummary,
                strings = strings,
                isBengali = isBengali,
            )
        }

        // Daily Khata Photo Section
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.khataPhotosTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = strings.khataPhotosSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (isUploadingPhoto) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onTakePhoto(summary.date) },
                            enabled = !isUploadingPhoto,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("today_camera_photo_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.takePhoto, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onPickGallery(summary.date) },
                            enabled = !isUploadingPhoto,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("today_gallery_photo_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.chooseGallery, maxLines = 1)
                        }
                    }

                    if (summary.photos.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Collections,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = strings.noPhotosToday,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(
                                items = summary.photos,
                                key = { it.syncId },
                                contentType = { "khata_photo" },
                            ) { photo ->
                                Box(
                                    modifier = Modifier
                                        .size(width = 96.dp, height = 114.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { onViewPhoto(photo) }
                                        .testTag("khata_photo_thumbnail"),
                                ) {
                                    KhataPhotoImage(
                                        photo = photo,
                                        contentDescription = strings.photoViewerTitle,
                                        contentScale = ContentScale.Crop,
                                        maxSizePx = KhataImageCache.THUMBNAIL_MAX_PX,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.56f),
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = FormatUtils.formatTime(photo.timestamp, isBengali),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 3.dp, horizontal = 4.dp),
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Entries header + filter chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.todayEntriesTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${FormatUtils.formatNumber(summary.entryCount, isBengali)} ${strings.entriesCountSuffix}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = activeFilter == TodayFilter.ALL,
                            onClick = { activeFilter = TodayFilter.ALL },
                            label = { Text(strings.filterAll, maxLines = 1) },
                            modifier = Modifier.testTag("today_filter_all"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeFilter == TodayFilter.SALES,
                            onClick = { activeFilter = TodayFilter.SALES },
                            label = { Text(strings.filterSales, maxLines = 1) },
                            modifier = Modifier.testTag("today_filter_sales"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeFilter == TodayFilter.RETURNS,
                            onClick = { activeFilter = TodayFilter.RETURNS },
                            label = { Text(strings.filterReturns, maxLines = 1) },
                            modifier = Modifier.testTag("today_filter_returns"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeFilter == TodayFilter.EXCHANGES,
                            onClick = { activeFilter = TodayFilter.EXCHANGES },
                            label = { Text(strings.filterExchanges, maxLines = 1) },
                            modifier = Modifier.testTag("today_filter_exchanges"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeFilter == TodayFilter.EXPENSES,
                            onClick = { activeFilter = TodayFilter.EXPENSES },
                            label = { Text(strings.filterExpenses, maxLines = 1) },
                            modifier = Modifier.testTag("today_filter_expenses"),
                        )
                    }
                }
            }
        }

        if (filteredEntries.isEmpty()) {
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
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Text(
                            text = strings.noEntriesToday,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = strings.noEntriesTodayTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(
                items = filteredEntries,
                key = { it.syncId },
                contentType = { "transaction" },
            ) { entry ->
                val isSaleFamily = TransactionType.fromCode(entry.type).isSaleFamily
                TransactionEntryCard(
                    item = entry,
                    strings = strings,
                    isBengali = isBengali,
                    devicesById = devicesById,
                    onEdit = {
                        if (isSaleFamily) editingSale = entry else editingExpense = entry
                    },
                    onDelete = { pendingDeleteTx = entry },
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = FormatUtils.millisFromDateIso(summary.date),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onSelectDate(FormatUtils.dateIsoFromMillis(millis))
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("home_date_confirm_button"),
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

    if (showSaleDialog) {
        AddSaleDialog(
            strings = strings,
            isBengali = isBengali,
            initialDate = summary.date,
            onDismiss = { showSaleDialog = false },
            onSave = onAddSale,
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

    if (showExpenseDialog) {
        AddExpenseDialog(
            strings = strings,
            isBengali = isBengali,
            parties = parties,
            initialDate = summary.date,
            onAddParty = onAddParty,
            onDeleteParty = onDeleteParty,
            onDismiss = { showExpenseDialog = false },
            onSave = onAddExpense,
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

    if (showSabekCashDialog) {
        EditSabekCashDialog(
            dateIso = summary.date,
            currentAmount = summary.sabekCash,
            previousDayClosing = onGetPreviousDayClosing(summary.date),
            strings = strings,
            isBengali = isBengali,
            onDismiss = { showSabekCashDialog = false },
            onSave = { amount -> onSetSabekCash(summary.date, amount) },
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
