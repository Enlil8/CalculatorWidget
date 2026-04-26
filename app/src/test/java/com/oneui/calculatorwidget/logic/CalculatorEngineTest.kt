package com.oneui.calculatorwidget.logic

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * CalculatorEngineTest — validates arithmetic logic without Android dependencies.
 *
 * Run with: ./gradlew :app:test
 */
class CalculatorEngineTest {

    private lateinit var engine: CalculatorEngine

    @Before
    fun setup() {
        engine = CalculatorEngine()
    }

    @Test fun `initial state shows zero`() = runTest {
        assertEquals("0", engine.state.first().displayResult)
    }

    @Test fun `digit input replaces zero`() = runTest {
        engine.process("5")
        assertEquals("5", engine.state.first().displayResult)
    }

    @Test fun `AC resets to zero`() = runTest {
        engine.process("9")
        engine.process("+")
        engine.process("3")
        engine.process("AC")
        val s = engine.state.first()
        assertEquals("0", s.displayResult)
        assertNull(s.firstOperand)
        assertNull(s.pendingOp)
    }

    @Test fun `addition 3 plus 5 equals 8`() = runTest {
        engine.process("3")
        engine.process("+")
        engine.process("5")
        engine.process("=")
        assertEquals("8", engine.state.first().displayResult)
    }

    @Test fun `subtraction 10 minus 4 equals 6`() = runTest {
        engine.process("1")
        engine.process("0")
        engine.process("−")
        engine.process("4")
        engine.process("=")
        assertEquals("6", engine.state.first().displayResult)
    }

    @Test fun `multiplication 7 times 6 equals 42`() = runTest {
        engine.process("7")
        engine.process("×")
        engine.process("6")
        engine.process("=")
        assertEquals("42", engine.state.first().displayResult)
    }

    @Test fun `division 9 divided by 3 equals 3`() = runTest {
        engine.process("9")
        engine.process("÷")
        engine.process("3")
        engine.process("=")
        assertEquals("3", engine.state.first().displayResult)
    }

    @Test fun `division by zero returns Error`() = runTest {
        engine.process("5")
        engine.process("÷")
        engine.process("0")
        engine.process("=")
        assertEquals("Error", engine.state.first().displayResult)
    }

    @Test fun `percentage of standalone value`() = runTest {
        engine.process("5")
        engine.process("0")
        engine.process("%")
        assertEquals("0.5", engine.state.first().displayResult)
    }

    @Test fun `toggle sign negates positive number`() = runTest {
        engine.process("8")
        engine.process("+/-")
        assertEquals("-8", engine.state.first().displayResult)
    }

    @Test fun `chained operations evaluate left to right`() = runTest {
        // 3 + 5 = 8, then × 2 = 16
        engine.process("3")
        engine.process("+")
        engine.process("5")
        engine.process("×")   // triggers intermediate eval: 3+5=8
        engine.process("2")
        engine.process("=")
        assertEquals("16", engine.state.first().displayResult)
    }

    @Test fun `decimal input works`() = runTest {
        engine.process("3")
        engine.process(".")
        engine.process("1")
        engine.process("4")
        assertEquals("3.14", engine.state.first().displayResult)
    }

    @Test fun `double decimal is ignored`() = runTest {
        engine.process("1")
        engine.process(".")
        engine.process(".")  // second dot ignored
        engine.process("5")
        assertEquals("1.5", engine.state.first().displayResult)
    }
}
