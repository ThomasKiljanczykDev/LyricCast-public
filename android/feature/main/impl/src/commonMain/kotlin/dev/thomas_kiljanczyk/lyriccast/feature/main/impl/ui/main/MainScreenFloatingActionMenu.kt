
package dev.thomas_kiljanczyk.lyriccast.feature.main.impl.ui.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import dev.thomas_kiljanczyk.lyriccast.core.ui.tutorial.TourAnchor
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.Res
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.main_activity_button_add
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.main_activity_button_add_setlist
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.main_activity_button_add_song
import dev.thomas_kiljanczyk.onboard.tour.LocalTourState
import dev.thomas_kiljanczyk.onboard.tour.tourAnchor
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MainScreenFloatingActionMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onAddSong: () -> Unit,
    onAddSetlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tourAnchors = LocalTourState.current?.currentStep?.anchors.orEmpty()
    val effectiveExpanded = expanded || tourAnchors.any { it in fabMenuAnchors }

    FloatingActionButtonMenu(
        // Anchored on the menu so the spotlight covers the toggle and its items.
        modifier = modifier.tourAnchor(TourAnchor.MAIN_FAB_MENU),
        expanded = effectiveExpanded,
        button = {
            ToggleFloatingActionButton(
                checked = effectiveExpanded,
                onCheckedChange = onExpandedChange,
                // Keeps the toggle ahead of the menu items in accessibility traversal order.
                modifier = Modifier
                    .semantics { traversalIndex = -1f }
                    .tourAnchor(TourAnchor.MAIN_FAB)
            ) {
                val icon by remember {
                    derivedStateOf {
                        if (checkedProgress > 0.5f) Icons.Rounded.Close else Icons.Rounded.Add
                    }
                }

                Icon(
                    painter = rememberVectorPainter(icon),
                    contentDescription = stringResource(Res.string.main_activity_button_add),
                    modifier = Modifier.animateIcon({ checkedProgress })
                )
            }
        }
    ) {
        FloatingActionButtonMenuItem(
            onClick = {
                onAddSetlist()
                onExpandedChange(false)
            },
            modifier = Modifier.tourAnchor(TourAnchor.MAIN_FAB_ADD_SETLIST),
            icon = { Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null) },
            text = { Text(stringResource(Res.string.main_activity_button_add_setlist)) }
        )

        FloatingActionButtonMenuItem(
            onClick = {
                onAddSong()
                onExpandedChange(false)
            },
            modifier = Modifier.tourAnchor(TourAnchor.MAIN_FAB_ADD_SONG),
            icon = { Icon(Icons.Rounded.MusicNote, contentDescription = null) },
            text = { Text(stringResource(Res.string.main_activity_button_add_song)) }
        )
    }
}

/** The tour holds the menu open while a step points at it or inside it. */
private val fabMenuAnchors = setOf(
    TourAnchor.MAIN_FAB,
    TourAnchor.MAIN_FAB_MENU,
    TourAnchor.MAIN_FAB_ADD_SONG,
    TourAnchor.MAIN_FAB_ADD_SETLIST
)
