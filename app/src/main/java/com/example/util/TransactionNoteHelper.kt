package com.example.util

import com.example.data.DailyItemSummary
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.i18n.AppStrings
import org.json.JSONArray
import org.json.JSONObject

enum class SaleItemCategory {
    THREE_PIECE, LUNGI, CHADOR, GOJ_KAPOR, OTHER;

    companion object {
        fun fromCode(code: String?): SaleItemCategory =
            entries.firstOrNull { it.name.equals(code, ignoreCase = true) } ?: OTHER
    }
}

enum class ExpenseCategory {
    PARTY, SOMITI, ELECTRICITY, TEA_SNACKS, TRANSPORT, CARRY_BAGS, OTHER
}

enum class ExchangeCashDirection {
    CUSTOMER_PAID, REFUNDED, EVEN;

    companion object {
        fun fromCode(code: String?): ExchangeCashDirection =
            entries.firstOrNull { it.name.equals(code, ignoreCase = true) } ?: EVEN
    }
}

data class SaleLineItem(
    val category: SaleItemCategory,
    val quantity: Double = 1.0,
    val unit: String = defaultUnitFor(category),
) {
    val isGoj: Boolean get() = category == SaleItemCategory.GOJ_KAPOR
    val pieces: Int get() = quantity.toInt().coerceAtLeast(1)

    companion object {
        fun defaultUnitFor(category: SaleItemCategory): String = when (category) {
            SaleItemCategory.GOJ_KAPOR -> "goj"
            SaleItemCategory.OTHER -> ""
            else -> "pcs"
        }
    }
}

data class ParsedSaleNote(
    val category: SaleItemCategory,
    val pieces: Int = 1,
    val goj: Double = 0.0,
    val extraNote: String = "",
)

data class ParsedExchangeData(
    val returnedItems: List<SaleLineItem> = emptyList(),
    val givenItems: List<SaleLineItem> = emptyList(),
    val cashDirection: ExchangeCashDirection = ExchangeCashDirection.EVEN,
    val extraNote: String = "",
)

data class ParsedExpenseNote(
    val category: ExpenseCategory,
    val partyName: String = "",
    val extraNote: String = "",
)

object TransactionNoteHelper {

    private val numberRegex = Regex("""[0-9০-৯]+(?:[.,][0-9০-৯]+)?""")

    fun categoryLabel(category: SaleItemCategory, strings: AppStrings): String = when (category) {
        SaleItemCategory.THREE_PIECE -> strings.itemThreePiece
        SaleItemCategory.LUNGI -> strings.itemLungi
        SaleItemCategory.CHADOR -> strings.itemChador
        SaleItemCategory.GOJ_KAPOR -> strings.itemGojKapor
        SaleItemCategory.OTHER -> strings.itemOther
    }

    fun shortCategoryLabel(category: SaleItemCategory, strings: AppStrings): String = when (category) {
        SaleItemCategory.THREE_PIECE -> strings.shortThreePiece
        SaleItemCategory.LUNGI -> strings.shortLungi
        SaleItemCategory.CHADOR -> strings.shortChador
        SaleItemCategory.GOJ_KAPOR -> strings.shortGoj
        SaleItemCategory.OTHER -> strings.itemOther
    }

    fun expenseCategoryLabel(category: ExpenseCategory, strings: AppStrings): String = when (category) {
        ExpenseCategory.PARTY -> strings.partyCategoryLabel
        ExpenseCategory.SOMITI -> strings.somitiCategoryLabel
        ExpenseCategory.ELECTRICITY -> strings.catElectricity
        ExpenseCategory.TEA_SNACKS -> strings.catTeaSnacks
        ExpenseCategory.TRANSPORT -> strings.catTransport
        ExpenseCategory.CARRY_BAGS -> strings.catCarryBags
        ExpenseCategory.OTHER -> strings.itemOther
    }

