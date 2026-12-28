package com.javiimiralles.openmoney.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TransferUtilsTest {
    @Test
    fun roundToCents_roundsHalfUp() {
        assertEquals(1.01, roundToCents(1.006), 1e-9)
        assertEquals(1.0, roundToCents(1.004), 1e-9)
        assertEquals(110.56, roundToCents(110.555), 1e-9)
    }

    @Test
    fun crossRate_derivesRatesAgainstEur() {
        val rates = mapOf("EUR" to 1.0, "USD" to 1.1, "GBP" to 0.85)
        assertEquals(1.0, crossRate("EUR", "EUR", rates)!!, 1e-9)
        assertEquals(1.1, crossRate("EUR", "USD", rates)!!, 1e-9)
        assertEquals(1.0 / 1.1, crossRate("USD", "EUR", rates)!!, 1e-9)
        assertEquals(0.85 / 1.1, crossRate("USD", "GBP", rates)!!, 1e-9)
        assertEquals(1.1, crossRate("EUR", "USD", mapOf("USD" to 1.1))!!, 1e-9)
        assertNull(crossRate("EUR", "JPY", rates))
        assertNull(crossRate("JPY", "EUR", rates))
    }

    @Test
    fun destinationAndRate_roundTrip() {
        assertEquals(110.0, destinationAmountFromRate(100.0, 1.1), 1e-9)
        assertEquals(36.66, destinationAmountFromRate(33.33, 1.1), 1e-9)
        assertEquals(1.1, rateFromAmounts(100.0, 110.0), 1e-9)
        assertEquals(108.34, destinationAmountFromRate(100.0, rateFromAmounts(100.0, 108.34)), 1e-9)
    }

    @Test
    fun formHelpers_syncAllFields() {
        val accounts = listOf(
            CurrencyAccountRef(1, "EUR"),
            CurrencyAccountRef(2, "EUR"),
            CurrencyAccountRef(3, "USD"),
        )
        val rates = mapOf("USD" to 1.1)
        val base = TransferFormState("100", 1, 3, "", "")

        assertEquals(TransferDefaultsResult("", ""), transferDefaults(base.copy(destinationAccountId = null), accounts, rates))
        assertEquals(TransferDefaultsResult("100", ""), transferDefaults(base.copy(destinationAccountId = 2), accounts, rates))
        assertEquals(TransferDefaultsResult("110", "1.1"), transferDefaults(base, accounts, rates))
        assertEquals(TransferDefaultsResult("", ""), transferDefaults(base, accounts, emptyMap()))

        val sameUpdated = applyTransferAmount(base.copy(destinationAccountId = 2), "50", accounts, rates)
        assertEquals("50", sameUpdated.destinationAmount)
        assertEquals("", sameUpdated.fxRate)

        val rescaled = applyTransferAmount(base.copy(fxRate = "2"), "50", accounts, rates)
        assertEquals("100", rescaled.destinationAmount)
        assertEquals("2", rescaled.fxRate)

        val prefilled = applyTransferAmount(base, "10", accounts, rates)
        assertEquals("11", prefilled.destinationAmount)
        assertEquals("1.1", prefilled.fxRate)

        assertEquals("150", applyTransferFxRate(base, "1.5").destinationAmount)
        assertEquals("1.0834", applyTransferDestinationAmount(base, "108.34").fxRate)
        assertEquals("", applyTransferFxRate(base.copy(amount = ""), "1.5").destinationAmount)
    }
}
