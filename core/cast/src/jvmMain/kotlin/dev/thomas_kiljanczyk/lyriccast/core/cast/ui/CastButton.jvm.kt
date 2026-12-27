package dev.thomas_kiljanczyk.lyriccast.core.cast.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

@Composable
actual fun CastButton(modifier: Modifier, size: Dp) {
    Box(modifier.size(size))
}
