package com.oneui.calculatorwidget.provider

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.oneui.calculatorwidget.glance.CalculatorState
import com.oneui.calculatorwidget.glance.CalculatorWidget
import kotlin.math.abs

// ─────────────────────────────────────────────
//  Widget Receiver (AppWidgetProvider)
// ─────────────────────────────────────────────
/**
 * CalculatorWidgetReceiver — the AppWidgetProvider bridge for Glance.
 *
 * Registered in AndroidManifest.xml with the widget metadata.
 * Delegates all UI updates to [CalculatorWidget] (Glance).
 *
 * Android 16 (API 36) compatibility notes:
 *  - Uses 16 KB page-aligned memory via standard Glance coroutine patterns
 *  - Edge-to-edge rendering handled by the host launcher; widget respects
 *    system window insets through RemoteViews clipping.
 */
class CalculatorWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = CalculatorWidget()
}

// ─────────────────────────────────────────────
//  Preference keys — persisted state via DataStore
// ─────────────────────────────────────────────
object CalculatorPrefs {
    val EXPRESSION       = stringPreferencesKey("expression")
    val DISPLAY_RESULT   = stringPreferencesKey("display_result")
    val FIRST_OPERAND    = doublePreferencesKey("first_operand")
    val PENDING_OP       = stringPreferencesKey("pending_op")
    val JUST_EVALUATED   = stringPreferencesKey("just_evaluated") // "true"/"false"
}

// ─────────────────────────────────────────────
//  State definition — maps DataStore prefs → CalculatorState
// ─────────────────────────────────────────────
object CalculatorStateDefinition : GlanceStateDefinition<CalculatorState> {

    // Reuse Glance's built-in Preferences state definition for serialization
    private val delegate = PreferencesGlanceStateDefinition

    override suspend fun getDataStore(context: Context, fileKey: String) =
        delegate.getDataStore(context, fileKey)

    override fun getLocation(context: Context, fileKey: String) =
        delegate.getLocation(context, fileKey)
}

// ─────────────────────────────────────────────
//  Action key passed from button clicks
// ─────────────────────────────────────────────
object ButtonAction {
    val KEY = ActionParameters.Key<String>("button_key")
}

// ─────────────────────────────────────────────
//  ActionCallback — handles every button tap
// ─────────────────────────────────────────────
/**
 * Processes a button label (e.g. "7", "+", "AC", "=") and updates the
 * widget's persisted state, which triggers a Glance recomposition.
 *
 * Haptic feedback is fired via the VibratorManager API (Android 12+).
 */
class CalculatorActionCallback : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val buttonLabel = parameters[ButtonAction.KEY] ?: return

        // Fire haptic feedback
        CalculatorStateManager.triggerHaptic(context, buttonLabel)

        // Update state
        updateAppWidgetState(
            context = context,
            definition = PreferencesGlanceStateDefinition,
            glanceId = glanceId
        ) { prefs ->
            CalculatorStateManager.reduce(prefs, buttonLabel)
        }

        // Trigger recomposition
        CalculatorWidget().update(context, glanceId)
    }
}

// ─────────────────────────────────────────────
//  State Manager — pure calculator logic
// ─────────────────────────────────────────────
object CalculatorStateManager {

