package com.felstar.calculator

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CalculatorEngineTest {

    private lateinit var engine: CalculatorEngine

    @BeforeTest
    fun setUp() {
        engine = CalculatorEngine()
    }

    /** Feeds keys: digits, '.', operators, 'D' = DEL, 'C' = AC. */
    private fun press(keys: String): CalculatorEngine {
        for (k in keys) when (k) {
            in '0'..'9' -> engine.digit(k)
            '.' -> engine.dot()
            'D' -> engine.del()
            'C' -> engine.clear()
            else -> engine.operator(k.toString())
        }
        return engine
    }

    @Test fun startsAtZero() {
        assertEquals("0", engine.display)
        assertEquals("", engine.history)
    }

    @Test fun simpleAddition() {
        press("12+30=")
        assertEquals("42", engine.display)
        assertEquals("12+30=", engine.history)
    }

    @Test fun chainingEvaluatesLeftToRight() {
        press("2+3*4=")
        assertEquals("20", engine.display)
    }

    @Test fun intermediateResultShownAfterOperator() {
        press("2+3*")
        assertEquals("5", engine.display)
    }

    @Test fun continueAfterEqualsUsesFullPrecision() {
        press("1/3=*3=")
        assertEquals("1", engine.display)
    }

    @Test fun newNumberAfterEqualsStartsNewCalculation() {
        press("2+3=7+1=")
        assertEquals("8", engine.display)
        assertEquals("7+1=", engine.history)
    }

    @Test fun repeatedEqualsDoesNothing() {
        press("2+3===")
        assertEquals("5", engine.display)
        assertEquals("2+3=", engine.history)
    }

    @Test fun operatorSwapReplacesOperator() {
        press("5+-2=")
        assertEquals("3", engine.display)
        assertEquals("5-2=", engine.history)
    }

    @Test fun leadingDotThenOperatorDoesNotCrash() {
        press(".")
        assertEquals("0.", engine.display)
        press("+1=")
        assertEquals("1", engine.display)
    }

    @Test fun dotStartsNewNumberAfterDecimalResult() {
        press("5/2=")
        assertEquals("2.5", engine.display)
        press(".5+1=")
        assertEquals("1.5", engine.display)
    }

    @Test fun onlyOneDot() {
        press("1..2.3")
        assertEquals("1.23", engine.display)
    }

    @Test fun delOnNegativeResultDoesNotCrash() {
        press("0-5=")
        assertEquals("-5", engine.display)
        press("D+1=")
        assertEquals("-4", engine.display) // DEL ignored on a result
    }

    @Test fun delEditsEntryDownToZero() {
        press("12DD")
        assertEquals("0", engine.display)
        press("D7")
        assertEquals("7", engine.display)
    }

    @Test fun divideByZeroIsError() {
        press("8/0=")
        assertTrue(engine.isError)
        press("3")
        assertFalse(engine.isError)
        assertEquals("3", engine.display)
        assertEquals("", engine.history)
    }

    @Test fun overflowIsErrorNotCrash() {
        var steps = 0
        while (!engine.isError && steps++ < 40) press("999999999999999*")
        assertTrue(engine.isError)
        assertEquals(CalculatorEngine.ERROR, engine.display)
        press("+1=")
        assertEquals("1", engine.display)
    }

    @Test fun largeAndTinyNumbersUseScientific() {
        assertEquals("1E20", CalculatorEngine.format(1e20))
        assertEquals("1.5E-7", CalculatorEngine.format(1.5e-7))
        assertEquals("0", CalculatorEngine.format(-0.0))
    }

    @Test fun formatting() {
        val f = CalculatorEngine::format
        assertEquals("0", f(0.0))
        assertEquals("42", f(42.0))
        assertEquals("-42", f(-42.0))
        assertEquals("3.5", f(3.5))
        assertEquals("0.333333", f(1.0 / 3))
        assertEquals("0.666667", f(2.0 / 3))
        assertEquals("1", f(0.9999999))
        assertEquals("0.3", f(0.1 + 0.2))
        assertEquals("0", f(-0.0000001 + 0.0000001))
        assertEquals("999999999999999", f(999_999_999_999_999.0))
        assertEquals("1E15", f(1e15))
        assertEquals("-2.5E-7", f(-2.5e-7))
        assertEquals("1E-7", f(9.9999999e-8))
    }

    @Test fun decimalPointIsAlwaysDot() {
        press("2.5+1=")
        assertEquals("3.5", engine.display)
        press("*2=")
        assertEquals("7", engine.display)
    }

    @Test fun clearResetsEverything() {
        press("5+3C")
        assertEquals("0", engine.display)
        assertEquals("", engine.history)
        press("2=")
        assertEquals("2", engine.display)
    }

    @Test fun entryLengthIsLimited() {
        press("1234567890123456789")
        assertEquals("123456789012345", engine.display)
    }

    @Test fun stateRoundTrips() {
        press("7*6")
        val other = CalculatorEngine().apply { restore(engine.toState()) }
        other.operator("=")
        assertEquals("42", other.display)
    }
}
