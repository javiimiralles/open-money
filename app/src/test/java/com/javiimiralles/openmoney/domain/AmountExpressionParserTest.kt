package com.javiimiralles.openmoney.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AmountExpressionParserTest {
    @Test
    fun hasExpressionOperator_detectsBinaryOperatorsOnly() {
        assertFalse(hasExpressionOperator(""))
        assertFalse(hasExpressionOperator("12,50"))
        assertFalse(hasExpressionOperator("-12,50"))
        assertTrue(hasExpressionOperator("12,50+5,20"))
        assertTrue(hasExpressionOperator("20-4"))
        assertTrue(hasExpressionOperator("3×5"))
        assertTrue(hasExpressionOperator("3*5"))
        assertTrue(hasExpressionOperator("40÷2"))
        assertTrue(hasExpressionOperator("40/2"))
    }

    @Test
    fun evaluateAmountExpression_handlesPrecedenceAndSpanishDecimals() {
        assertEquals(17.7, evaluateAmountExpression("12,50+5,20")!!, 1e-9)
        assertEquals(14.0, evaluateAmountExpression("2 + 3 * 4")!!, 1e-9)
        assertEquals(14.0, evaluateAmountExpression("2+3×4")!!, 1e-9)
        assertEquals(7.5, evaluateAmountExpression("10 - 5 ÷ 2")!!, 1e-9)
        assertEquals(1234.5, evaluateAmountExpression("1.200,50 + 34")!!, 1e-9)
        assertEquals(-5.0, evaluateAmountExpression("-10 + 5")!!, 1e-9)
    }

    @Test
    fun evaluateAmountExpression_rejectsInvalidAndDivideByZero() {
        assertNull(evaluateAmountExpression(""))
        assertNull(evaluateAmountExpression("10 / 0"))
        assertNull(evaluateAmountExpression("10 ÷ 0"))
        assertNull(evaluateAmountExpression("12+"))
        assertNull(evaluateAmountExpression("abc"))
        assertNull(evaluateAmountExpression("12..3"))
    }

    @Test
    fun resolveAmountInput_dispatchesPlainAndExpressionInputs() {
        assertEquals(42.5, resolveAmountInput("42,50")!!, 1e-9)
        assertEquals(21.25, resolveAmountInput("42,50 ÷ 2")!!, 1e-9)
    }
}
