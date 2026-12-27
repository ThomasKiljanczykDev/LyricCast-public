package dev.thomas_kiljanczyk.lyriccast.core.model

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource as ComposeStringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

sealed class UiText {
    data class DynamicString(val value: String) : UiText()

    class StringResource(val res: ComposeStringResource, vararg val args: Any) : UiText()

    @Composable
    fun asString(): String = when (this) {
        is DynamicString -> value
        is StringResource -> stringResource(res, *args)
    }
}

/** Resolves outside composition. */
suspend fun UiText.resolve(): String = when (this) {
    is UiText.DynamicString -> value
    is UiText.StringResource -> getString(res, *args)
}
