package dev.thomas_kiljanczyk.lyriccast.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import dev.thomas_kiljanczyk.lyriccast.core.designsystem.theme.LyricCastTheme
import dev.thomas_kiljanczyk.lyriccast.core.ui.resources.Res
import dev.thomas_kiljanczyk.lyriccast.core.ui.resources.field_error
import org.jetbrains.compose.resources.stringResource

@Composable
fun LyricCastTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    containerModifier: Modifier = Modifier,
    colors: TextFieldColors = TextFieldDefaults.colors(),
    errorText: String? = null,
    maxLength: Int? = null,
    singleLine: Boolean = false,
    textAllCaps: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val hasError = errorText != null

    Column(modifier = containerModifier) {
        TextField(
            value = value,
            onValueChange = {
                onValueChange(if (textAllCaps) it.uppercase() else it)
            },
            colors = colors,
            label = if (label != null) {
                { Text(text = label, modifier = Modifier.fillMaxWidth()) }
            } else null,
            placeholder = if (placeholder != null) {
                { Text(text = placeholder, modifier = Modifier.fillMaxWidth()) }
            } else null,
            trailingIcon = {
                if (hasError) {
                    Icon(
                        imageVector = Icons.Rounded.Error,
                        contentDescription = stringResource(Res.string.field_error),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            isError = errorText != null,
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            modifier = modifier.fillMaxWidth()
        )
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        ) {
            if (hasError) {
                Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
            if (maxLength != null) {
                Text(
                    text = "${value.length} / $maxLength",
                    color = if (hasError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PreviewLyricCastTextField_Default() {
    LyricCastTheme {
        Surface {
            LyricCastTextField(
                value = "",
                onValueChange = {},
                label = "Label"
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun PreviewLyricCastTextField_Error() {
    LyricCastTheme {
        Surface {
            LyricCastTextField(
                value = "Invalid input",
                onValueChange = {},
                label = "Label",
                errorText = "Error message",
                maxLength = 20
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun PreviewLyricCastTextField_MaxLength() {
    LyricCastTheme {
        Surface {
            LyricCastTextField(
                value = "12345 67890",
                onValueChange = {},
                label = "Label",
                maxLength = 20
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun PreviewLyricCastTextField_Multiline() {
    LyricCastTheme {
        Surface {
            LyricCastTextField(
                value = "Line 1\nLine 2",
                onValueChange = {},
                label = "Multiline Label"
            )
        }
    }
}