    fun formatLineItem(
        item: SaleLineItem,
        strings: AppStrings,
        isBengali: Boolean,
        parenthesized: Boolean = false,
        useShortLabel: Boolean = false,
    ): String {
        val catName = if (useShortLabel) shortCategoryLabel(item.category, strings) else categoryLabel(item.category, strings)
        val qtyStr = when (item.category) {
            SaleItemCategory.THREE_PIECE, SaleItemCategory.LUNGI, SaleItemCategory.CHADOR ->
                "${FormatUtils.formatNumber(item.pieces, isBengali)} ${strings.pcsUnit}"
            SaleItemCategory.GOJ_KAPOR ->
                "${FormatUtils.formatDecimal(item.quantity, isBengali)} ${strings.gojUnit}"
            SaleItemCategory.OTHER -> ""
        }
        return when {
            qtyStr.isEmpty() -> catName
            parenthesized -> "$catName ($qtyStr)"
            else -> "$catName • $qtyStr"
        }
    }

    fun buildMultiItemDisplayNote(
        items: List<SaleLineItem>,
        extraNote: String,
        strings: AppStrings,
        isBengali: Boolean,
    ): String {
        val base = when {
            items.isEmpty() -> strings.saleLabel
            items.size == 1 -> formatLineItem(items[0], strings, isBengali, parenthesized = false)
            else -> items.joinToString(" + ") {
                formatLineItem(it, strings, isBengali, parenthesized = true)
            }
        }
        val trimmed = extraNote.trim()
        return if (trimmed.isNotEmpty()) "$base — $trimmed" else base
    }

    fun buildExchangeDisplayNote(
        returnedItems: List<SaleLineItem>,
        givenItems: List<SaleLineItem>,
        extraNote: String,
        strings: AppStrings,
        isBengali: Boolean,
    ): String {
        val retStr = if (returnedItems.isEmpty()) strings.returnLabel
        else returnedItems.joinToString(" + ") {
            formatLineItem(it, strings, isBengali, parenthesized = true, useShortLabel = true)
        }
        val givStr = if (givenItems.isEmpty()) strings.saleLabel
        else givenItems.joinToString(" + ") {
            formatLineItem(it, strings, isBengali, parenthesized = true, useShortLabel = true)
        }
        val base = "$retStr ⇄ $givStr"
        val trimmed = extraNote.trim()
        return if (trimmed.isNotEmpty()) "$base — $trimmed" else base
    }

    fun encodeItemsJson(items: List<SaleLineItem>): String {
        val arr = JSONArray()
        for (item in items) {
            arr.put(
                JSONObject()
                    .put("category", item.category.name)
                    .put("quantity", item.quantity)
                    .put("unit", item.unit.ifBlank { SaleLineItem.defaultUnitFor(item.category) })
            )
        }
        return arr.toString()
    }

    fun decodeItemsJson(json: String?): List<SaleLineItem> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val trimmed = json.trim()
            if (!trimmed.startsWith("[")) return emptyList()
            val arr = JSONArray(trimmed)
            parseItemsArray(arr)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun encodeExchangeJson(
        returnedItems: List<SaleLineItem>,
        givenItems: List<SaleLineItem>,
        cashDirection: ExchangeCashDirection,
    ): String {
        val obj = JSONObject()
        val retArr = JSONArray()
        returnedItems.forEach { item ->
            retArr.put(
                JSONObject()
                    .put("category", item.category.name)
                    .put("quantity", item.quantity)
                    .put("unit", item.unit.ifBlank { SaleLineItem.defaultUnitFor(item.category) })
            )
        }
        val givArr = JSONArray()
        givenItems.forEach { item ->
            givArr.put(
                JSONObject()
                    .put("category", item.category.name)
                    .put("quantity", item.quantity)
                    .put("unit", item.unit.ifBlank { SaleLineItem.defaultUnitFor(item.category) })
            )
        }
        obj.put("returned", retArr)
        obj.put("given", givArr)
        obj.put("cashDirection", cashDirection.name)
        return obj.toString()
    }

