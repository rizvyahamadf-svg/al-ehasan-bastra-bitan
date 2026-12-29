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
import androidx.compose.material.icons.rounded.AssignmentReturn
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.i18n.AppStrings
import com.example.ui.theme.LocalSemanticColors
import com.example.util.ExchangeCashDirection
import com.example.util.FormatUtils
import com.example.util.SaleItemCategory
import com.example.util.SaleLineItem
import com.example.util.TransactionNoteHelper
import kotlinx.coroutines.delay
import kotlin.math.abs

private data class ItemDraftState(
    val category: SaleItemCategory = SaleItemCategory.THREE_PIECE,
    val selectedPieces: Int = 1,
    val isCustomPieces: Boolean = false,
    val customPiecesText: String = "",
    val gojText: String = "",
) {
    fun toLineItemOrNull(): SaleLineItem? = when (category) {
        SaleItemCategory.THREE_PIECE, SaleItemCategory.LUNGI, SaleItemCategory.CHADOR -> {
            val pcs = if (isCustomPieces) {
                FormatUtils.parseFlexibleInt(customPiecesText)?.takeIf { it > 0 }
            } else {
                selectedPieces.coerceAtLeast(1)
            }
            pcs?.let { SaleLineItem(category, it.toDouble(), "pcs") }
        }
        SaleItemCategory.GOJ_KAPOR -> {
            val goj = FormatUtils.parseFlexibleDouble(gojText)?.takeIf { it > 0.0 }
            goj?.let { SaleLineItem(category, it, "goj") }
        }
        SaleItemCategory.OTHER -> SaleLineItem(category, 1.0, "")
    }

    fun validationError(strings: AppStrings): String? = when (category) {
        SaleItemCategory.THREE_PIECE, SaleItemCategory.LUNGI, SaleItemCategory.CHADOR -> {
            if (isCustomPieces) {
                val pcs = FormatUtils.parseFlexibleInt(customPiecesText)
                if (pcs == null || pcs <= 0) strings.errorInvalidPieces else null
            } else null
        }
        SaleItemCategory.GOJ_KAPOR -> {
            val goj = FormatUtils.parseFlexibleDouble(gojText)
            if (goj == null || goj <= 0.0) strings.errorInvalidGoj else null
        }
        SaleItemCategory.OTHER -> null
    }

    companion object {
        fun fromLineItem(item: SaleLineItem): ItemDraftState {
            return when (item.category) {
                SaleItemCategory.THREE_PIECE, SaleItemCategory.LUNGI, SaleItemCategory.CHADOR -> {
                    val pcs = item.pieces.coerceAtLeast(1)
                    if (pcs in 1..10) {
                        ItemDraftState(category = item.category, selectedPieces = pcs)
                    } else {
                        ItemDraftState(
                            category = item.category,
                            isCustomPieces = true,
                            customPiecesText = pcs.toString(),
                        )
                    }
                }
                SaleItemCategory.GOJ_KAPOR -> ItemDraftState(
                    category = item.category,
                    gojText = if (item.quantity > 0.0) FormatUtils.formatDecimal(item.quantity, isBengali = false) else "",
                )
                SaleItemCategory.OTHER -> ItemDraftState(category = SaleItemCategory.OTHER)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddSaleDialog(
    strings: AppStrings,
    isBengali: Boolean,
    initialDate: String = FormatUtils.todayIso(),
    editingTransaction: TransactionEntity? = null,
    onDismiss: () -> Unit,
    onSave: (type: TransactionType, amount: Double, note: String, dateIso: String, itemsJson: String?) -> Unit,
) {
    val isEditMode = editingTransaction != null
    val semantic = LocalSemanticColors.current
    val amountFocusRequester = remember { FocusRequester() }
    val scrollState = rememberScrollState()

    val initialType = remember(editingTransaction?.syncId) {
        val code = editingTransaction?.type
        if (code != null) {
            val t = TransactionType.fromCode(code)
            if (t.isSaleFamily) t else TransactionType.SALE
        } else {
            TransactionType.SALE
        }
    }
    val initialSaleItems = remember(editingTransaction?.syncId) {
        if (editingTransaction != null && (initialType == TransactionType.SALE || initialType == TransactionType.RETURN)) {
            TransactionNoteHelper.extractSaleOrReturnItems(editingTransaction)
        } else {
            null
        }
    }
    val initialExchange = remember(editingTransaction?.syncId) {
        if (editingTransaction != null && initialType == TransactionType.EXCHANGE) {
            TransactionNoteHelper.decodeExchangeJson(editingTransaction)
        } else {
            null
        }
    }

    var mode by remember(editingTransaction?.syncId) { mutableStateOf(initialType) }
    var selectedDate by remember(editingTransaction?.syncId, initialDate) {
        mutableStateOf(editingTransaction?.date ?: initialDate)
    }
    var showDatePicker by remember { mutableStateOf(false) }

    // Sale / Return state (single-item fast path + multi-item locked chips)
    var lockedItems by remember(editingTransaction?.syncId) {
        mutableStateOf(
            if (initialSaleItems != null && initialSaleItems.first.size > 1) {
                initialSaleItems.first
            } else {
                emptyList()
            }
        )
    }
    var saleDraft by remember(editingTransaction?.syncId) {
        mutableStateOf(
            if (initialSaleItems != null && initialSaleItems.first.size == 1) {
                ItemDraftState.fromLineItem(initialSaleItems.first[0])
            } else {
                ItemDraftState()
            }
        )
    }
    var salePickerTouched by remember(editingTransaction?.syncId) {
        mutableStateOf(!(initialSaleItems != null && initialSaleItems.first.size > 1))
    }

    // Exchange state (Returned + Given multi-item chip lists + price difference)
    var returnedLockedItems by remember(editingTransaction?.syncId) {
        mutableStateOf(
            if (initialExchange != null && initialExchange.returnedItems.size > 1) {
                initialExchange.returnedItems
            } else {
                emptyList()
            }
        )
    }
    var returnedDraft by remember(editingTransaction?.syncId) {
        mutableStateOf(
            if (initialExchange != null && initialExchange.returnedItems.size == 1) {
                ItemDraftState.fromLineItem(initialExchange.returnedItems[0])
            } else {
                ItemDraftState(category = SaleItemCategory.LUNGI)
            }
        )
    }
    var returnedTouched by remember(editingTransaction?.syncId) {
        mutableStateOf(!(initialExchange != null && initialExchange.returnedItems.size > 1))
    }

    var givenLockedItems by remember(editingTransaction?.syncId) {
        mutableStateOf(
            if (initialExchange != null && initialExchange.givenItems.size > 1) {
                initialExchange.givenItems
            } else {
                emptyList()
            }
        )
    }
    var givenDraft by remember(editingTransaction?.syncId) {
        mutableStateOf(
            if (initialExchange != null && initialExchange.givenItems.size == 1) {
                ItemDraftState.fromLineItem(initialExchange.givenItems[0])
            } else {
                ItemDraftState(category = SaleItemCategory.THREE_PIECE)
            }
        )
    }
    var givenTouched by remember(editingTransaction?.syncId) {
        mutableStateOf(!(initialExchange != null && initialExchange.givenItems.size > 1))
    }

    var exchangeCashDirection by remember(editingTransaction?.syncId) {
        mutableStateOf(initialExchange?.cashDirection ?: ExchangeCashDirection.CUSTOMER_PAID)
    }

    var amountText by remember(editingTransaction?.syncId) {
        mutableStateOf(
            when {
                editingTransaction == null -> ""
                initialType == TransactionType.EXCHANGE -> {
                    val mag = abs(editingTransaction.amount)
                    if (mag == 0.0) "" else FormatUtils.formatDecimal(mag, isBengali = false)
                }
                else -> FormatUtils.formatDecimal(editingTransaction.amount, isBengali = false)
            }
        )
    }
    var extraNote by remember(editingTransaction?.syncId) {
        mutableStateOf(initialExchange?.extraNote ?: initialSaleItems?.second.orEmpty())
    }

    var saleQtyError by remember { mutableStateOf<String?>(null) }
    var retQtyError by remember { mutableStateOf<String?>(null) }
    var givQtyError by remember { mutableStateOf<String?>(null) }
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

    val accent = when (mode) {
        TransactionType.SALE -> semantic.salePositive
        TransactionType.RETURN -> semantic.warning
        TransactionType.EXCHANGE -> semantic.exchange
        else -> semantic.salePositive
    }
    val accentContainer = when (mode) {
        TransactionType.SALE -> semantic.saleContainer
        TransactionType.RETURN -> semantic.warningContainer
        TransactionType.EXCHANGE -> semantic.exchangeContainer
        else -> semantic.saleContainer
    }
    val headerIcon = when {
        isEditMode -> Icons.Rounded.Edit
        mode == TransactionType.RETURN -> Icons.Rounded.AssignmentReturn
        mode == TransactionType.EXCHANGE -> Icons.Rounded.SwapHoriz
        else -> Icons.Rounded.TrendingUp
    }
    val headerTitle = when {
        isEditMode && mode == TransactionType.RETURN -> strings.editReturnTitle
        isEditMode && mode == TransactionType.EXCHANGE -> strings.editExchangeTitle
        isEditMode -> strings.editSaleTitle
        mode == TransactionType.RETURN -> strings.returnLabel
        mode == TransactionType.EXCHANGE -> strings.exchangeLabel
        else -> strings.addSale.removePrefix("+ ")
    }

    val effectiveSalePreviewItems = remember(lockedItems, saleDraft, salePickerTouched) {
        val pending = if (salePickerTouched) saleDraft.toLineItemOrNull() else null
        if (pending != null) lockedItems + pending else lockedItems
    }
    val effectiveRetPreviewItems = remember(returnedLockedItems, returnedDraft, returnedTouched) {
        val pending = if (returnedTouched) returnedDraft.toLineItemOrNull() else null
        if (pending != null) returnedLockedItems + pending else returnedLockedItems
    }
    val effectiveGivPreviewItems = remember(givenLockedItems, givenDraft, givenTouched) {
        val pending = if (givenTouched) givenDraft.toLineItemOrNull() else null
        if (pending != null) givenLockedItems + pending else givenLockedItems
    }

    val previewLabel = remember(
        mode,
        effectiveSalePreviewItems,
        effectiveRetPreviewItems,
        effectiveGivPreviewItems,
        extraNote,
        isBengali,
        strings,
    ) {
        if (mode == TransactionType.EXCHANGE) {
            TransactionNoteHelper.buildExchangeDisplayNote(
                returnedItems = effectiveRetPreviewItems,
                givenItems = effectiveGivPreviewItems,
                extraNote = extraNote,
                strings = strings,
                isBengali = isBengali,
            )
        } else {
            TransactionNoteHelper.buildMultiItemDisplayNote(
                items = effectiveSalePreviewItems,
                extraNote = extraNote,
                strings = strings,
                isBengali = isBengali,
            )
        }
    }

    fun lockCurrentSaleDraft(): Boolean {
        val err = saleDraft.validationError(strings)
        if (err != null) {
            saleQtyError = err
            return false
        }
        val item = saleDraft.toLineItemOrNull()
        if (item == null) {
            saleQtyError = strings.errorInvalidGoj
            return false
        }
        lockedItems = lockedItems + item
        saleQtyError = null
        // Prepare next clean slot without auto-duplicating if user immediately hits Save
        val nextCat = when (saleDraft.category) {
            SaleItemCategory.LUNGI -> SaleItemCategory.THREE_PIECE
            SaleItemCategory.THREE_PIECE -> SaleItemCategory.LUNGI
            else -> SaleItemCategory.THREE_PIECE
        }
        saleDraft = ItemDraftState(category = nextCat, selectedPieces = 1)
        salePickerTouched = false
        return true
    }

    fun lockCurrentReturnedDraft(): Boolean {
        val err = returnedDraft.validationError(strings)
        if (err != null) {
            retQtyError = err
            return false
        }
        val item = returnedDraft.toLineItemOrNull() ?: return false
        returnedLockedItems = returnedLockedItems + item
        retQtyError = null
        returnedDraft = ItemDraftState(category = returnedDraft.category, selectedPieces = 1)
        returnedTouched = false
        return true
    }

    fun lockCurrentGivenDraft(): Boolean {
        val err = givenDraft.validationError(strings)
        if (err != null) {
            givQtyError = err
            return false
        }
        val item = givenDraft.toLineItemOrNull() ?: return false
        givenLockedItems = givenLockedItems + item
        givQtyError = null
        givenDraft = ItemDraftState(category = givenDraft.category, selectedPieces = 1)
        givenTouched = false
        return true
    }

    data class Payload(val type: TransactionType, val amount: Double, val note: String, val itemsJson: String?)

    fun validateAndBuildPayload(): Payload? {
        saleQtyError = null
        retQtyError = null
        givQtyError = null
        amountError = null

        if (mode == TransactionType.EXCHANGE) {
            val retFinal = if (returnedTouched) {
                val err = returnedDraft.validationError(strings)
                if (err != null) {
                    retQtyError = err
                    return null
                }
                val item = returnedDraft.toLineItemOrNull()
                if (item != null) returnedLockedItems + item else returnedLockedItems
            } else {
                returnedLockedItems
            }
            if (retFinal.isEmpty()) {
                retQtyError = strings.errorAddItemRequired
                return null
            }

            val givFinal = if (givenTouched) {
                val err = givenDraft.validationError(strings)
                if (err != null) {
                    givQtyError = err
                    return null
                }
                val item = givenDraft.toLineItemOrNull()
                if (item != null) givenLockedItems + item else givenLockedItems
            } else {
                givenLockedItems
            }
            if (givFinal.isEmpty()) {
                givQtyError = strings.errorAddItemRequired
                return null
            }

            val signedAmount = when (exchangeCashDirection) {
                ExchangeCashDirection.EVEN -> 0.0
                ExchangeCashDirection.CUSTOMER_PAID -> {
                    val v = FormatUtils.parseFlexibleDouble(amountText)
                    if (v == null || v <= 0.0) {
                        amountError = strings.errorInvalidAmount
                        return null
                    }
                    abs(v)
                }
                ExchangeCashDirection.REFUNDED -> {
                    val v = FormatUtils.parseFlexibleDouble(amountText)
                    if (v == null || v <= 0.0) {
                        amountError = strings.errorInvalidAmount
                        return null
                    }
                    -abs(v)
                }
            }

            val note = TransactionNoteHelper.buildExchangeDisplayNote(
                returnedItems = retFinal,
                givenItems = givFinal,
                extraNote = extraNote,
                strings = strings,
                isBengali = isBengali,
            )
            val json = TransactionNoteHelper.encodeExchangeJson(
                returnedItems = retFinal,
                givenItems = givFinal,
                cashDirection = exchangeCashDirection,
            )
            return Payload(TransactionType.EXCHANGE, signedAmount, note, json)
        } else {
            val finalItems = if (salePickerTouched || lockedItems.isEmpty()) {
                val err = saleDraft.validationError(strings)
                if (err != null) {
                    saleQtyError = err
                    return null
                }
                val item = saleDraft.toLineItemOrNull()
                if (item != null) lockedItems + item else lockedItems
            } else {
                lockedItems
            }
            if (finalItems.isEmpty()) {
                saleQtyError = strings.errorAddItemRequired
                return null
            }

            val amount = FormatUtils.parseFlexibleDouble(amountText)
            if (amount == null || amount <= 0.0) {
                amountError = strings.errorInvalidAmount
                return null
            }

            val note = TransactionNoteHelper.buildMultiItemDisplayNote(
                items = finalItems,
                extraNote = extraNote,
                strings = strings,
                isBengali = isBengali,
            )
            val json = TransactionNoteHelper.encodeItemsJson(finalItems)
            return Payload(mode, amount, note, json)
        }
    }

    fun saveAndClose() {
        val payload = validateAndBuildPayload() ?: return
        onSave(payload.type, payload.amount, payload.note, selectedDate, payload.itemsJson)
        onDismiss()
    }

    fun saveAndNext() {
        val payload = validateAndBuildPayload() ?: return
        // Keep selectedDate locked (NEVER reset back to today!)
        onSave(payload.type, payload.amount, payload.note, selectedDate, payload.itemsJson)
        amountText = ""
        extraNote = ""
        lockedItems = emptyList()
        saleDraft = ItemDraftState(category = saleDraft.category, selectedPieces = 1)
        salePickerTouched = true
        returnedLockedItems = emptyList()
        returnedDraft = ItemDraftState(category = SaleItemCategory.LUNGI, selectedPieces = 1)
        returnedTouched = true
        givenLockedItems = emptyList()
        givenDraft = ItemDraftState(category = SaleItemCategory.THREE_PIECE, selectedPieces = 1)
        givenTouched = true
        amountError = null
        saleQtyError = null
        retQtyError = null
        givQtyError = null
        savedBadgeNonce++
        if (!(mode == TransactionType.EXCHANGE && exchangeCashDirection == ExchangeCashDirection.EVEN)) {
            runCatching { amountFocusRequester.requestFocus() }
        }
    }

    val amountFieldLabel = when (mode) {
        TransactionType.RETURN -> strings.refundAmountLabel
        TransactionType.EXCHANGE -> when (exchangeCashDirection) {
            ExchangeCashDirection.CUSTOMER_PAID -> strings.diffCustomerPaid
            ExchangeCashDirection.REFUNDED -> strings.diffRefunded
            ExchangeCashDirection.EVEN -> strings.diffEven
        }
        else -> if (effectiveSalePreviewItems.size > 1) strings.totalAmountLabel else strings.amountLabel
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
                tonalElevation = 4.dp,
                shadowElevation = 0.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header with Close button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 6.dp, top = 12.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accentContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = headerIcon,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = headerTitle,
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

                    // 3-option Segmented Selector: Sale / Return / Exchange
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        val modes = listOf(
                            Triple(TransactionType.SALE, strings.filterSales, semantic.saleContainer to semantic.salePositive),
                            Triple(TransactionType.RETURN, strings.returnLabel, semantic.warningContainer to semantic.warning),
                            Triple(TransactionType.EXCHANGE, strings.exchangeLabel, semantic.exchangeContainer to semantic.exchange),
                        )
                        modes.forEachIndexed { idx, (type, label, colors) ->
                            val selected = mode == type
                            SegmentedButton(
                                selected = selected,
                                onClick = {
                                    if (mode != type) {
                                        mode = type
                                        amountError = null
                                        saleQtyError = null
                                        retQtyError = null
                                        givQtyError = null
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = colors.first,
                                    activeContentColor = colors.second,
                                    activeBorderColor = colors.second.copy(alpha = 0.45f),
                                ),
                                icon = {},
                                modifier = Modifier.testTag("sale_mode_${type.name.lowercase()}"),
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    // Compact Date Picker Chip + inline Saved pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 8.dp),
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
                                color = accentContainer,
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

                    // Scrollable Body
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (mode == TransactionType.EXCHANGE) {
                            // Exchange Section 1: Returned Item(s)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = semantic.warningContainer.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, semantic.warning.copy(alpha = 0.35f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    SectionHeaderWithAdd(
                                        title = strings.returnedItemSection,
                                        addLabel = strings.addAnotherItem,
                                        accent = semantic.warning,
                                        onAddClick = { lockCurrentReturnedDraft() },
                                        testTag = "exchange_add_returned_item",
                                    )
                                    LockedItemsChipRow(
                                        items = returnedLockedItems,
                                        strings = strings,
                                        isBengali = isBengali,
                                        bg = semantic.warningContainer,
                                        fg = semantic.warning,
                                        onRemove = { idx ->
                                            returnedLockedItems = returnedLockedItems.filterIndexed { i, _ -> i != idx }
                                        },
                                    )
                                    CompactItemQtyPicker(
                                        draft = returnedDraft,
                                        strings = strings,
                                        isBengali = isBengali,
                                        accent = semantic.warning,
                                        accentContainer = semantic.warningContainer,
                                        qtyError = retQtyError,
                                        tagPrefix = "exchange_ret",
                                        onDraftChange = {
                                            returnedDraft = it
                                            returnedTouched = true
                                            retQtyError = null
                                        },
                                    )
                                }
                            }

                            // Exchange Section 2: New Given Item(s)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = semantic.saleContainer.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, semantic.salePositive.copy(alpha = 0.35f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    SectionHeaderWithAdd(
                                        title = strings.newGivenItemSection,
                                        addLabel = strings.addAnotherItem,
                                        accent = semantic.salePositive,
                                        onAddClick = { lockCurrentGivenDraft() },
                                        testTag = "exchange_add_given_item",
                                    )
                                    LockedItemsChipRow(
                                        items = givenLockedItems,
                                        strings = strings,
                                        isBengali = isBengali,
                                        bg = semantic.saleContainer,
                                        fg = semantic.salePositive,
                                        onRemove = { idx ->
                                            givenLockedItems = givenLockedItems.filterIndexed { i, _ -> i != idx }
                                        },
                                    )
                                    CompactItemQtyPicker(
                                        draft = givenDraft,
                                        strings = strings,
                                        isBengali = isBengali,
                                        accent = semantic.salePositive,
                                        accentContainer = semantic.saleContainer,
                                        qtyError = givQtyError,
                                        tagPrefix = "exchange_giv",
                                        onDraftChange = {
                                            givenDraft = it
                                            givenTouched = true
                                            givQtyError = null
                                        },
                                    )
                                }
                            }

                            // Price Difference 3-chip selector
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = strings.priceDiffLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    val dirs = listOf(
                                        Triple(ExchangeCashDirection.CUSTOMER_PAID, strings.diffCustomerPaid, semantic.saleContainer to semantic.salePositive),
                                        Triple(ExchangeCashDirection.REFUNDED, strings.diffRefunded, semantic.expenseContainer to semantic.expenseNegative),
                                        Triple(ExchangeCashDirection.EVEN, strings.diffEven, semantic.exchangeContainer to semantic.exchange),
                                    )
                                    dirs.forEach { (dir, label, colors) ->
                                        FilterChip(
                                            selected = exchangeCashDirection == dir,
                                            onClick = {
                                                exchangeCashDirection = dir
                                                amountError = null
                                                if (dir == ExchangeCashDirection.EVEN) {
                                                    amountText = ""
                                                }
                                            },
                                            label = {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    maxLines = 1,
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = colors.first,
                                                selectedLabelColor = colors.second,
                                            ),
                                            modifier = Modifier.testTag("exchange_diff_${dir.name.lowercase()}"),
                                        )
                                    }
                                }
                            }
                        } else {
                            // SALE / RETURN mode: fast single-item + "+ আরেকটি আইটেম" multi-item chip list
                            SectionHeaderWithAdd(
                                title = strings.selectItemLabel,
                                addLabel = strings.addAnotherItem,
                                accent = accent,
                                onAddClick = { lockCurrentSaleDraft() },
                                testTag = "sale_add_another_item_button",
                            )

                            LockedItemsChipRow(
                                items = lockedItems,
                                strings = strings,
                                isBengali = isBengali,
                                bg = accentContainer,
                                fg = accent,
                                onRemove = { idx ->
                                    lockedItems = lockedItems.filterIndexed { i, _ -> i != idx }
                                    if (lockedItems.isEmpty()) {
                                        salePickerTouched = true
                                    }
                                },
                            )

                            CompactItemQtyPicker(
                                draft = saleDraft,
                                strings = strings,
                                isBengali = isBengali,
                                accent = accent,
                                accentContainer = accentContainer,
                                qtyError = saleQtyError,
                                tagPrefix = "sale",
                                onDraftChange = {
                                    saleDraft = it
                                    salePickerTouched = true
                                    saleQtyError = null
                                },
                            )
                        }

                        // Amount Field (hidden for Exchange EVEN mode)
                        AnimatedVisibility(
                            visible = !(mode == TransactionType.EXCHANGE && exchangeCashDirection == ExchangeCashDirection.EVEN),
                        ) {
                            val amtAccent = when {
                                mode == TransactionType.EXCHANGE && exchangeCashDirection == ExchangeCashDirection.CUSTOMER_PAID -> semantic.salePositive
                                mode == TransactionType.EXCHANGE && exchangeCashDirection == ExchangeCashDirection.REFUNDED -> semantic.expenseNegative
                                else -> accent
                            }
                            OutlinedTextField(
                                value = amountText,
                                onValueChange = {
                                    amountText = it
                                    amountError = null
                                },
                                label = { Text(amountFieldLabel) },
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
                                        color = amtAccent,
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(amountFocusRequester)
                                    .testTag("quick_entry_amount_input"),
                            )
                        }

                        // Optional Extra Note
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

                    // Fixed Sticky Footer Bar (pinned above soft keyboard)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isEditMode) {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Text(
                                    text = strings.cancelButton,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        } else {
                            val saveNextText = when (mode) {
                                TransactionType.RETURN -> strings.saveAndNextReturnButton
                                TransactionType.EXCHANGE -> strings.saveAndNextExchangeButton
                                else -> strings.saveAndNextButton
                            }
                            OutlinedButton(
                                onClick = { saveAndNext() },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.2.dp, accent),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = accent,
                                    containerColor = accentContainer.copy(alpha = 0.45f),
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1.08f)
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
                                    text = saveNextText,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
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
                                text = if (isEditMode) strings.updateButton else strings.saveButton,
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

