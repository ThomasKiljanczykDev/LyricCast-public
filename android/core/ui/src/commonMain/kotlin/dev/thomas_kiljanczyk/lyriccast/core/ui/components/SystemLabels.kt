package dev.thomas_kiljanczyk.lyriccast.core.ui.components

import androidx.compose.runtime.Composable

/** The platform's own "OK" label. */
@Composable
expect fun okLabel(): String

/** The platform's own "Cancel" label. */
@Composable
expect fun cancelLabel(): String
