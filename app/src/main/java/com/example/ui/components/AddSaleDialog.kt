package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.AppStrings
import com.example.ui.theme.LocalSemanticColors
import com.example.util.FormatUtils
import kotlinx.coroutines.delay

private enum class SaleItemCategory {
    THREE_PIECE, LUNGI, GOJ_KAPOR, OTHER
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddSaleDialog(
    strings: AppStrings,
    isBengali: Boolean,
    initialDate: String = FormatUtils.todayIso(),
    onDismiss: () -> Unit,
    onSave: (amount: Double, note: String, dateIso: String) -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val accent = semantic.salePositive
    val amountFocusRequester = remember { FocusRequester() }
    val scrollState = rememberScrollState()

    var selectedDate by remember(initialDate) { mutableStateOf(initialDate) }
    var showDatePicker by remember { mutableStateOf(false) }

    var selectedCategory by remember { mutableStateOf(SaleItemCategory.THREE_PIECE) }
    var selectedPieces by remember { mutableIntStateOf(1) }
    var isCustomPieces by remember { mutableStateOf(false) }
    var customPiecesText by remember { mutableStateOf("") }
    var gojText by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var extraNote by remember { mutableStateOf("") }

    var qtyError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var savedBadgeNonce by remember { mutableIntStateOf(0) }
    var showSavedBadge by remember { mutableStateOf(false) }

    LaunchedEffect(savedBadgeNonce) {
        if (savedBadgeNonce > 0) {
            showSavedBadge = true
            delay(2200L)
            showSavedBadge = false
        }
    }

    val categoryLabel: (SaleItemCategory) -> String = { cat ->
        when (cat) {
            SaleItemCategory.THREE_PIECE -> strings.itemThreePiece
            SaleItemCategory.LUNGI -> strings.itemLungi
            SaleItemCategory.GOJ_KAPOR -> strings.itemGojKapor
            SaleItemCategory.OTHER -> strings.itemOther
        }
    }

    val previewLabel = remember(
        selectedCategory,
        selectedPieces,
        isCustomPieces,
        customPiecesText,
        gojText,
        extraNote,
        isBengali,
        strings,
    ) {
        buildSaleNote(
            category = selectedCategory,
            categoryName = categoryLabel(selectedCategory),
            selectedPieces = selectedPieces,
            isCustomPieces = isCustomPieces,
            customPiecesText = customPiecesText,
            gojText = gojText,
            extraNote = extraNote,
            pcsUnit = strings.pcsUnit,
            gojUnit = strings.gojUnit,
            isBengali = isBengali,
        )
    }

    fun validateAndBuildNote(): Pair<Double, String>? {
        when (selectedCategory) {
            SaleItemCategory.THREE_PIECE, SaleItemCategory.LUNGI -> {
                if (isCustomPieces) {
                    val pcs = FormatUtils.parseFlexibleInt(customPiecesText)
                    if (pcs == null || pcs <= 0) {
                        qtyError = strings.errorInvalidPieces
                        return null
                    }
                }
            }
            SaleItemCategory.GOJ_KAPOR -> {
                val goj = FormatUtils.parseFlexibleDouble(gojText)
                if (goj == null || goj <= 0.0) {
                    qtyError = strings.errorInvalidGoj
                    return null
                }
            }
            SaleItemCategory.OTHER -> Unit
        }

        val amount = FormatUtils.parseFlexibleDouble(amountText)
        if (amount == null || amount <= 0.0) {
            amountError = strings.errorInvalidAmount
            return null
        }

        val formattedNote = buildSaleNote(
            category = selectedCategory,
            categoryName = categoryLabel(selectedCategory),
            selectedPieces = selectedPieces,
            isCustomPieces = isCustomPieces,
            customPiecesText = customPiecesText,
            gojText = gojText,
            extraNote = extraNote,
            pcsUnit = strings.pcsUnit,
            gojUnit = strings.gojUnit,
            isBengali = isBengali,
        )
        return amount to formattedNote
    }

    fun saveAndClose() {
        val result = validateAndBuildNote() ?: return
        onSave(result.first, result.second, selectedDate)
        onDismiss()
    }

    fun saveAndNext() {
        val result = validateAndBuildNote() ?: return
        onSave(result.first, result.second, selectedDate)
        amountText = ""
        extraNote = ""
        amountError = null
        qtyError = null
        if (selectedCategory == SaleItemCategory.THREE_PIECE || selectedCategory == SaleItemCategory.LUNGI) {
            selectedPieces = 1
            isCustomPieces = false
            customPiecesText = ""
        } else if (selectedCategory == SaleItemCategory.GOJ_KAPOR) {
            gojText = ""
        }
        savedBadgeNonce++
        runCatching { amountFocusRequester.requestFocus() }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.50f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { /* consume taps inside sheet */ },
                    ),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header with Close button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 6.dp, top = 12.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(semantic.saleContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.addSale.removePrefix("+ "),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = previewLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("quick_entry_cancel_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.closeLabel,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // Compact tappable Date Picker Chip + inline Saved confirmation pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showDatePicker = true }
                                .testTag("sale_date_picker_chip"),
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = strings.saleDateLabel,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = FormatUtils.formatShortDisplayDate(selectedDate, isBengali),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDropDown,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = showSavedBadge,
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            Surface(
                                color = semantic.saleContainer,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
                                modifier = Modifier.testTag("sale_saved_inline_badge"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = strings.savedInlineBadge.removePrefix("✓ "),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accent,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Scrollable Body (keeps inputs reachable above sticky bar & keyboard)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(scrollState)
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // 1. Item Category Selector
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.selectItemLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                SaleItemCategory.entries.forEach { cat ->
                                    val isSelected = selectedCategory == cat
                                    val icon = when (cat) {
                                        SaleItemCategory.THREE_PIECE -> Icons.Rounded.Checkroom
                                        SaleItemCategory.LUNGI -> Icons.Rounded.Checkroom
                                        SaleItemCategory.GOJ_KAPOR -> Icons.Rounded.Straighten
                                        SaleItemCategory.OTHER -> Icons.Rounded.MoreHoriz
                                    }
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            selectedCategory = cat
                                            qtyError = null
                                            if (cat == SaleItemCategory.THREE_PIECE || cat == SaleItemCategory.LUNGI) {
                                                selectedPieces = 1
                                                isCustomPieces = false
                                                customPiecesText = ""
                                            }
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = categoryLabel(cat),
                                                style = MaterialTheme.typography.labelLarge,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = semantic.saleContainer,
                                            selectedLabelColor = accent,
                                            selectedLeadingIconColor = accent,
                                        ),
                                        modifier = Modifier.testTag("sale_category_${cat.name.lowercase()}"),
                                    )
                                }
                            }
                        }

                        // 2. Dynamic Quantity Selector
                        AnimatedVisibility(
                            visible = selectedCategory == SaleItemCategory.THREE_PIECE ||
                                selectedCategory == SaleItemCategory.LUNGI
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = strings.selectQuantityLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(0.dp),
                                ) {
                                    (1..10).forEach { count ->
                                        val selected = !isCustomPieces && selectedPieces == count
                                        val countLabel = "${FormatUtils.formatNumber(count, isBengali)} ${strings.pcsUnit}"
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                isCustomPieces = false
                                                selectedPieces = count
                                                qtyError = null
                                            },
                                            label = {
                                                Text(
                                                    text = countLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                            ),
                                            modifier = Modifier.testTag("sale_qty_$count"),
                                        )
                                    }
                                    FilterChip(
                                        selected = isCustomPieces,
                                        onClick = {
                                            isCustomPieces = true
                                            qtyError = null
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = strings.customChipLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = semantic.goldContainer,
                                            selectedLabelColor = semantic.onGoldContainer,
                                            selectedLeadingIconColor = semantic.onGoldContainer,
                                        ),
                                        modifier = Modifier.testTag("sale_qty_custom"),
                                    )
                                }

