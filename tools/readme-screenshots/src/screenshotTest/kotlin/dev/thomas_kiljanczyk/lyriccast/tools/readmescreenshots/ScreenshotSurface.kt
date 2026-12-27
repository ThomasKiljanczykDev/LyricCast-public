package dev.thomas_kiljanczyk.lyriccast.tools.readmescreenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.WindowInsets
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.WindowInsetsCompat

private val GestureNavHeight = 24.dp
private val GestureHandleWidth = 108.dp
private val GestureHandleHeight = 4.dp
private const val GESTURE_HANDLE_ALPHA = 0.6f

/** Layoutlib dispatches no window insets, so this injects a gesture navigation bar and draws its handle. */
@Composable
fun ScreenshotSurface(content: @Composable () -> Unit) {
    val navigationBarHeightPx = with(LocalDensity.current) { GestureNavHeight.roundToPx() }
    val insets = WindowInsetsCompat.Builder()
        .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, navigationBarHeightPx))
        .build()

    DeviceConfigurationOverride(DeviceConfigurationOverride.WindowInsets(insets)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.fillMaxSize()) {
                content()
                GestureHandle(Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

@Composable
private fun GestureHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(bottom = (GestureNavHeight - GestureHandleHeight) / 2)
            .size(width = GestureHandleWidth, height = GestureHandleHeight)
            .background(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = GESTURE_HANDLE_ALPHA),
                shape = CircleShape
            )
    )
}
