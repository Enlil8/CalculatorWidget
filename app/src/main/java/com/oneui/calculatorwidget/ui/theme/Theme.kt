package com.oneui.calculatorwidget.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * CalculatorTheme — Material You dynamic theming.
 *
 * On Android 12+ (S+), colors are extracted from the user's wallpaper
 * via [dynamicDarkColorScheme] / [dynamicLightColorScheme].
 * On older APIs, we fall back to the One UI-inspired static palette below.
 *
 * One UI 8 palette reference:
 *  - Primary blue    : #4A9EFF (Samsung Blue)
 *  - Accent deep     : #2979FF
 *  - Surface         : #0D0D0D (dark) / #F5F5F5 (light)
 *  - Function keys   : semi-transparent white/dark overlays
 */

// ── Static fallback palette ──────────────────────────────
private val OneUiDarkColors = darkColorScheme(
    primary               = Color(0xFF4A9EFF),
    onPrimary             = Color(0xFFFFFFFF),
    primaryContainer      = Color(0xFF1A3D6B),
    onPrimaryContainer    = Color(0xFFD0E8FF),

    secondary             = Color(0xFF547DB8),
    onSecondary           = Color(0xFFFFFFFF),
    secondaryContainer    = Color(0xFF2A2A2A),
    onSecondaryContainer  = Color(0xCCFFFFFF),

    surface               = Color(0xFF0D0D0D),
    surfaceVariant        = Color(0xFF1C1C1E),
    surfaceContainerHigh  = Color(0xFF1E1E1E),
    surfaceContainerHighest = Color(0xFF2C2C2E),
    onSurface             = Color(0xFFFFFFFF),
    onSurfaceVariant      = Color(0x99FFFFFF),

    background            = Color(0xFF0D0D0D),
    onBackground          = Color(0xFFFFFFFF),
)

private val OneUiLightColors = lightColorScheme(
    primary               = Color(0xFF2979FF),
    onPrimary             = Color(0xFFFFFFFF),
    primaryContainer      = Color(0xFFD0E8FF),
    onPrimaryContainer    = Color(0xFF001D4A),

    secondary             = Color(0xFF547DB8),
    onSecondary           = Color(0xFFFFFFFF),
    secondaryContainer    = Color(0xFFE8E8EA),
    onSecondaryContainer  = Color(0xFF1C1C1E),

    surface               = Color(0xFFF5F5F7),
    surfaceVariant        = Color(0xFFE5E5EA),
    surfaceContainerHigh  = Color(0xFFEEEEF0),
    surfaceContainerHighest = Color(0xFFD8D8DC),
    onSurface             = Color(0xFF1C1C1E),
    onSurfaceVariant      = Color(0x99000000),

    background            = Color(0xFFF5F5F7),
    onBackground          = Color(0xFF1C1C1E),
)

@Composable
fun CalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // Material You dynamic colors (Android 12+)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else           dynamicLightColorScheme(context)
        }
        // One UI 8 static fallback
        darkTheme -> OneUiDarkColors
        else      -> OneUiLightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = OneUiTypography,
        content     = content
    )
}
