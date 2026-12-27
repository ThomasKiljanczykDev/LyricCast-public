package dev.thomas_kiljanczyk.lyriccast.core.cast.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The Google Cast device picker button. */
@Composable
expect fun CastButton(modifier: Modifier = Modifier, size: Dp = 32.dp)