@Composable
private fun SectionHeaderWithAdd(
    title: String,
    addLabel: String,
    accent: Color,
    onAddClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onAddClick)
                .testTag(testTag),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.2.dp, accent),
            ) {
                Text(
                    text = addLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LockedItemsChipRow(
    items: List<SaleLineItem>,
    strings: AppStrings,
    isBengali: Boolean,
    bg: Color,
    fg: Color,
    onRemove: (Int) -> Unit,
) {
    if (items.isEmpty()) return
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        items.forEachIndexed { idx, line ->
            val label = TransactionNoteHelper.formatLineItem(line, strings, isBengali)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = bg,
                border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = fg,
                        maxLines = 1,
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable { onRemove(idx) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.deleteButton,
                            tint = fg,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactItemQtyPicker(
    draft: ItemDraftState,
    strings: AppStrings,
    isBengali: Boolean,
    accent: Color,
    accentContainer: Color,
    qtyError: String?,
    tagPrefix: String,
    onDraftChange: (ItemDraftState) -> Unit,
) {
    val semantic = LocalSemanticColors.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Item Category Chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            SaleItemCategory.entries.forEach { cat ->
                val isSelected = draft.category == cat
                val icon = when (cat) {
                    SaleItemCategory.THREE_PIECE -> Icons.Rounded.Checkroom
                    SaleItemCategory.LUNGI -> Icons.Rounded.Checkroom
                    SaleItemCategory.CHADOR -> Icons.Rounded.Layers
                    SaleItemCategory.GOJ_KAPOR -> Icons.Rounded.Straighten
                    SaleItemCategory.OTHER -> Icons.Rounded.MoreHoriz
                }
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        onDraftChange(
                            if (cat == SaleItemCategory.THREE_PIECE || cat == SaleItemCategory.LUNGI || cat == SaleItemCategory.CHADOR) {
                                ItemDraftState(category = cat, selectedPieces = 1)
                            } else {
                                draft.copy(category = cat, isCustomPieces = false, customPiecesText = "")
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(15.dp))
                    },
                    label = {
                        Text(
                            text = TransactionNoteHelper.categoryLabel(cat, strings),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accentContainer,
                        selectedLabelColor = accent,
                        selectedLeadingIconColor = accent,
                    ),
                    modifier = Modifier.testTag("${tagPrefix}_category_${cat.name.lowercase()}"),
                )
            }
        }

        // Dynamic Quantity Selector
        AnimatedVisibility(
            visible = draft.category == SaleItemCategory.THREE_PIECE ||
                draft.category == SaleItemCategory.LUNGI ||
                draft.category == SaleItemCategory.CHADOR,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    (1..10).forEach { count ->
                        val selected = !draft.isCustomPieces && draft.selectedPieces == count
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onDraftChange(draft.copy(selectedPieces = count, isCustomPieces = false))
                            },
                            label = {
                                Text(
                                    text = "${FormatUtils.formatNumber(count, isBengali)} ${strings.pcsUnit}",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.testTag("${tagPrefix}_qty_$count"),
                        )
                    }
                    FilterChip(
                        selected = draft.isCustomPieces,
                        onClick = {
                            onDraftChange(draft.copy(isCustomPieces = true))
                        },
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        label = {
                            Text(strings.customChipLabel, style = MaterialTheme.typography.labelMedium)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = semantic.goldContainer,
                            selectedLabelColor = semantic.onGoldContainer,
                            selectedLeadingIconColor = semantic.onGoldContainer,
                        ),
                        modifier = Modifier.testTag("${tagPrefix}_qty_custom"),
                    )
                }

                AnimatedVisibility(visible = draft.isCustomPieces) {
                    OutlinedTextField(
                        value = draft.customPiecesText,
                        onValueChange = { onDraftChange(draft.copy(customPiecesText = it)) },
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
                            .padding(top = 4.dp)
                            .testTag("${tagPrefix}_custom_pieces_input"),
                    )
                }
            }
        }

        AnimatedVisibility(visible = draft.category == SaleItemCategory.GOJ_KAPOR) {
            OutlinedTextField(
                value = draft.gojText,
                onValueChange = { onDraftChange(draft.copy(gojText = it)) },
                label = { Text(strings.gojInputLabel) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                ),
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Straighten, contentDescription = null, tint = accent)
                },
                suffix = { Text(strings.gojUnit) },
                singleLine = true,
                isError = qtyError != null,
                supportingText = qtyError?.let { m -> { Text(m) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${tagPrefix}_goj_input"),
            )
        }

        if (qtyError != null && draft.category != SaleItemCategory.GOJ_KAPOR && !draft.isCustomPieces) {
            Text(
                text = qtyError,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
