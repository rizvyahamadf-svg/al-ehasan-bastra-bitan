package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.AppStrings
import com.example.ui.theme.LocalSemanticColors
import com.example.util.FormatUtils

private enum class SaleItemCategory {
    THREE_PIECE, LUNGI, GOJ_KAPOR, OTHER
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddSaleDialog(
    strings: AppStrings,
    isBengali: Boolean,
    onDismiss: () -> Unit,
    onSave: (amount: Double, note: String) -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val accent = semantic.salePositive

    var selectedCategory by remember { mutableStateOf(SaleItemCategory.THREE_PIECE) }
    var selectedPieces by remember { mutableIntStateOf(1) }
    var isCustomPieces by remember { mutableStateOf(false) }
    var customPiecesText by remember { mutableStateOf("") }
    var gojText by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var extraNote by remember { mutableStateOf("") }

    var qtyError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }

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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .heightIn(max = 680.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(semantic.saleContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = accent,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.addSale.removePrefix("+ "),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = previewLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // 1. Item Category Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.selectItemLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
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
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.selectQuantityLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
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
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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

                    // 3. Amount (৳)
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            amountText = it
                            amountError = null
                        },
                        label = { Text(strings.amountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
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
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Pinned Footer Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("quick_entry_cancel_button"),
                    ) {
                        Text(strings.cancelButton)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            // Validate quantity when applicable
                            when (selectedCategory) {
                                SaleItemCategory.THREE_PIECE, SaleItemCategory.LUNGI -> {
                                    if (isCustomPieces) {
                                        val pcs = FormatUtils.parseFlexibleInt(customPiecesText)
                                        if (pcs == null || pcs <= 0) {
                                            qtyError = strings.errorInvalidPieces
                                            return@Button
                                        }
                                    }
                                }
                                SaleItemCategory.GOJ_KAPOR -> {
                                    val goj = FormatUtils.parseFlexibleDouble(gojText)
                                    if (goj == null || goj <= 0.0) {
                                        qtyError = strings.errorInvalidGoj
                                        return@Button
                                    }
                                }
                                SaleItemCategory.OTHER -> Unit
                            }

                            val amount = FormatUtils.parseFlexibleDouble(amountText)
                            if (amount == null || amount <= 0.0) {
                                amountError = strings.errorInvalidAmount
                                return@Button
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
                            onSave(amount, formattedNote)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("quick_entry_save_button"),
                    ) {
                        Text(
                            text = strings.saveButton,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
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
