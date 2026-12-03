package com.orimind.masrofati.util

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun Int.localized(): String =
    NumberFormat.getIntegerInstance(Locale.getDefault()).format(this)

fun Double.money(currency: String): String {
    val nf = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }
    return "${nf.format(this)} $currency"
}

/** يحوّل الأرقام العربية والفارسية إلى أرقام لاتينية حتى يقبلها المحلّل. */
fun String.normalizeDigits(): String = buildString {
    for (ch in this@normalizeDigits) {
        append(
            when (ch) {
                in '\u0660'..'\u0669' -> '0' + (ch - '\u0660')
                in '\u06F0'..'\u06F9' -> '0' + (ch - '\u06F0')
                '\u066B', ',' -> '.'
                else -> ch
            }
        )
    }
}

fun String.toAmountOrNull(): Double? =
    normalizeDigits().trim().toDoubleOrNull()?.takeIf { it > 0 }

fun YearMonth.startMillis(): Long =
    atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun YearMonth.endMillis(): Long =
    plusMonths(1).atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun YearMonth.title(): String =
    format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))

fun todayStartMillis(): Long =
    LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun todayEndMillis(): Long =
    LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

fun Long.timeLabel(): String =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))

fun LocalDate.dayLabel(): String =
    format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.getDefault()))
