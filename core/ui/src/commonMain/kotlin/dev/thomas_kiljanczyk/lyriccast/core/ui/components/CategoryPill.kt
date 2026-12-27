package dev.thomas_kiljanczyk.lyriccast.core.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.thomas_kiljanczyk.lyriccast.core.designsystem.color.ContrastTextColors

@Composable
fun CategoryPill(
    categoryName: String,
    categoryColor: Color?,
    modifier: Modifier = Modifier
) {
    val brightTextColor = ContrastTextColors.Bright
    val darkTextColor = ContrastTextColors.Dark

    val brightTextContrast = categoryColor?.let { contrast(brightTextColor, it) } ?: 0f
    val darkTextContrast = categoryColor?.let { contrast(darkTextColor, it) } ?: 0f

    val textColor = if (brightTextContrast > darkTextContrast) {
        brightTextColor
    } else {
        darkTextColor
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = categoryColor ?: Color.Unspecified
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Text(
            text = categoryName,
            modifier = Modifier.padding(6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** WCAG contrast ratio of two opaque colours. */
private fun contrast(first: Color, second: Color): Float {
    val a = first.luminance() + LUMINANCE_OFFSET
    val b = second.luminance() + LUMINANCE_OFFSET
    return maxOf(a, b) / minOf(a, b)
}

private const val LUMINANCE_OFFSET = 0.05f
