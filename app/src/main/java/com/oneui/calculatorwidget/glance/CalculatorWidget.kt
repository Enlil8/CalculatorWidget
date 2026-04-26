package com.oneui.calculatorwidget.glance

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import com.oneui.calculatorwidget.R
import com.oneui.calculatorwidget.provider.ButtonAction
import com.oneui.calculatorwidget.provider.CalculatorActionCallback
import com.oneui.calculatorwidget.provider.CalculatorStateManager

/**
 * CalculatorWidget — Glance-based widget implementing One UI 8 / Material You design.
 *
 * Design highlights:
 *  - Bottom-heavy layout for one-handed reachability
 *  - High-radius "squircle" button shapes (32dp)
 *  - Dynamic Material You color slots mapped via GlanceTheme
 *  - Semi-transparent glassmorphism container
 *  - Samsung Sans / Inter font weight hierarchy
 */
class CalculatorWidget : GlanceAppWidget() {

    // Supports multiple responsive sizes
    override val sizeMode = SizeMode.Responsive(
        setOf(
            DpSize(180.dp, 180.dp), // 2x2 minimum
            DpSize(270.dp, 270.dp), // 3x3
            DpSize(360.dp, 360.dp), // 4x4 full
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val state = currentState<CalculatorState>()
            CalculatorWidgetContent(state = state)
        }
    }
}

