package com.example.util

import com.example.data.DailyItemSummary
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.i18n.AppStrings

enum class SaleItemCategory {
    THREE_PIECE, LUNGI, CHADOR, GOJ_KAPOR, OTHER
}

enum class ExpenseCategory {
    PARTY, SOMITI, ELECTRICITY, TEA_SNACKS, TRANSPORT, CARRY_BAGS, OTHER
}

data class ParsedSaleNote(
    val category: SaleItemCategory,
    val pieces: Int = 1,
    val goj: Double = 0.0,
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

    fun expenseCategoryLabel(category: ExpenseCategory, strings: AppStrings): String = when (category) {
        ExpenseCategory.PARTY -> strings.partyCategoryLabel
        ExpenseCategory.SOMITI -> strings.somitiCategoryLabel
        ExpenseCategory.ELECTRICITY -> strings.catElectricity
        ExpenseCategory.TEA_SNACKS -> strings.catTeaSnacks
        ExpenseCategory.TRANSPORT -> strings.catTransport
        ExpenseCategory.CARRY_BAGS -> strings.catCarryBags
        ExpenseCategory.OTHER -> strings.itemOther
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

        // Extract quantity after bullet '•' if present, else from whole head
        val qtySegment = if (head.contains("•")) head.substringAfter("•").trim() else head
        when (category) {
            SaleItemCategory.THREE_PIECE, SaleItemCategory.LUNGI, SaleItemCategory.CHADOR -> {
                val parsed = extractNumber(qtySegment)?.toInt()?.takeIf { it > 0 } ?: 1
                // If no bullet and no recognized number, default to 1 piece when matched by category name
                val pieces = if (head.contains("•")) parsed else (extractNumberAfterKeyword(head, category)?.toInt()?.takeIf { it > 0 } ?: 1)
                return ParsedSaleNote(
                    category = category,
                    pieces = pieces,
                    extraNote = if (extra.isNotBlank()) extra else if (category == SaleItemCategory.OTHER) rawNote else "",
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

    private fun extractNumberAfterKeyword(head: String, category: SaleItemCategory): Double? {
        // Avoid treating "3" in "3 Piece Dress" as the sold quantity!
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

        // Match Party (including legacy Mahajan / Supplier)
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

    fun computeDailyItemSummary(transactions: List<TransactionEntity>): DailyItemSummary {
        var threePiece = 0
        var lungi = 0
        var chador = 0
        var goj = 0.0

        for (tx in transactions) {
            if (TransactionType.fromCode(tx.type) != TransactionType.SALE) continue
            val parsed = parseSaleNote(tx.note)
            when (parsed.category) {
                SaleItemCategory.THREE_PIECE -> threePiece += parsed.pieces
                SaleItemCategory.LUNGI -> lungi += parsed.pieces
                SaleItemCategory.CHADOR -> chador += parsed.pieces
                SaleItemCategory.GOJ_KAPOR -> goj += parsed.goj
                SaleItemCategory.OTHER -> Unit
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
