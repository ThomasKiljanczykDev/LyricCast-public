package dev.thomas_kiljanczyk.lyriccast.core.designsystem.color

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource

// Callers check isDynamicColorSupported(), which lint cannot see across the expect declaration.
@SuppressLint("NewApi")
@Composable
@ReadOnlyComposable
internal actual fun neutralTone(tone: NeutralTone): Color = colorResource(
    when (tone) {
        NeutralTone.N50 -> android.R.color.system_neutral1_50
        NeutralTone.N100 -> android.R.color.system_neutral1_100
        NeutralTone.N900 -> android.R.color.system_neutral1_900
    }
)
