package com.techbyte.cashapp.util

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formatters {
    private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US)
    private val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US)

    fun money(cents: Long): String {
        val sign = if (cents < 0) "-" else ""
        val abs = kotlin.math.abs(cents)
        val rupees = abs / 100
        val remainder = abs % 100
        return "LKR $sign${"%,d".format(Locale.US, rupees)}.${"%02d".format(remainder)}"
    }

    fun date(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(dateFormatter)

    fun month(yearMonth: YearMonth): String = yearMonth.format(monthFormatter)

    fun parseAmountToCents(raw: String): Long? {
        val cleaned = raw.trim().replace(",", "")
        if (cleaned.isEmpty()) return null
        val value = cleaned.toBigDecimalOrNull() ?: return null
        if (value < java.math.BigDecimal.ZERO) return null
        return value.movePointRight(2).setScale(0, java.math.RoundingMode.HALF_UP).longValueExact()
    }

    fun centsToInput(cents: Long): String {
        val rupees = cents / 100
        val remainder = cents % 100
        return "$rupees.${"%02d".format(remainder)}"
    }
}