    fun decodeExchangeJson(tx: TransactionEntity): ParsedExchangeData {
        val extraNote = tx.note.split(" — ", limit = 2).getOrNull(1)?.trim().orEmpty()
        val inferredDirection = when {
            tx.amount > 0.0 -> ExchangeCashDirection.CUSTOMER_PAID
            tx.amount < 0.0 -> ExchangeCashDirection.REFUNDED
            else -> ExchangeCashDirection.EVEN
        }
        val raw = tx.itemsJson?.trim().orEmpty()
        if (raw.startsWith("{")) {
            return try {
                val obj = JSONObject(raw)
                val returned = obj.optJSONArray("returned")?.let { parseItemsArray(it) }.orEmpty()
                val given = obj.optJSONArray("given")?.let { parseItemsArray(it) }.orEmpty()
                val dir = ExchangeCashDirection.fromCode(obj.optString("cashDirection"))
                ParsedExchangeData(
                    returnedItems = returned,
                    givenItems = given,
                    cashDirection = if (obj.has("cashDirection")) dir else inferredDirection,
                    extraNote = extraNote,
                )
            } catch (_: Exception) {
                fallbackParseExchangeNote(tx.note, inferredDirection, extraNote)
            }
        }
        return fallbackParseExchangeNote(tx.note, inferredDirection, extraNote)
    }

    private fun fallbackParseExchangeNote(
        rawNote: String,
        direction: ExchangeCashDirection,
        extraNote: String,
    ): ParsedExchangeData {
        val head = rawNote.split(" — ", limit = 2)[0]
        if (!head.contains("⇄")) {
            return ParsedExchangeData(cashDirection = direction, extraNote = extraNote)
        }
        val left = head.substringBefore("⇄").trim()
        val right = head.substringAfter("⇄").trim()
        return ParsedExchangeData(
            returnedItems = parsePlusSeparatedItems(left),
            givenItems = parsePlusSeparatedItems(right),
            cashDirection = direction,
            extraNote = extraNote,
        )
    }