    /**
     * Reduces the current DataStore [Preferences] with [input] → new Preferences.
     * Kept as a pure function so it is testable without Android context.
     */
    fun reduce(prefs: Preferences, input: String): Preferences.Editor.() -> Unit = {
        val expression     = prefs[CalculatorPrefs.EXPRESSION] ?: ""
        val displayResult  = prefs[CalculatorPrefs.DISPLAY_RESULT] ?: "0"
        val firstOperand   = if (prefs[CalculatorPrefs.FIRST_OPERAND] != null)
            prefs[CalculatorPrefs.FIRST_OPERAND] else null
        val pendingOp      = prefs[CalculatorPrefs.PENDING_OP]
        val justEvaluated  = prefs[CalculatorPrefs.JUST_EVALUATED] == "true"

        when {
            // ── Clear ────────────────────────────────────
            input == "AC" -> {
                this[CalculatorPrefs.EXPRESSION]     = ""
                this[CalculatorPrefs.DISPLAY_RESULT] = "0"
                remove(CalculatorPrefs.FIRST_OPERAND)
                remove(CalculatorPrefs.PENDING_OP)
                this[CalculatorPrefs.JUST_EVALUATED] = "false"
            }

            // ── Toggle Sign ──────────────────────────────
            input == "+/-" -> {
                val current = displayResult.toDoubleOrNull() ?: 0.0
                val toggled = current * -1.0
                this[CalculatorPrefs.DISPLAY_RESULT] = formatNumber(toggled)
                this[CalculatorPrefs.EXPRESSION]     = expression
            }

            // ── Percentage ───────────────────────────────
            input == "%" -> {
                val current = displayResult.toDoubleOrNull() ?: 0.0
                val pct = if (firstOperand != null) firstOperand * (current / 100.0)
                          else current / 100.0
                this[CalculatorPrefs.DISPLAY_RESULT] = formatNumber(pct)
                this[CalculatorPrefs.EXPRESSION]     = "$expression%"
            }

            // ── Decimal point ────────────────────────────
            input == "." -> {
                val current = if (justEvaluated) "0" else displayResult
                if (!current.contains(".")) {
                    this[CalculatorPrefs.DISPLAY_RESULT] = "$current."
                    this[CalculatorPrefs.JUST_EVALUATED] = "false"
                }
            }

            // ── Operators: +, −, ×, ÷ ───────────────────
            input in listOf("+", "−", "×", "÷") -> {
                val current = displayResult.toDoubleOrNull() ?: 0.0

                // Chain evaluation if there's already a pending op
                val result = if (firstOperand != null && pendingOp != null && !justEvaluated) {
                    evaluate(firstOperand, current, pendingOp)
                } else {
                    current
                }

                this[CalculatorPrefs.FIRST_OPERAND]  = result
                this[CalculatorPrefs.PENDING_OP]     = input
                this[CalculatorPrefs.EXPRESSION]     = "${formatNumber(result)} $input"
                this[CalculatorPrefs.DISPLAY_RESULT] = formatNumber(result)
                this[CalculatorPrefs.JUST_EVALUATED] = "true"
            }

            // ── Equals ───────────────────────────────────
            input == "=" -> {
                val second = displayResult.toDoubleOrNull() ?: 0.0
                if (firstOperand != null && pendingOp != null) {
                    val result = evaluate(firstOperand, second, pendingOp)
                    val newExpression = "${formatNumber(firstOperand)} $pendingOp ${formatNumber(second)} ="
                    this[CalculatorPrefs.EXPRESSION]     = newExpression
                    this[CalculatorPrefs.DISPLAY_RESULT] = formatNumber(result)
                    this[CalculatorPrefs.JUST_EVALUATED] = "true"
                    remove(CalculatorPrefs.FIRST_OPERAND)
                    remove(CalculatorPrefs.PENDING_OP)
                }
            }

            // ── Digit input ──────────────────────────────
            else -> {
                val current = if (justEvaluated) "" else displayResult
                val newDisplay = if (current == "0" || current.isEmpty()) input
                                 else "$current$input"

                // Guard against excessively long inputs
                if (newDisplay.length <= 12) {
                    this[CalculatorPrefs.DISPLAY_RESULT] = newDisplay
                    this[CalculatorPrefs.JUST_EVALUATED] = "false"
                }
            }
        }
    }

    // ── Arithmetic core ──────────────────────────
    private fun evaluate(a: Double, b: Double, op: String): Double = when (op) {
        "+"  -> a + b
        "−"  -> a - b
        "×"  -> a * b
        "÷"  -> if (b != 0.0) a / b else Double.NaN
        else -> b
    }

    // ── Number formatting ────────────────────────
    fun formatNumber(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return "∞"
        // Show integer if there is no fractional part
        return if (value == kotlin.math.floor(value) && abs(value) < 1e10) {
            value.toLong().toString()
        } else {
            // Up to 8 significant digits
            "%.8g".format(value).trimEnd('0').trimEnd('.')
        }
    }

    // ── Haptic feedback ──────────────────────────
    fun triggerHaptic(context: Context, input: String) {
        try {
            val vibratorManager = context.getSystemService(
                Context.VIBRATOR_MANAGER_SERVICE
            ) as? android.os.VibratorManager
            val vibrator = vibratorManager?.defaultVibrator

            val effect = when (input) {
                "="  -> android.os.VibrationEffect.createOneShot(
                    60L, android.os.VibrationEffect.DEFAULT_AMPLITUDE
                )
                "AC" -> android.os.VibrationEffect.createOneShot(
                    80L, 180
                )
                in listOf("+", "−", "×", "÷") ->
                    android.os.VibrationEffect.createOneShot(30L, 100)
                else ->
                    android.os.VibrationEffect.createOneShot(15L, 80)
            }
            vibrator?.vibrate(effect)
        } catch (_: Exception) {
            // Haptic is non-critical; swallow silently
        }
    }
}
