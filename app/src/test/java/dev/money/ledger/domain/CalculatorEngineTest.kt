package dev.money.ledger.domain

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorEngineTest {
    @Test
    fun `respects multiplication and division precedence`() {
        assertEquals(BigDecimal("33"), CalculatorEngine.evaluate("12+7×3"))
        assertEquals(BigDecimal("20"), CalculatorEngine.evaluate("100÷4−5"))
    }

    @Test
    fun `supports decimal arithmetic`() {
        assertEquals(BigDecimal("11.75"), CalculatorEngine.evaluate("8.5+3.25"))
    }

    @Test
    fun `rejects incomplete expressions and division by zero`() {
        assertNull(CalculatorEngine.evaluate("20+"))
        assertNull(CalculatorEngine.evaluate("20÷0"))
        assertNull(CalculatorEngine.evaluate("1..2+3"))
    }

    @Test
    fun `rounds positive results to minor units`() {
        assertEquals(12_346L, CalculatorEngine.toMinorUnits(BigDecimal("123.455")))
        assertNull(CalculatorEngine.toMinorUnits(BigDecimal("-1")))
        assertNull(CalculatorEngine.toMinorUnits(BigDecimal.ZERO))
    }
}

