package com.oneui.calculatorwidget.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oneui.calculatorwidget.logic.CalculatorEngine
import com.oneui.calculatorwidget.ui.theme.CalculatorTheme

/**
 * MainActivity — full-screen One UI 8 calculator.
 *
 * Serves as both the standalone app AND the "open in app" target
 * when the user taps the widget display area.
 *
 * Android 16 specifics:
 *  - enableEdgeToEdge() activates true edge-to-edge rendering
 *  - WindowCompat handles system bar color negotiation
 *  - Bottom padding accounts for navigation gesture bar
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // Android 16 full edge-to-edge
        setContent {
            CalculatorTheme {
                CalculatorScreen()
            }
        }
    }
}

// ─────────────────────────────────────────────
//  Screen root
// ─────────────────────────────────────────────
@Composable
fun CalculatorScreen() {
    val engine = remember { CalculatorEngine() }
    val state by engine.state.collectAsState()

    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colorScheme.surface,
                        colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        colorScheme.surface
                    )
                )
            )
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            // ── Spacer for header breathing room ──
            Spacer(modifier = Modifier.weight(1f))

            // ── Display ───────────────────────────
            DisplaySection(
                expression = state.expression,
                result = state.displayResult
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── Button grid ───────────────────────
            ButtonGrid(
                onInput = { engine.process(it) }
            )

            // ── Nav bar spacing ───────────────────
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ─────────────────────────────────────────────
//  Display section
// ─────────────────────────────────────────────
@Composable
fun DisplaySection(expression: String, result: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f)
            )
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.End
    ) {
        // Secondary expression
        AnimatedVisibility(
            visible = expression.isNotEmpty(),
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            Text(
                text = expression,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Primary result
        val displayText = result.ifEmpty { "0" }
        val fontSize = when {
            displayText.length > 10 -> 34.sp
            displayText.length > 7  -> 44.sp
            else                    -> 56.sp
        }

        AnimatedContent(
            targetState = displayText,
            transitionSpec = {
                slideInVertically { -it } + fadeIn() togetherWith
                slideOutVertically { it } + fadeOut()
            }
        ) { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = fontSize,
                    fontWeight = FontWeight.Light
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ─────────────────────────────────────────────
//  Full button grid
// ─────────────────────────────────────────────
@Composable
fun ButtonGrid(onInput: (String) -> Unit) {
    val rows = listOf(
        listOf("AC", "+/-", "%", "÷"),
        listOf("7",  "8",   "9",  "×"),
        listOf("4",  "5",   "6",  "−"),
        listOf("1",  "2",   "3",  "+"),
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { label ->
                    CalcButton(
                        label = label,
                        modifier = Modifier.weight(1f),
                        onInput = onInput
                    )
                }
            }
        }

        // Bottom row: 0 (wide), ., =
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CalcButton(
                label = "0",
                modifier = Modifier.weight(2f),
                isWide = true,
                onInput = onInput
            )
            CalcButton(
                label = ".",
                modifier = Modifier.weight(1f),
                onInput = onInput
            )
            CalcButton(
                label = "=",
                modifier = Modifier.weight(1f),
                onInput = onInput
            )
        }
    }
}

// ─────────────────────────────────────────────
//  Individual calculator button
// ─────────────────────────────────────────────
@Composable
fun CalcButton(
    label: String,
    modifier: Modifier = Modifier,
    isWide: Boolean = false,
    onInput: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "buttonScale"
    )

    val colorScheme = MaterialTheme.colorScheme

    val (bgColor, textColor) = when (label) {
        "=", "+" , "−", "×", "÷" -> {
            Pair(colorScheme.primary, colorScheme.onPrimary)
        }
        "AC", "+/-", "%" -> {
            Pair(
                colorScheme.secondaryContainer,
                colorScheme.onSecondaryContainer
            )
        }
        else -> {
            Pair(
                colorScheme.surfaceContainerHighest,
                colorScheme.onSurface
            )
        }
    }

    val fontWeight = when (label) {
        in listOf("=", "+", "−", "×", "÷") -> FontWeight.SemiBold
        in listOf("AC", "+/-", "%")         -> FontWeight.Medium
        else                                -> FontWeight.Normal
    }

    val shape = if (isWide) {
        RoundedCornerShape(50.dp)
    } else {
        CircleShape
    }

    Box(
        modifier = modifier
            .height(72.dp)
            .scale(scale)
            .clip(shape)
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onInput(label)
                }
            ),
        contentAlignment = if (isWide) Alignment.CenterStart else Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 24.sp,
            fontWeight = fontWeight,
            modifier = if (isWide) Modifier.padding(start = 28.dp) else Modifier
        )
    }
}
