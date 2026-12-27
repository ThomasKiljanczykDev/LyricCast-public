package dev.thomas_kiljanczyk.lyriccast.core.designsystem.color

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import dev.thomas_kiljanczyk.lyriccast.core.designsystem.theme.LocalUseDarkTheme
import dev.thomas_kiljanczyk.lyriccast.core.designsystem.theme.isDynamicColorSupported

/**
 * Text tones a caller picks between by contrast when drawing on a user-chosen colour, such as a
 * category pill.
 *
 * Follows [LocalUseDarkTheme], not the device configuration: the app's theme setting can override
 * the system one, and a resource qualifier would miss that. On Android 12+ the tones come from the
 * platform's neutral palette; `system_neutral1_*` is the public form of `material_dynamic_neutral*`
 * and needs no Material Components dependency.
 */
@Suppress("MagicNumber") // The literals are the colours themselves.
data object ContrastTextColors {
    val Dark: Color
        @Composable
        @ReadOnlyComposable
        get() = if (isDynamicColorSupported()) {
            neutralTone(NeutralTone.N900)
        } else {
            Color(0xFF191C1E)
        }

    val Bright: Color
        @Composable
        @ReadOnlyComposable
        get() = when {
            isDynamicColorSupported() && LocalUseDarkTheme.current ->
                neutralTone(NeutralTone.N100)

            isDynamicColorSupported() -> neutralTone(NeutralTone.N50)

            LocalUseDarkTheme.current -> Color(0xFFE1E3E5)

            else -> Color(0xFFF0F0F3)
        }
}

internal enum class NeutralTone { N50, N100, N900 }

/** A tone of the platform's neutral palette; only call where [isDynamicColorSupported]. */
@Composable
@ReadOnlyComposable
internal expect fun neutralTone(tone: NeutralTone): Color
