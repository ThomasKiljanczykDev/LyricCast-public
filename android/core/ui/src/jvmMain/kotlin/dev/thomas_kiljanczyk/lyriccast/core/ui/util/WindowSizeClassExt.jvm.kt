package dev.thomas_kiljanczyk.lyriccast.core.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowSizeClass.Companion.BREAKPOINTS_V1
import androidx.window.core.layout.computeWindowSizeClass

@Composable
actual fun currentWindowSizeClass(): WindowSizeClass {
    val size = LocalWindowInfo.current.containerSize
    return with(LocalDensity.current) {
        BREAKPOINTS_V1.computeWindowSizeClass(widthDp = size.width.toDp().value, heightDp = size.height.toDp().value)
    }
}
