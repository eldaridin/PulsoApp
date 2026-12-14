package com.example.pulsoapp.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val clLocale: Locale = Locale.forLanguageTag("es-CL")
private val clpFormat: NumberFormat = NumberFormat.getInstance(clLocale).apply {
    maximumFractionDigits = 0
    minimumFractionDigits = 0
}

fun formatClp(amount: Long): String = "$" + clpFormat.format(amount)

fun formatClpSignedExpense(amount: Long): String = if (amount == 0L) "$0" else "-$" + clpFormat.format(amount)

fun formatClpInputDigits(digits: String): String {
    val clean = digits.trimStart('0').ifEmpty { "0" }
    val n = clean.toLongOrNull() ?: 0L
    return clpFormat.format(n)
}

fun digitsToLong(digits: String): Long = digits.toLongOrNull() ?: 0L

fun monthYearLabel(date: LocalDate): String {
    val fmt = DateTimeFormatter.ofPattern("MMMM yyyy", clLocale)
    val raw = date.format(fmt)
    return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(clLocale) else it.toString() }
}

fun monthYearShortCaps(ym: YearMonth): String {
    val fmt = DateTimeFormatter.ofPattern("MMM yyyy", clLocale)
    return ym.atDay(1).format(fmt).uppercase(clLocale)
}

fun monthNameTitle(ym: YearMonth): String {
    val fmt = DateTimeFormatter.ofPattern("MMMM yyyy", clLocale)
    val raw = ym.atDay(1).format(fmt)
    return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(clLocale) else it.toString() }
}

fun fullDateLabel(date: LocalDate): String {
    val fmt = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", clLocale)
    return date.format(fmt)
}

fun shortDayMonth(date: LocalDate): String {
    val fmt = DateTimeFormatter.ofPattern("d MMM", clLocale)
    return date.format(fmt)
}
