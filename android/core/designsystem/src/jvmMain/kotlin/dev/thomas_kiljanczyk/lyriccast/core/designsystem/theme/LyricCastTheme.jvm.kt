package dev.thomas_kiljanczyk.lyriccast.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

actual fun isDynamicColorSupported(): Boolean = false

@Composable
internal actual fun dynamicColorScheme(useDarkTheme: Boolean): ColorScheme? = null
