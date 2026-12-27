package dev.thomas_kiljanczyk.lyriccast.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

@Composable
actual fun okLabel(): String = stringResource(android.R.string.ok)

@Composable
actual fun cancelLabel(): String = stringResource(android.R.string.cancel)
