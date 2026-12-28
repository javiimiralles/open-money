package com.javiimiralles.openmoney.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class DateAndGreetingUtilsTest {
    @Test
    fun formatDateEs_convertsIso() {
        assertEquals("04/09/2026", formatDateEs("2026-09-04"))
        assertEquals("31/01/2026", formatDateEs("2026-01-31"))
    }

    @Test
    fun utcMillis_roundTripsWithoutTimezoneShift() {
        val iso = "2026-02-28"
        assertEquals(iso, utcMillisToIso(isoToUtcMillis(iso)))
    }

    @Test
    fun dayOfIso_extractsDay() {
        assertEquals(31, dayOfIso("2026-01-31"))
        assertEquals(4, dayOfIso("2026-09-04"))
    }

    @Test
    fun getGreeting_matchesSpanishTimeWindows() {
        assertEquals("Buenos días", getGreeting(6))
        assertEquals("Buenos días", getGreeting(11))
        assertEquals("Buenas tardes", getGreeting(12))
        assertEquals("Buenas tardes", getGreeting(20))
        assertEquals("Buenas noches", getGreeting(21))
        assertEquals("Buenas noches", getGreeting(0))
        assertEquals("Buenas noches", getGreeting(5))
    }
}