    private fun parseItemsArray(arr: JSONArray): List<SaleLineItem> {
        val out = mutableListOf<SaleLineItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val cat = SaleItemCategory.fromCode(o.optString("category"))
            val qty = o.optDouble("quantity", 1.0).let { if (it.isNaN() || it <= 0.0) 1.0 else it }
            val unit = o.optString("unit").ifBlank { SaleLineItem.defaultUnitFor(cat) }
            out.add(SaleLineItem(category = cat, quantity = qty, unit = unit))
        }
        return out
    }

    fun extractSaleOrReturnItems(tx: TransactionEntity): Pair<List<SaleLineItem>, String> {
        val extraNote = tx.note.split(" — ", limit = 2).getOrNull(1)?.trim().orEmpty()
        val decoded = decodeItemsJson(tx.itemsJson)
        if (decoded.isNotEmpty()) {
            return decoded to extraNote
        }
        // Backward compatibility: parse multi-item "A + B" or legacy single-item notes
        val head = tx.note.split(" — ", limit = 2)[0].trim()
        if (head.contains(" + ")) {
            val multi = parsePlusSeparatedItems(head)
            if (multi.isNotEmpty()) return multi to extraNote
        }
        val single = parseSaleNote(tx.note)
        val qty = if (single.category == SaleItemCategory.GOJ_KAPOR) single.goj else single.pieces.toDouble()
        val fallbackItem = SaleLineItem(
            category = single.category,
            quantity = if (single.category == SaleItemCategory.OTHER) 1.0 else qty,
            unit = SaleLineItem.defaultUnitFor(single.category),
        )
        return listOf(fallbackItem) to single.extraNote
    }

    private fun parsePlusSeparatedItems(segment: String): List<SaleLineItem> {
        return segment.split("+")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { part ->
                val normalized = part.replace("(", "• ").replace(")", "")
                val p = parseSaleNote(normalized)
                SaleLineItem(
                    category = p.category,
                    quantity = if (p.category == SaleItemCategory.GOJ_KAPOR) p.goj else p.pieces.toDouble(),
                    unit = SaleLineItem.defaultUnitFor(p.category),
                )
            }
    }

    fun buildSaleNote(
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
            SaleItemCategory.THREE_PIECE, SaleItemCategory.LUNGI, SaleItemCategory.CHADOR -> {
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

    fun parseSaleNote(rawNote: String): ParsedSaleNote {
        val parts = rawNote.split(" — ", limit = 2)
        val head = parts[0].trim()
        val extra = if (parts.size > 1) parts[1].trim() else ""
        val lower = head.lowercase()

        val category = when {
            lower.contains("থ্রি-পিস") || lower.contains("থ্রি পিস") ||
                lower.contains("3 piece") || lower.contains("three piece") ||
                lower.contains("three-piece") || lower.contains("3-piece") -> SaleItemCategory.THREE_PIECE
            lower.contains("লুঙ্গি") || lower.contains("lungi") -> SaleItemCategory.LUNGI
            lower.contains("চাদর") || lower.contains("chador") || lower.contains("chadar") -> SaleItemCategory.CHADOR
            lower.contains("গজ কাপড়") || lower.contains("গজ কাপড়") ||
                lower.contains("goj kapor") || lower.contains("goj") || lower.contains("গজ") -> SaleItemCategory.GOJ_KAPOR
            else -> SaleItemCategory.OTHER
        }

        val qtySegment = if (head.contains("•")) head.substringAfter("•").trim() else head
        when (category) {
            SaleItemCategory.THREE_PIECE, SaleItemCategory.LUNGI, SaleItemCategory.CHADOR -> {
                val parsed = extractNumber(qtySegment)?.toInt()?.takeIf { it > 0 } ?: 1
                val pieces = if (head.contains("•")) parsed else (extractNumberAfterKeyword(head)?.toInt()?.takeIf { it > 0 } ?: 1)
                return ParsedSaleNote(
                    category = category,
                    pieces = pieces,
                    extraNote = extra,
                )
            }
            SaleItemCategory.GOJ_KAPOR -> {
                val goj = if (head.contains("•")) {
                    extractNumber(qtySegment) ?: 0.0
                } else {
                    extractNumber(head) ?: 0.0
                }
                return ParsedSaleNote(
                    category = category,
                    goj = goj,
                    extraNote = extra,
                )
            }
            SaleItemCategory.OTHER -> {
                val fallbackExtra = when {
                    extra.isNotBlank() -> extra
                    head.equals("অন্যান্য", ignoreCase = true) ||
                        head.equals("Other", ignoreCase = true) ||
                        head.equals("বিক্রি", ignoreCase = true) ||
                        head.equals("Sale", ignoreCase = true) -> ""
                    else -> head
                }
                return ParsedSaleNote(
                    category = SaleItemCategory.OTHER,
                    extraNote = fallbackExtra,
                )
            }
        }
    }

    private fun extractNumber(text: String): Double? {
        val m = numberRegex.find(text) ?: return null
        return FormatUtils.parseFlexibleDouble(m.value)
    }

    private fun extractNumberAfterKeyword(head: String): Double? {
        val stripped = head
            .replace(Regex("""3\s*-?\s*piece(\s+dress)?""", RegexOption.IGNORE_CASE), "")
            .replace("থ্রি-পিস ড্রেস", "")
            .replace("থ্রি-পিস", "")
        return extractNumber(stripped)
    }

    fun buildExpenseNote(
        category: ExpenseCategory,
        categoryName: String,
        partyName: String,
        extraNote: String,
    ): String {
        val cleanParty = partyName.trim()
        val base = if (category == ExpenseCategory.PARTY && cleanParty.isNotEmpty()) {
            "$categoryName • $cleanParty"
        } else {
            categoryName
        }
        val cleanExtra = extraNote.trim()
        return if (cleanExtra.isNotEmpty()) "$base — $cleanExtra" else base
    }

    fun parseExpenseNote(rawNote: String): ParsedExpenseNote {
        val parts = rawNote.split(" — ", limit = 2)
        val head = parts[0].trim()
        val extra = if (parts.size > 1) parts[1].trim() else ""
        val lower = head.lowercase()

        if (lower.startsWith("পার্টি") || lower.startsWith("party") ||
            lower.startsWith("মহাজন") || lower.startsWith("supplier")
        ) {
            val partyName = when {
                head.contains("•") -> head.substringAfter("•").trim()
                head.contains(":") -> head.substringAfter(":").trim()
                head.contains("-") && !head.equals("পার্টি", ignoreCase = true) -> {
                    val afterDash = head.substringAfter("-").trim()
                    if (afterDash.equals("সাপ্লায়ার", ignoreCase = true)) "" else afterDash
                }
                else -> ""
            }
            return ParsedExpenseNote(
                category = ExpenseCategory.PARTY,
                partyName = partyName,
                extraNote = extra,
            )
        }

        val category = when {
            lower.startsWith("সমিতি") || lower.startsWith("somiti") -> ExpenseCategory.SOMITI
            lower.contains("বিদ্যুৎ") || lower.contains("electricity") -> ExpenseCategory.ELECTRICITY
            lower.contains("চা-নাস্তা") || lower.contains("চা নাস্তা") || lower.contains("tea") || lower.contains("snack") -> ExpenseCategory.TEA_SNACKS
            lower.contains("যাতায়াত") || lower.contains("যাতায়াত") || lower.contains("ভাড়া") || lower.contains("transport") -> ExpenseCategory.TRANSPORT
            lower.contains("পলিথিন") || lower.contains("ব্যাগ") || lower.contains("bag") -> ExpenseCategory.CARRY_BAGS
            else -> ExpenseCategory.OTHER
        }

        val parsedExtra = when {
            extra.isNotBlank() -> extra
            category == ExpenseCategory.OTHER &&
                !head.equals("অন্যান্য", ignoreCase = true) &&
                !head.equals("Other", ignoreCase = true) &&
                !head.equals("সাধারণ খরচ", ignoreCase = true) &&
                !head.equals("General Expense", ignoreCase = true) -> head
            else -> ""
        }
        return ParsedExpenseNote(category = category, extraNote = parsedExtra)
    }

    /**
     * Net Daily/Monthly Sales contribution for a transaction list:
     * - SALE adds +amount
     * - RETURN subtracts -amount (refund returned to customer)
     * - EXCHANGE adds signed amount (+extra paid, -refunded difference, 0 even swap)
     */
    fun computeNetSales(transactions: List<TransactionEntity>): Double {
        var total = 0.0
        for (tx in transactions) {
            when (TransactionType.fromCode(tx.type)) {
                TransactionType.SALE -> total += tx.amount
                TransactionType.RETURN -> total -= tx.amount
                TransactionType.EXCHANGE -> total += tx.amount
                else -> Unit
            }
        }
        return total
    }

    fun matchesSaleCategoryFilter(tx: TransactionEntity, category: SaleItemCategory): Boolean {
        return when (TransactionType.fromCode(tx.type)) {
            TransactionType.SALE, TransactionType.RETURN -> {
                extractSaleOrReturnItems(tx).first.any { it.category == category }
            }
            TransactionType.EXCHANGE -> {
                val ex = decodeExchangeJson(tx)
                ex.returnedItems.any { it.category == category } ||
                    ex.givenItems.any { it.category == category }
            }
            else -> false
        }
    }

    /**
     * Accurately sums every individual item across single-item sales, multi-item sales,
     * returns (subtracted), and exchanges (-returned items, +new given items).
     */
    fun computeDailyItemSummary(transactions: List<TransactionEntity>): DailyItemSummary {
        var threePiece = 0
        var lungi = 0
        var chador = 0
        var goj = 0.0

        fun applyItem(item: SaleLineItem, sign: Int) {
            when (item.category) {
                SaleItemCategory.THREE_PIECE -> threePiece += sign * item.pieces
                SaleItemCategory.LUNGI -> lungi += sign * item.pieces
                SaleItemCategory.CHADOR -> chador += sign * item.pieces
                SaleItemCategory.GOJ_KAPOR -> goj += sign * item.quantity
                SaleItemCategory.OTHER -> Unit
            }
        }

        for (tx in transactions) {
            when (TransactionType.fromCode(tx.type)) {
                TransactionType.SALE -> {
                    extractSaleOrReturnItems(tx).first.forEach { applyItem(it, +1) }
                }
                TransactionType.RETURN -> {
                    extractSaleOrReturnItems(tx).first.forEach { applyItem(it, -1) }
                }
                TransactionType.EXCHANGE -> {
                    val ex = decodeExchangeJson(tx)
                    ex.returnedItems.forEach { applyItem(it, -1) }
                    ex.givenItems.forEach { applyItem(it, +1) }
                }
                else -> Unit
            }
        }

        return DailyItemSummary(
            threePiecePcs = threePiece,
            lungiPcs = lungi,
            chadorPcs = chador,
            gojKaporTotal = goj,
        )
    }
}
