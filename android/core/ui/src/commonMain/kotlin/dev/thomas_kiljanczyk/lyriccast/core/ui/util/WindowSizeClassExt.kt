package dev.thomas_kiljanczyk.lyriccast.core.ui.util

import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_MEDIUM_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND

/** The current window's [WindowSizeClass]. */
@Composable
expect fun currentWindowSizeClass(): WindowSizeClass

/**
 * Whether the window is at least the Expanded width breakpoint (840dp) wide, i.e. wide
 * enough to place primary content side-by-side (two-pane / horizontal layouts).
 *
 * Pure helper over [WindowSizeClass] so it stays unit-testable and can be combined with
 * other adaptive signals (height breakpoints, posture) at each call site, rather than
 * collapsing the full adaptive info into a single coarse boolean.
 */
fun WindowSizeClass.isWidthExpanded(): Boolean =
    isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND)

/**
 * Whether the window is shorter than the Medium height breakpoint (480dp), i.e. too short
 * to comfortably stack primary content vertically — e.g. a phone in landscape.
 *
 * Pure helper over [WindowSizeClass] so it stays unit-testable and can be combined with
 * other adaptive signals (width breakpoints, posture) at each call site, rather than
 * collapsing the full adaptive info into a single coarse boolean.
 */
fun WindowSizeClass.isHeightCompact(): Boolean =
    !isHeightAtLeastBreakpoint(HEIGHT_DP_MEDIUM_LOWER_BOUND)
