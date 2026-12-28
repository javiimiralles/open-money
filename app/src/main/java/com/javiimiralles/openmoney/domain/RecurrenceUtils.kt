package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import java.time.LocalDate
import java.time.YearMonth

private const val MAX_CATCH_UP_ITERATIONS = 1000

private fun addMonthsClamped(iso: String, monthsToAdd: Long, anchorDay: Int?): String {
    val date = LocalDate.parse(iso)
    val day = anchorDay ?: date.dayOfMonth
    val targetMonth = YearMonth.of(date.year, date.month).plusMonths(monthsToAdd)
    val clampedDay = minOf(day, targetMonth.lengthOfMonth())
    return targetMonth.atDay(clampedDay).toString()
}

fun nextOccurrence(
    fromIso: String,
    frequency: RecurrenceFrequency,
    intervalDays: Long? = null,
    anchorDay: Int? = null,
): String = when (frequency) {
    RecurrenceFrequency.WEEKLY -> LocalDate.parse(fromIso).plusDays(7).toString()
    RecurrenceFrequency.EVERY_N_DAYS -> {
        val days = intervalDays ?: 0L
        require(days >= 1L) { "interval_days must be >= 1 for every_n_days frequency." }
        LocalDate.parse(fromIso).plusDays(days).toString()
    }
    RecurrenceFrequency.MONTHLY -> addMonthsClamped(fromIso, 1, anchorDay)
    RecurrenceFrequency.YEARLY -> addMonthsClamped(fromIso, 12, anchorDay)
}

fun computeCatchUpDates(
    nextExecutionIso: String,
    asOfIso: String,
    frequency: RecurrenceFrequency,
    intervalDays: Long? = null,
    anchorDay: Int? = null,
): List<String> {
    if (nextExecutionIso > asOfIso) return emptyList()
    val dates = mutableListOf<String>()
    var current = nextExecutionIso
    var iterations = 0
    while (current <= asOfIso && iterations < MAX_CATCH_UP_ITERATIONS) {
        dates.add(current)
        iterations += 1
        val next = nextOccurrence(current, frequency, intervalDays, anchorDay)
        if (next <= current) break
        current = next
    }
    return dates
}
