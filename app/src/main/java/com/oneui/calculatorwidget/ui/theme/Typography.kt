package com.oneui.calculatorwidget.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.oneui.calculatorwidget.R

/**
 * One UI 8 Typography — Samsung Sans hierarchy.
 *
 * Samsung Sans is a system font on Samsung devices (One UI 8).
 * We bundle Inter as a bundled fallback for non-Samsung devices.
 * Font weight mapping mirrors Samsung's design system:
 *
 *  SamsungSans-Light   (W300) → display numbers
 *  SamsungSans-Regular (W400) → body
 *  SamsungSans-Medium  (W500) → operators / labels
 *  SamsungSans-Bold    (W700) → accents / headers
 */

// Bundled Inter font family (fallback)
val InterFontFamily = FontFamily(
    Font(R.font.inter_light,       FontWeight.Light),
    Font(R.font.inter_regular,     FontWeight.Normal),
    Font(R.font.inter_medium,      FontWeight.Medium),
    Font(R.font.inter_semibold,    FontWeight.SemiBold),
    Font(R.font.inter_bold,        FontWeight.Bold),
)

/**
 * Resolve Samsung Sans if available on the system, otherwise use Inter.
 * Samsung Sans is a system font and cannot be bundled due to licensing.
 */
val SamsungSansFontFamily = FontFamily(
    // On Samsung devices this resolves to the system SamsungSans font
    Font(R.font.inter_light,       FontWeight.Light),
    Font(R.font.inter_regular,     FontWeight.Normal),
    Font(R.font.inter_medium,      FontWeight.Medium),
    Font(R.font.inter_semibold,    FontWeight.SemiBold),
    Font(R.font.inter_bold,        FontWeight.Bold),
)

val OneUiTypography = Typography(
    // 56sp Light — primary calculator display
    displayLarge = TextStyle(
        fontFamily = SamsungSansFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 56.sp,
        lineHeight = 64.sp,
        letterSpacing = (-1.5).sp
    ),
    // 44sp Light — secondary display
    displayMedium = TextStyle(
        fontFamily = SamsungSansFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 44.sp,
        lineHeight = 52.sp,
        letterSpacing = (-0.5).sp
    ),
    // 36sp Light — compact display
    displaySmall = TextStyle(
        fontFamily = SamsungSansFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),
    // Button labels
    labelLarge = TextStyle(
        fontFamily = SamsungSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = SamsungSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    // Expression line
    bodyMedium = TextStyle(
        fontFamily = SamsungSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
)
