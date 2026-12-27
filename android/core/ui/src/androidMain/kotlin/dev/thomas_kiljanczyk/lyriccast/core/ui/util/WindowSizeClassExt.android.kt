package dev.thomas_kiljanczyk.lyriccast.core.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowSizeClass.Companion.BREAKPOINTS_V1
import androidx.window.core.layout.computeWindowSizeClass

/**
 * The current window's [WindowSizeClass], derived from [LocalConfiguration].
 *
 * Prefer this over both `currentWindowAdaptiveInfo().windowSizeClass` AND
 * `LocalWindowInfo.current.containerSize`. `MainActivity` declares
 * `configChanges="orientation|screenSize"`, so the Activity is not recreated on rotation, and
 * under that setup both alternatives report the *pre-rotation* size while the configuration
 * change is in flight: `WindowMetricsCalculator` (used by `currentWindowAdaptiveInfo`) is
 * queried synchronously before the resize lands, and `LocalWindowInfo.containerSize` lags a
 * measure pass — both leave every adaptive layout one rotation behind (verified on device).
 * [LocalConfiguration]'s `screenWidthDp` / `screenHeightDp` come from the new `Configuration`
 * delivered the instant the change happens, so the size class tracks every rotation correctly.
 *
 * The `ConfigurationScreenWidthHeight` lint recommends `LocalWindowInfo.containerSize`, but
 * that is exactly the stale source under self-handled config changes — hence the suppression.
 */
@Suppress("ConfigurationScreenWidthHeight")
@Composable
actual fun currentWindowSizeClass(): WindowSizeClass {
    val configuration = LocalConfiguration.current
    return BREAKPOINTS_V1.computeWindowSizeClass(
        widthDp = configuration.screenWidthDp.toFloat(),
        heightDp = configuration.screenHeightDp.toFloat()
    )
}
