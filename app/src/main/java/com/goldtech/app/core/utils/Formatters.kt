package com.goldtech.app.core.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
private val ARABIC_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
private val ENGLISH_DIGITS = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')

fun String.toPersianDigits(): String = buildString {
    for (ch in this@toPersianDigits) {
        append(if (ch in '0'..'9') PERSIAN_DIGITS[ch - '0'] else ch)
    }
}

/** Convenience overload for values such as Int/Double: toPersianDigits(42). */
fun toPersianDigits(value: Any?): String = value?.toString().orEmpty().toPersianDigits()

fun String.toEnglishDigits(): String = buildString {
    for (ch in this@toEnglishDigits) {
        val p = PERSIAN_DIGITS.indexOf(ch)
        val a = ARABIC_DIGITS.indexOf(ch)
        append(
            when {
                ch in '0'..'9' -> ch
                p >= 0 -> ENGLISH_DIGITS[p]
                a >= 0 -> ENGLISH_DIGITS[a]
                else -> ch
            }
        )
    }
}

fun formatNumber(value: Long): String {
    val symbols = DecimalFormatSymbols(Locale.US).apply { groupingSeparator = '٬' }
    val formatted = DecimalFormat("#,###", symbols).format(value)
    return formatted.toPersianDigits()
}

fun formatNumber(value: Int): String = formatNumber(value.toLong())

fun formatToman(value: Long): String = "${formatNumber(value)} ${AppConstants.CURRENCY_LABEL}"

fun formatTomanShort(value: Long): String = when {
    value >= 1_000_000_000L -> "${formatNumber(value / 1_000_000_000L)} میلیارد تومان"
    value >= 1_000_000L -> "${formatNumber(value / 1_000_000L)} میلیون تومان"
    else -> formatToman(value)
}

fun maskPhone(phone: String): String {
    val normalized = phone.toEnglishDigits()
    return if (normalized.length >= 7) {
        "${normalized.take(4)}***${normalized.takeLast(2)}".toPersianDigits()
    } else normalized.toPersianDigits()
}

private val JALALI_MONTHS = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
)

private val TEHRAN_TIME_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Tehran")

/** Converts a Gregorian date to the Solar Hijri (Jalali) calendar. Pure JVM, no Android ICU dependency. */
internal fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
    val monthDays = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + monthDays[gm - 1]
    var jy = -1595 + (33 * (days / 12053))
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        jy += (days - 1) / 365
        days = (days - 1) % 365
    }
    val jm: Int
    val jd: Int
    if (days < 186) {
        jm = 1 + (days / 31)
        jd = 1 + (days % 31)
    } else {
        jm = 7 + ((days - 186) / 30)
        jd = 1 + ((days - 186) % 30)
    }
    return Triple(jy, jm, jd)
}

fun formatJalaliDate(epochMillis: Long): String {
    val calendar = Calendar.getInstance(TEHRAN_TIME_ZONE, Locale.US).apply { timeInMillis = epochMillis }
    val (jy, jm, jd) = gregorianToJalali(
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.DAY_OF_MONTH)
    )
    return "${toPersianDigits(jd)} ${JALALI_MONTHS.getOrElse(jm - 1) { "" }} ${toPersianDigits(jy)}"
}

fun formatJalaliDateTime(epochMillis: Long): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = TEHRAN_TIME_ZONE }
    val time = formatter.format(Date(epochMillis)).toPersianDigits()
    return "${formatJalaliDate(epochMillis)}، ساعت $time"
}

fun formatClock(epochMillis: Long): String =
    SimpleDateFormat("HH:mm", Locale.US).format(Date(epochMillis)).toPersianDigits()

fun formatRating(rating: Double): String {
    val text = String.format(Locale.US, "%.1f", rating)
    return text.toPersianDigits()
}

fun initialsOf(fullName: String): String {
    val parts = fullName.trim().split(" ").filter { it.isNotBlank() }
    if (parts.isEmpty()) return "گ"
    return parts.take(2).joinToString("") { it.first().toString() }
}
