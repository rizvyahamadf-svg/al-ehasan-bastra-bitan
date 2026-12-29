package com.example.util

import java.security.MessageDigest
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FormatUtils {
    private val currencyFormat = DecimalFormat("#,##,##0.##", DecimalFormatSymbols(Locale.ENGLISH))
    private val isoDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    private val isoMonthFormat = SimpleDateFormat("yyyy-MM", Locale.ENGLISH)
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
    private val displayDateFormatEn = SimpleDateFormat("EEE, dd MMM yyyy", Locale.ENGLISH)
    private val displayMonthFormatEn = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)

    private val bengaliMonths = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )
    private val bengaliWeekdays = listOf(
        "রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার"
    )
    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(bnDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toAsciiDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val idx = bnDigits.indexOf(ch)
            if (idx >= 0) {
                sb.append(('0' + idx))
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun parseFlexibleDouble(input: String): Double? {
        return toAsciiDigits(input).trim().replace(",", "").toDoubleOrNull()
    }

    fun parseFlexibleInt(input: String): Int? {
        return toAsciiDigits(input).trim().replace(",", "").toIntOrNull()
    }

    fun formatDecimal(value: Double, isBengali: Boolean): String {
        val raw = if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            DecimalFormat("0.##", DecimalFormatSymbols(Locale.ENGLISH)).format(value)
        }
        return if (isBengali) toBengaliDigits(raw) else raw
    }

    fun formatTaka(amount: Double, isBengali: Boolean, showSign: Boolean = false): String {
        val absVal = kotlin.math.abs(amount)
        val formatted = currencyFormat.format(absVal)
        val numberStr = if (isBengali) toBengaliDigits(formatted) else formatted
        val prefix = when {
            amount < 0 -> "-৳"
            showSign && amount > 0 -> "+৳"
            else -> "৳"
        }
        return "$prefix$numberStr"
    }

    fun formatNumber(value: Int, isBengali: Boolean): String {
        val s = value.toString()
        return if (isBengali) toBengaliDigits(s) else s
    }

    fun todayIso(): String = isoDateFormat.format(Date())

    fun currentMonthIso(): String = isoMonthFormat.format(Date())

    fun monthFromDate(dateIso: String): String =
        if (dateIso.length >= 7) dateIso.substring(0, 7) else currentMonthIso()

    fun formatTime(timestampMillis: Long, isBengali: Boolean): String {
        val raw = timeFormat.format(Date(timestampMillis))
        return if (isBengali) {
            toBengaliDigits(raw.replace("AM", "সকাল").replace("PM", "বিকাল"))
        } else {
            raw
        }
    }

    fun formatRelativeTime(timestampMillis: Long, isBengali: Boolean): String {
        if (timestampMillis <= 0L) return if (isBengali) "অজানা" else "Unknown"
        val diffMs = (System.currentTimeMillis() - timestampMillis).coerceAtLeast(0L)
        val mins = diffMs / 60_000L
        val hours = diffMs / 3_600_000L
        val days = diffMs / 86_400_000L
        return when {
            mins < 2 -> if (isBengali) "অনলাইন" else "Online"
            mins < 60 -> if (isBengali) "${toBengaliDigits(mins.toString())} মিনিট আগে" else "$mins min ago"
            hours < 24 -> if (isBengali) "${toBengaliDigits(hours.toString())} ঘণ্টা আগে" else "${hours}h ago"
            days < 7 -> if (isBengali) "${toBengaliDigits(days.toString())} দিন আগে" else "${days}d ago"
            else -> formatShortDisplayDate(dateIsoFromMillis(timestampMillis), isBengali)
        }
    }

    fun formatDisplayDate(dateIso: String, isBengali: Boolean): String {
        return try {
            val date = isoDateFormat.parse(dateIso) ?: return dateIso
            if (!isBengali) {
                displayDateFormatEn.format(date)
            } else {
                val cal = Calendar.getInstance().apply { time = date }
                val weekday = bengaliWeekdays[cal.get(Calendar.DAY_OF_WEEK) - 1]
                val day = toBengaliDigits(cal.get(Calendar.DAY_OF_MONTH).toString())
                val month = bengaliMonths[cal.get(Calendar.MONTH)]
                val year = toBengaliDigits(cal.get(Calendar.YEAR).toString())
                "$weekday, $day $month $year"
            }
        } catch (_: Exception) {
            dateIso
        }
    }

    fun formatDisplayMonth(monthIso: String, isBengali: Boolean): String {
        return try {
            val date = isoMonthFormat.parse(monthIso) ?: return monthIso
            if (!isBengali) {
                displayMonthFormatEn.format(date)
            } else {
                val cal = Calendar.getInstance().apply { time = date }
                val month = bengaliMonths[cal.get(Calendar.MONTH)]
                val year = toBengaliDigits(cal.get(Calendar.YEAR).toString())
                "$month $year"
            }
        } catch (_: Exception) {
            monthIso
        }
    }

    fun shiftMonth(monthIso: String, deltaMonths: Int): String {
        return try {
            val date = isoMonthFormat.parse(monthIso) ?: Date()
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.MONTH, deltaMonths)
            }
            isoMonthFormat.format(cal.time)
        } catch (_: Exception) {
            currentMonthIso()
        }
    }

    fun formatShortDisplayDate(dateIso: String, isBengali: Boolean): String {
        return try {
            val date = isoDateFormat.parse(dateIso) ?: return dateIso
            if (!isBengali) {
                SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(date)
            } else {
                val cal = Calendar.getInstance().apply { time = date }
                val day = toBengaliDigits(cal.get(Calendar.DAY_OF_MONTH).toString())
                val month = bengaliMonths[cal.get(Calendar.MONTH)]
                val year = toBengaliDigits(cal.get(Calendar.YEAR).toString())
                "$day $month $year"
            }
        } catch (_: Exception) {
            dateIso
        }
    }

    fun shiftDate(dateIso: String, deltaDays: Int): String {
        return try {
            val date = isoDateFormat.parse(dateIso) ?: Date()
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.DAY_OF_MONTH, deltaDays)
            }
            isoDateFormat.format(cal.time)
        } catch (_: Exception) {
            todayIso()
        }
    }

    fun normalizeExpenseNote(note: String, isBengali: Boolean): String {
        val party = if (isBengali) "পার্টি" else "Party"
        val trimmed = note.trim()
        return when {
            trimmed.equals("মহাজন / সাপ্লায়ার", ignoreCase = true) -> party
            trimmed.equals("মহাজন/সাপ্লায়ার", ignoreCase = true) -> party
            trimmed.equals("মহাজন", ignoreCase = true) -> party
            trimmed.equals("Supplier", ignoreCase = true) -> party
            trimmed.startsWith("মহাজন / সাপ্লায়ার") -> trimmed.replaceFirst("মহাজন / সাপ্লায়ার", party)
            trimmed.startsWith("মহাজন/সাপ্লায়ার") -> trimmed.replaceFirst("মহাজন/সাপ্লায়ার", party)
            trimmed.startsWith("Supplier", ignoreCase = true) && (trimmed.length == 8 || trimmed[8] in charArrayOf(' ', '-', '—', '•', ':')) ->
                party + trimmed.substring(8)
            else -> note
        }
    }

    fun dateIsoFromMillis(millis: Long): String {
        return isoDateFormat.format(Date(millis))
    }

    fun millisFromDateIso(dateIso: String): Long {
        return try {
            isoDateFormat.parse(dateIso)?.time ?: System.currentTimeMillis()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }

    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