                                AnimatedVisibility(visible = isCustomPieces) {
                                    OutlinedTextField(
                                        value = customPiecesText,
                                        onValueChange = {
                                            customPiecesText = it
                                            qtyError = null
                                        },
                                        label = { Text(strings.customPiecesLabel) },
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Next,
                                        ),
                                        singleLine = true,
                                        isError = qtyError != null,
                                        supportingText = qtyError?.let { m -> { Text(m) } },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 6.dp)
                                            .testTag("sale_custom_pieces_input"),
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = selectedCategory == SaleItemCategory.GOJ_KAPOR) {
                            OutlinedTextField(
                                value = gojText,
                                onValueChange = {
                                    gojText = it
                                    qtyError = null
                                },
                                label = { Text(strings.gojInputLabel) },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Next,
                                ),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Straighten,
                                        contentDescription = null,
                                        tint = accent,
                                    )
                                },
                                suffix = { Text(strings.gojUnit) },
                                singleLine = true,
                                isError = qtyError != null,
                                supportingText = qtyError?.let { m -> { Text(m) } },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sale_goj_input"),
                            )
                        }

                        // 3. Amount (৳) with IME Done -> Save & Close
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = {
                                amountText = it
                                amountError = null
                            },
                            label = { Text(strings.amountLabel) },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { saveAndClose() },
                            ),
                            singleLine = true,
                            isError = amountError != null,
                            supportingText = amountError?.let { msg -> { Text(msg) } },
                            leadingIcon = {
                                Text(
                                    text = "৳",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = accent,
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(amountFocusRequester)
                                .testTag("quick_entry_amount_input"),
                        )

                        // 4. Optional Extra Note
                        OutlinedTextField(
                            value = extraNote,
                            onValueChange = { extraNote = it },
                            label = { Text(strings.noteOptionalLabel) },
                            placeholder = { Text(strings.saleExtraNoteHint) },
                            singleLine = false,
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_entry_note_input"),
                        )

                        Spacer(Modifier.height(2.dp))
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Fixed Sticky Footer Bar (stays directly above the soft keyboard)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = { saveAndNext() },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, accent),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = accent,
                                containerColor = semantic.saleContainer.copy(alpha = 0.45f),
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1.05f)
                                .height(48.dp)
                                .testTag("sale_save_and_next_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = strings.saveAndNextButton,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Button(
                            onClick = { saveAndClose() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_entry_save_button"),
                        ) {
                            Text(
                                text = strings.saveButton,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = FormatUtils.millisFromDateIso(selectedDate),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = FormatUtils.dateIsoFromMillis(millis)
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("sale_date_confirm_button"),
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
}

private fun buildSaleNote(
    category: SaleItemCategory,
    categoryName: String,
    selectedPieces: Int,
    isCustomPieces: Boolean,
    customPiecesText: String,
    gojText: String,
    extraNote: String,
    pcsUnit: String,
    gojUnit: String,
    isBengali: Boolean,
): String {
    val base = when (category) {
        SaleItemCategory.THREE_PIECE, SaleItemCategory.LUNGI -> {
            val pcs = if (isCustomPieces) {
                FormatUtils.parseFlexibleInt(customPiecesText)?.takeIf { it > 0 }
            } else {
                selectedPieces
            }
            if (pcs != null) {
                "$categoryName • ${FormatUtils.formatNumber(pcs, isBengali)} $pcsUnit"
            } else {
                categoryName
            }
        }
        SaleItemCategory.GOJ_KAPOR -> {
            val goj = FormatUtils.parseFlexibleDouble(gojText)?.takeIf { it > 0.0 }
            if (goj != null) {
                "$categoryName • ${FormatUtils.formatDecimal(goj, isBengali)} $gojUnit"
            } else {
                categoryName
            }
        }
        SaleItemCategory.OTHER -> categoryName
    }
    val trimmedExtra = extraNote.trim()
    return if (trimmedExtra.isNotEmpty()) "$base — $trimmedExtra" else base
}
