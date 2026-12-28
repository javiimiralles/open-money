package com.javiimiralles.openmoney.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyUtilsTest {
    @Test
    fun parseAmount_handlesFormats() {
        assertEquals(1234.56, parseAmount("1234.56")!!, 1e-9)
        assertEquals(1234.56, parseAmount("1234,56")!!, 1e-9)
        assertEquals(1234.56, parseAmount("1.234,56")!!, 1e-9)
        assertEquals(1234.56, parseAmount("1,234.56")!!, 1e-9)
        assertEquals(0.0, parseAmount("0")!!, 1e-9)
        assertEquals(100.0, parseAmount("100")!!, 1e-9)
        assertEquals(-50.5, parseAmount("-50.5")!!, 1e-9)
        assertEquals(12.5, parseAmount("  12,50  ")!!, 1e-9)
    }

    @Test
    fun parseAmount_rejectsInvalid() {
        assertNull(parseAmount(""))
        assertNull(parseAmount("   "))
        assertNull(parseAmount("abc"))
        assertNull(parseAmount("12a"))
    }

    @Test
    fun formatMoney_formatsEsLocale() {
        assertEquals("1.234,56 EUR", formatMoney(1234.56, "EUR"))
        assertEquals("0,00 EUR", formatMoney(0.0, "EUR"))
        assertEquals("-50,50 USD", formatMoney(-50.5, "USD"))
        assertEquals("1.000,00 EUR", formatMoney(1000.0, "EUR"))
        assertEquals("0,00 EUR", formatMoney(-0.001, "EUR"))
    }

    @Test
    fun formatPercent_formatsWithSignAndComma() {
        assertEquals("+25,00 %", formatPercent(0.25))
        assertEquals("-12,34 %", formatPercent(-0.1234))
        assertEquals("+0,00 %", formatPercent(0.0))
    }
}
