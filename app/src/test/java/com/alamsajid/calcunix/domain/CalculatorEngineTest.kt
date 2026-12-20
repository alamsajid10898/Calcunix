package com.alamsajid.calcunix.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    private fun evalDeg(expression: String): Double =
        CalculatorEngine.evaluate(expression, AngleMode.DEG)

    private fun evalRad(expression: String): Double =
        CalculatorEngine.evaluate(expression, AngleMode.RAD)

    @Test
    fun basicArithmetic_respectsPrecedence() {
        assertEquals(14.0, evalDeg("2+3×4"), 1e-12)
        assertEquals(20.0, evalDeg("(2+3)×4"), 1e-12)
        assertEquals(1.0, evalDeg("10÷2-4"), 1e-12)
        assertEquals(5.0, evalDeg("2+3×4-9"), 1e-12)
    }

    @Test
    fun implicitMultiplication_isSupported() {
        assertEquals(14.0, evalDeg("2(3+4)"), 1e-12)
        assertEquals(27.0, evalDeg("3(4+5)"), 1e-12)
        assertEquals(6.283185307179586, evalDeg("2π"), 1e-12)
        assertEquals(0.25, evalDeg("sin(30)cos(60)"), 1e-12)
    }

    @Test
    fun unaryMinus_isSupported() {
        assertEquals(-3.0, evalDeg("-5+2"), 1e-12)
        assertEquals(10.0, evalDeg("−5×−2"), 1e-12)
        assertEquals(-4.0, evalDeg("-2^2"), 1e-12)
        assertEquals(0.5, evalDeg("2^-1"), 1e-12)
    }

    @Test
    fun power_isRightAssociative() {
        assertEquals(512.0, evalDeg("2^3^2"), 1e-12)
        assertEquals(8.0, evalDeg("2^3"), 1e-12)
    }

    @Test
    fun postfixOperators_work() {
        assertEquals(120.0, evalDeg("5!"), 1e-12)
        assertEquals(1.0, evalDeg("0!"), 1e-12)
        assertEquals(25.0, evalDeg("5²"), 1e-12)
        assertEquals(0.5, evalDeg("50%"), 1e-12)
        assertEquals(36.0, evalDeg("3!²"), 1e-12)
        assertEquals(20.0, evalDeg("200×10%"), 1e-12)
    }

    @Test
    fun trigonometry_usesAngleMode() {
        assertEquals(0.5, evalDeg("sin(30)"), 1e-12)
        assertEquals(0.0, evalDeg("sin(180)"), 0.0)
        assertEquals(0.5, evalDeg("cos(60)"), 1e-12)
        assertEquals(0.0, evalDeg("cos(90)"), 0.0)
        assertEquals(1.0, evalDeg("tan(45)"), 1e-12)
        assertEquals(30.0, evalDeg("asin(0.5)"), 1e-12)
        assertEquals(60.0, evalDeg("acos(0.5)"), 1e-12)
        assertEquals(45.0, evalDeg("atan(1)"), 1e-12)
        assertEquals(1.0, evalRad("sin(π/2)"), 1e-12)
        assertEquals(0.5, evalDeg("sin30"), 1e-12)
    }

    @Test
    fun functions_work() {
        assertEquals(3.0, evalDeg("sqrt(9)"), 1e-12)
        assertEquals(4.0, evalDeg("√(16)"), 1e-12)
        assertEquals(1.0, evalDeg("ln(e)"), 1e-12)
        assertEquals(3.0, evalDeg("log(1000)"), 1e-12)
        assertEquals(0.25, evalDeg("inv(4)"), 1e-12)
        assertEquals(7.0, evalDeg("abs(-7)"), 1e-12)
    }

    @Test
    fun autoBalancedParentheses_areSupported() {
        assertEquals(0.5, evalDeg("sin(30"), 1e-12)
        assertEquals(3.0, evalDeg("sqrt(9"), 1e-12)
        assertEquals(20.0, evalDeg("(2+3)×4"), 1e-12)
    }

    @Test
    fun groupedCommas_areAcceptedInInput() {
        assertEquals(1235.0, evalDeg("1,234+1"), 1e-12)
    }

    @Test
    fun precision_isRoundedForDisplay() {
        assertEquals("0.3", CalculatorEngine.format(evalDeg("0.1+0.2")))
        assertEquals("0.333333333333", CalculatorEngine.format(evalDeg("1÷3")))
    }

    @Test
    fun formatting_groupsThousands() {
        assertEquals("1,234,567.89", CalculatorEngine.formatGrouped(1234567.89))
        assertEquals("1,000", CalculatorEngine.formatGrouped(1000.0))
        assertEquals("-1,234.5", CalculatorEngine.formatGrouped(-1234.5))
        assertEquals("0", CalculatorEngine.formatGrouped(0.0))
    }

    @Test
    fun formatting_usesScientificForVeryLargeAndSmallNumbers() {
        assertEquals("1E13", CalculatorEngine.format(1e13))
        assertEquals("1E-10", CalculatorEngine.format(1e-10))
        assertEquals("2.5E15", CalculatorEngine.format(2.5e15))
    }

    @Test
    fun preview_returnsFormattedValueOrNull() {
        assertEquals("4", CalculatorEngine.preview("2+2", AngleMode.DEG))
        assertEquals("1,000", CalculatorEngine.preview("10×100", AngleMode.DEG))
        assertNull(CalculatorEngine.preview("2+", AngleMode.DEG))
        assertNull(CalculatorEngine.preview("", AngleMode.DEG))
        assertNull(CalculatorEngine.preview("1÷0", AngleMode.DEG))
    }

    @Test
    fun errors_areReportedAsCalculatorException() {
        assertThrows(CalculatorException::class.java) { evalDeg("1÷0") }
        assertThrows(CalculatorException::class.java) { evalDeg("sqrt(-1)") }
        assertThrows(CalculatorException::class.java) { evalDeg("ln(0)") }
        assertThrows(CalculatorException::class.java) { evalDeg("log(-5)") }
        assertThrows(CalculatorException::class.java) { evalDeg("(-1)!") }
        assertThrows(CalculatorException::class.java) { evalDeg("2.5!") }
        assertThrows(CalculatorException::class.java) { evalDeg("171!") }
        assertThrows(CalculatorException::class.java) { evalDeg("tan(90)") }
        assertThrows(CalculatorException::class.java) { evalDeg("asin(2)") }
        assertThrows(CalculatorException::class.java) { evalDeg("2+") }
        assertThrows(CalculatorException::class.java) { evalDeg("1.2.3") }
        assertThrows(CalculatorException::class.java) { evalDeg("@") }
    }

    @Test
    fun errorMessages_areHumanReadable() {
        val error = runCatching { evalDeg("5÷0") }.exceptionOrNull()
        assertTrue(error is CalculatorException)
        assertEquals("Cannot divide by zero", error?.message)
    }
}