// ─────────────────────────────────────────────
//  Root composable
// ─────────────────────────────────────────────
@Composable
fun CalculatorWidgetContent(state: CalculatorState) {
    val size = LocalSize.current
    val isCompact = size.width < 270.dp

    GlanceTheme {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ImageProvider(R.drawable.widget_background))
                .cornerRadius(32.dp)
                .padding(12.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = GlanceModifier.fillMaxSize(),
                verticalAlignment = Alignment.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ── Display ──────────────────────────────
                DisplayPanel(
                    expression = state.expression,
                    result = state.displayResult,
                    isCompact = isCompact
                )

                Spacer(modifier = GlanceModifier.height(8.dp))

                // ── Button Grid ──────────────────────────
                if (isCompact) {
                    CompactButtonGrid()
                } else {
                    FullButtonGrid()
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
//  Display panel
// ─────────────────────────────────────────────
@Composable
fun DisplayPanel(expression: String, result: String, isCompact: Boolean) {
    Column(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(ColorProvider(Color(0x1AFFFFFF)))
            .cornerRadius(20.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.End,
        verticalAlignment = Alignment.Bottom
    ) {
        // Secondary expression line
        if (expression.isNotEmpty() && !isCompact) {
            Text(
                text = expression,
                style = TextStyle(
                    color = ColorProvider(Color(0xB3FFFFFF)),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal
                ),
                maxLines = 1
            )
        }
        // Primary result / input
        Text(
            text = result.ifEmpty { "0" },
            style = TextStyle(
                color = ColorProvider(Color.White),
                fontSize = if (isCompact) 28.sp else 36.sp,
                fontWeight = FontWeight.Light
            ),
            maxLines = 1
        )
    }
}

// ─────────────────────────────────────────────
//  Full 4-row button grid (4x4 layout)
// ─────────────────────────────────────────────
@Composable
fun FullButtonGrid() {
    Column(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom
    ) {
        // Row 1: AC, ±, %, ÷
        ButtonRow(
            listOf(
                CalcButton("AC",  ButtonType.FUNCTION),
                CalcButton("+/-", ButtonType.FUNCTION),
                CalcButton("%",   ButtonType.FUNCTION),
                CalcButton("÷",   ButtonType.OPERATOR),
            )
        )
        Spacer(modifier = GlanceModifier.height(6.dp))

        // Row 2: 7, 8, 9, ×
        ButtonRow(
            listOf(
                CalcButton("7", ButtonType.NUMBER),
                CalcButton("8", ButtonType.NUMBER),
                CalcButton("9", ButtonType.NUMBER),
                CalcButton("×", ButtonType.OPERATOR),
            )
        )
        Spacer(modifier = GlanceModifier.height(6.dp))

        // Row 3: 4, 5, 6, −
        ButtonRow(
            listOf(
                CalcButton("4", ButtonType.NUMBER),
                CalcButton("5", ButtonType.NUMBER),
                CalcButton("6", ButtonType.NUMBER),
                CalcButton("−", ButtonType.OPERATOR),
            )
        )
        Spacer(modifier = GlanceModifier.height(6.dp))

        // Row 4: 1, 2, 3, +
        ButtonRow(
            listOf(
                CalcButton("1", ButtonType.NUMBER),
                CalcButton("2", ButtonType.NUMBER),
                CalcButton("3", ButtonType.NUMBER),
                CalcButton("+", ButtonType.OPERATOR),
            )
        )
        Spacer(modifier = GlanceModifier.height(6.dp))

        // Row 5: 0 (wide), ., =
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WideButton(label = "0")
            Spacer(modifier = GlanceModifier.width(6.dp))
            SingleButton(CalcButton(".", ButtonType.NUMBER))
            Spacer(modifier = GlanceModifier.width(6.dp))
            SingleButton(CalcButton("=", ButtonType.EQUALS))
        }
    }
}

// ─────────────────────────────────────────────
//  Compact 2x2 grid (essential buttons only)
// ─────────────────────────────────────────────
@Composable
fun CompactButtonGrid() {
    Column(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom
    ) {
        ButtonRow(listOf(
            CalcButton("AC", ButtonType.FUNCTION),
            CalcButton("÷",  ButtonType.OPERATOR),
        ))
        Spacer(modifier = GlanceModifier.height(5.dp))
        ButtonRow(listOf(
            CalcButton("7",  ButtonType.NUMBER),
            CalcButton("8",  ButtonType.NUMBER),
        ))
        Spacer(modifier = GlanceModifier.height(5.dp))
        ButtonRow(listOf(
            CalcButton("4",  ButtonType.NUMBER),
            CalcButton("5",  ButtonType.NUMBER),
        ))
        Spacer(modifier = GlanceModifier.height(5.dp))
        ButtonRow(listOf(
            CalcButton("1",  ButtonType.NUMBER),
            CalcButton("=",  ButtonType.EQUALS),
        ))
    }
}

// ─────────────────────────────────────────────
//  Button row helper
// ─────────────────────────────────────────────
@Composable
fun ButtonRow(buttons: List<CalcButton>) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        buttons.forEachIndexed { index, btn ->
            if (index > 0) Spacer(modifier = GlanceModifier.width(6.dp))
            SingleButton(btn)
        }
    }
}

// ─────────────────────────────────────────────
//  Individual button
// ─────────────────────────────────────────────
@Composable
fun SingleButton(button: CalcButton) {
    val bgColor = when (button.type) {
        ButtonType.OPERATOR -> Color(0xFF4A9EFF)   // One UI blue
        ButtonType.EQUALS   -> Color(0xFF2979FF)   // Deeper accent
        ButtonType.FUNCTION -> Color(0x40FFFFFF)   // Ghost / glass
        ButtonType.NUMBER   -> Color(0x26FFFFFF)   // Subtle glass
    }

    val textColor = when (button.type) {
        ButtonType.FUNCTION -> Color(0xCCFFFFFF)
        else                -> Color.White
    }

    val fontSize = when (button.type) {
        ButtonType.OPERATOR, ButtonType.EQUALS -> 22.sp
        else -> 20.sp
    }

    Box(
        modifier = GlanceModifier
            .defaultWeight()
            .height(52.dp)
            .background(ColorProvider(bgColor))
            .cornerRadius(26.dp)  // squircle feel
            .clickable(
                actionRunCallback<CalculatorActionCallback>(
                    parameters = actionParametersOf(
                        ButtonAction.KEY to button.label
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = button.label,
            style = TextStyle(
                color = ColorProvider(textColor),
                fontSize = fontSize,
                fontWeight = if (button.type == ButtonType.NUMBER)
                    FontWeight.Normal else FontWeight.Medium
            )
        )
    }
}

// Wide "0" button spanning roughly 2 columns
@Composable
fun WideButton(label: String) {
    Box(
        modifier = GlanceModifier
            .width(110.dp)
            .height(52.dp)
            .background(ColorProvider(Color(0x26FFFFFF)))
            .cornerRadius(26.dp)
            .clickable(
                actionRunCallback<CalculatorActionCallback>(
                    parameters = actionParametersOf(
                        ButtonAction.KEY to label
                    )
                )
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = label,
            style = TextStyle(
                color = ColorProvider(Color.White),
                fontSize = 20.sp,
                fontWeight = FontWeight.Normal
            ),
            modifier = GlanceModifier.padding(start = 22.dp)
        )
    }
}

// ─────────────────────────────────────────────
//  Data models
// ─────────────────────────────────────────────
enum class ButtonType { NUMBER, OPERATOR, FUNCTION, EQUALS }

data class CalcButton(val label: String, val type: ButtonType)

data class CalculatorState(
    val expression: String = "",
    val displayResult: String = "0",
    val firstOperand: Double? = null,
    val pendingOp: String? = null,
    val justEvaluated: Boolean = false
)
