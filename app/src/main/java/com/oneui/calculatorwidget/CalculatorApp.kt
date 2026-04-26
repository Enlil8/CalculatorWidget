package com.oneui.calculatorwidget

import android.app.Application
import com.google.android.material.color.DynamicColors

/**
 * CalculatorApp — Application entry point.
 *
 * Calls [DynamicColors.applyToActivitiesIfAvailable] so every Activity
 * (including MainActivity) automatically receives Material You wallpaper-
 * extracted colors on Android 12+ Samsung / AOSP devices.
 *
 * The Glance widget side gets dynamic colors via GlanceTheme + the
 * [androidx.glance.material3] artifact which reads the same color roles.
 */
class CalculatorApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Apply Material You dynamic colors to all Activities automatically.
        // On non-S devices (API < 31) this is a no-op.
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}
