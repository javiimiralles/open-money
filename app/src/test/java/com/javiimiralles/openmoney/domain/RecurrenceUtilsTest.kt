package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import org.junit.Assert.assertEquals
import org.junit.Test

class RecurrenceUtilsTest {
    @Test
    fun weekly_adds7Days() {
        assertEquals("2026-01-08", nextOccurrence("2026-01-01", RecurrenceFrequency.WEEKLY))
    }

    @Test
    fun everyNDays_addsNDays() {
        assertEquals("2026-01-04", nextOccurrence("2026-01-01", RecurrenceFrequency.EVERY_N_DAYS, 3))
        assertEquals("2026-01-20", nextOccurrence("2026-01-10", RecurrenceFrequency.EVERY_N_DAYS, 10))
    }

    @Test(expected = IllegalArgumentException::class)
    fun everyNDays_rejectsZero() {
        nextOccurrence("2026-01-01", RecurrenceFrequency.EVERY_N_DAYS, 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun everyNDays_rejectsNull() {
        nextOccurrence("2026-01-01", RecurrenceFrequency.EVERY_N_DAYS, null)
    }

    @Test
    fun monthly_clampsAndRestoresAnchorDay() {
        assertEquals("2026-02-28", nextOccurrence("2026-01-31", RecurrenceFrequency.MONTHLY))
        assertEquals("2026-02-28", nextOccurrence("2026-01-31", RecurrenceFrequency.MONTHLY, anchorDay = 31))
        assertEquals("2026-03-31", nextOccurrence("2026-02-28", RecurrenceFrequency.MONTHLY, anchorDay = 31))
        assertEquals("2024-02-29", nextOccurrence("2024-01-31", RecurrenceFrequency.MONTHLY))
        assertEquals("2026-02-15", nextOccurrence("2026-01-15", RecurrenceFrequency.MONTHLY))
    }

    @Test
    fun yearly_handlesLeapYearsAndAnchor() {
        assertEquals("2025-02-28", nextOccurrence("2024-02-29", RecurrenceFrequency.YEARLY))
        assertEquals("2026-02-28", nextOccurrence("2025-02-28", RecurrenceFrequency.YEARLY))
        assertEquals("2028-02-29", nextOccurrence("2027-02-28", RecurrenceFrequency.YEARLY, anchorDay = 29))
        assertEquals("2027-03-15", nextOccurrence("2026-03-15", RecurrenceFrequency.YEARLY))
    }

    @Test
    fun computeCatchUpDates_coversCases() {
        assertEquals(emptyList<String>(), computeCatchUpDates("2026-02-01", "2026-01-15", RecurrenceFrequency.WEEKLY))
        assertEquals(listOf("2026-01-15"), computeCatchUpDates("2026-01-15", "2026-01-15", RecurrenceFrequency.WEEKLY))
        assertEquals(
            listOf("2026-01-01", "2026-01-08", "2026-01-15"),
            computeCatchUpDates("2026-01-01", "2026-01-15", RecurrenceFrequency.WEEKLY),
        )
        assertEquals(
            listOf("2026-01-01", "2026-01-04", "2026-01-07"),
            computeCatchUpDates("2026-01-01", "2026-01-07", RecurrenceFrequency.EVERY_N_DAYS, 3),
        )
        assertEquals(
            listOf("2026-01-31", "2026-02-28", "2026-03-31"),
            computeCatchUpDates("2026-01-31", "2026-03-31", RecurrenceFrequency.MONTHLY, anchorDay = 31),
        )
        assertEquals(
            listOf("2024-02-29", "2025-02-28", "2026-02-28"),
            computeCatchUpDates("2024-02-29", "2026-02-28", RecurrenceFrequency.YEARLY),
        )
    }
}
