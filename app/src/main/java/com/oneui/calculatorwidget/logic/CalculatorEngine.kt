package com.oneui.calculatorwidget.logic

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.floor

/**
 * CalculatorEngine — pure Kotlin arithmetic logic.
 *
 * Exposes a [StateFlow] of [CalculatorUiState] that the Compose UI observes.
 * Designed to be testable without Android dependencies.
 *
 * Operator precedence: single pending op (classic calculator model).
 * Chaining: "3 + 5 × 2" evaluates left-to-right: (3+5)×2 = 16.
 */
class CalculatorEngine {

    private val _state = MutableStateFlow(CalculatorUiState())
    val state: StateFlow<CalculatorUiState> = _state.asStateFlow()

    // ─────────────────────────────────────────────
    //  Public API
    // ─────────────────────────────────────────────
    fun process(input: String) {
        _state.value = reduce(_state.value, input)
    }

    // ─────────────────────────────────────────────
    //  Reducer
    // ─────────────────────────────────────────────
    private fun reduce(s: CalculatorUiState, input: String): CalculatorUiState = when {

        // ── All Clear ─────────────────────────────
        input == "AC" -> CalculatorUiState()

        // ── Toggle sign ───────────────────────────
        input == "+/-" -> {
            val current = s.displayResult.toDoubleOrNull() ?: 0.0
            s.copy(displayResult = formatNumber(current * -1.0))
        }

        // ── Percentage ────────────────────────────
        input == "%" -> {
            val current = s.displayResult.toDoubleOrNull() ?: 0.0
            val pct = if (s.firstOperand != null)
                s.firstOperand * (current / 100.0)
            else
                current / 100.0
            s.copy(
                displayResult = formatNumber(pct),
                expression = s.expression + "%"
            )
        }

        // ── Decimal ───────────────────────────────
        input == "." -> {
            if (!s.displayResult.contains(".")) {
                val base = if (s.justEvaluated) "0" else s.displayResult
                s.copy(
                    displayResult = "$base.",
                    justEvaluated = false
                )
            } else s
        }

        // ── Operators ─────────────────────────────
        input in OPERATORS -> {
            val current = s.displayResult.toDoubleOrNull() ?: 0.0
            val result = if (s.firstOperand != null && s.pendingOp != null && !s.justEvaluated) {
                evaluate(s.firstOperand, current, s.pendingOp)
            } else current

            s.copy(
                firstOperand  = result,
                pendingOp     = input,
                expression    = "${formatNumber(result)} $input",
                displayResult = formatNumber(result),
                justEvaluated = true
            )
        }

        // ── Equals ────────────────────────────────
        input == "=" -> {
            val second = s.displayResult.toDoubleOrNull() ?: 0.0
            if (s.firstOperand != null && s.pendingOp != null) {
                val result = evaluate(s.firstOperand, second, s.pendingOp)
                s.copy(
                    expression    = "${formatNumber(s.firstOperand)} ${s.pendingOp} ${formatNumber(second)} =",
                    displayResult = formatNumber(result),
                    firstOperand  = null,
                    pendingOp     = null,
                    justEvaluated = true
                )
            } else s
        }

        // ── Digit input ───────────────────────────
        else -> {
            val current = if (s.justEvaluated) "" else s.displayResult
            val newDisplay = if (current == "0" || current.isEmpty()) input
                             else "$current$input"

            if (newDisplay.length <= 12) {
                s.copy(
                    displayResult = newDisplay,
                    justEvaluated = false
                )
            } else s
        }
    }

    // ─────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────
    companion object {
        val OPERATORS = setOf("+", "−", "×", "÷")

        fun evaluate(a: Double, b: Double, op: String): Double = when (op) {
            "+"  -> a + b
            "−"  -> a - b
            "×"  -> a * b
            "÷"  -> if (b != 0.0) a / b else Double.NaN
            else -> b
        }

        fun formatNumber(value: Double): String {
            if (value.isNaN()) return "Error"
            if (value.isInfinite()) return "∞"
            return if (value == floor(value) && abs(value) < 1e12) {
                value.toLong().toString()
            } else {
                "%.8g".format(value).trimEnd('0').trimEnd('.')
            }
        }
    }
}

// ─────────────────────────────────────────────
//  UI state model
// ─────────────────────────────────────────────
data class CalculatorUiState(
    val expression:    String  = "",
    val displayResult: String  = "0",
    val firstOperand:  Double? = null,
    val pendingOp:     String? = null,
    val justEvaluated: Boolean = false
)
