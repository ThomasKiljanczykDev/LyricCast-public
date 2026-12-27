
package dev.thomas_kiljanczyk.lyriccast.feature.main.impl.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PresentToAll
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import dev.thomas_kiljanczyk.lyriccast.core.cast.ui.CastButton
import dev.thomas_kiljanczyk.lyriccast.core.ui.testing.TestTags
import dev.thomas_kiljanczyk.lyriccast.core.ui.tutorial.TourAnchor
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.Res
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.app_name
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.close
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.delete
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.dialog_fragment_start_session_title
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.edit
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.main_activity_action_menu_export_selected
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.main_activity_button_add_setlist
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.main_activity_menu_export
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.main_activity_menu_import
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.more_options
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.settings_title
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.resources.title_category_manager
import dev.thomas_kiljanczyk.onboard.tour.LocalTourState
import dev.thomas_kiljanczyk.onboard.tour.tourAnchor
import dev.thomas_kiljanczyk.onboard.tour.tourSpotlight
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenTopBar(
    onNavigateToCategoryManager: () -> Unit,
    onImport: () -> Unit,
    onExport: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onStartSession: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val tourAnchors = LocalTourState.current?.currentStep?.anchors.orEmpty()
    val menuForcedOpenByTour = tourAnchors.any { it in overflowMenuAnchors }
    val tourSpotlightColor = MaterialTheme.colorScheme.secondaryContainer

    // The menu draws in its own window above the tour overlay,
    // so the overlay cannot swallow taps on its items.
    // The initial pass runs outside-in,
    // beating the item's own clickable.
    val tourGuard = if (menuForcedOpenByTour) {
        Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                }
            }
        }
    } else {
        Modifier
    }

    TopAppBar(
        title = { Text(stringResource(Res.string.app_name)) },
        actions = {
            Box(Modifier.tourAnchor(TourAnchor.MAIN_SESSION_BUTTON)) {
                IconButton(onClick = onStartSession) {
                    Icon(
                        Icons.Rounded.PresentToAll,
                        contentDescription = stringResource(
                            Res.string.dialog_fragment_start_session_title
                        )
                    )
                }
            }

            Box(Modifier.tourAnchor(TourAnchor.MAIN_CAST_BUTTON)) {
                CastButton(size = 48.dp)
            }

            Box {
                IconButton(
                    onClick = { showMenu = true },
                    modifier = Modifier
                        .testTag(TestTags.MAIN_MENU_BUTTON)
                        .tourAnchor(TourAnchor.MAIN_OVERFLOW)
                ) {
                    Icon(
                        Icons.Rounded.MoreVert,
                        contentDescription = stringResource(Res.string.more_options)
                    )
                }

                DropdownMenu(
                    expanded = showMenu || menuForcedOpenByTour,
                    onDismissRequest = { showMenu = false },
                    properties = PopupProperties(
                        focusable = !menuForcedOpenByTour,
                        dismissOnClickOutside = !menuForcedOpenByTour
                    )
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.settings_title)) },
                        onClick = {
                            showMenu = false
                            onNavigateToSettings()
                        },
                        modifier = Modifier
                            .tourAnchor(TourAnchor.MAIN_MENU_SETTINGS)
                            .tourSpotlight(TourAnchor.MAIN_MENU_SETTINGS, tourSpotlightColor)
                            .then(tourGuard),
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Settings,
                                contentDescription = null
                            )
                        }
                    )

                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.title_category_manager)) },
                        onClick = {
                            showMenu = false
                            onNavigateToCategoryManager()
                        },
                        modifier = Modifier
                            .testTag(TestTags.MAIN_MENU_MANAGE_CATEGORIES)
                            .tourAnchor(TourAnchor.MAIN_MENU_CATEGORIES)
                            .tourSpotlight(TourAnchor.MAIN_MENU_CATEGORIES, tourSpotlightColor)
                            .then(tourGuard),
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Category,
                                contentDescription = null
                            )
                        }
                    )

                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.main_activity_menu_import)) },
                        onClick = {
                            showMenu = false
                            onImport()
                        },
                        modifier = Modifier
                            .tourAnchor(TourAnchor.MAIN_MENU_IMPORT)
                            .tourSpotlight(TourAnchor.MAIN_MENU_IMPORT, tourSpotlightColor)
                            .then(tourGuard),
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.ImportExport,
                                contentDescription = null
                            )
                        }
                    )

                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.main_activity_menu_export)) },
                        onClick = {
                            showMenu = false
                            onExport()
                        },
                        modifier = Modifier
                            .tourAnchor(TourAnchor.MAIN_MENU_EXPORT)
                            .tourSpotlight(TourAnchor.MAIN_MENU_EXPORT, tourSpotlightColor)
                            .then(tourGuard),
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.UploadFile,
                                contentDescription = null
                            )
                        }
                    )
                }
            }
        })
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SongsActionModeTopBar(
    selectedCount: Int,
    onExitSelectionMode: () -> Unit,
    onEditSong: () -> Unit,
    onAddToSetlist: () -> Unit,
    onExportSongs: () -> Unit,
    onDeleteSongs: () -> Unit
) {
    TopAppBar(
        title = { },
        navigationIcon = {
            IconButton(onClick = onExitSelectionMode) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = stringResource(Res.string.close)
                )
            }
        },
        actions = {
            AnimatedVisibility(
                visible = selectedCount == 1,
                enter = fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec())
            ) {
                IconButton(onClick = onEditSong) {
                    Icon(
                        Icons.Rounded.Edit,
                        contentDescription = stringResource(Res.string.edit)
                    )
                }
            }

            IconButton(onClick = onAddToSetlist) {
                Icon(
                    Icons.AutoMirrored.Rounded.PlaylistAdd,
                    contentDescription = stringResource(Res.string.main_activity_button_add_setlist)
                )
            }

            IconButton(onClick = onExportSongs) {
                Icon(
                    Icons.Rounded.UploadFile,
                    contentDescription = stringResource(Res.string.main_activity_action_menu_export_selected)
                )
            }

            IconButton(onClick = onDeleteSongs) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = stringResource(Res.string.delete)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SetlistsActionModeTopBar(
    selectedCount: Int,
    onExitSelectionMode: () -> Unit,
    onEditSetlist: () -> Unit,
    onExportSetlists: () -> Unit,
    onDeleteSetlists: () -> Unit
) {
    TopAppBar(
        title = { },
        navigationIcon = {
            IconButton(onClick = onExitSelectionMode) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = stringResource(Res.string.close)
                )
            }
        },
        actions = {
            AnimatedVisibility(
                visible = selectedCount == 1,
                enter = fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec())
            ) {
                IconButton(onClick = onEditSetlist) {
                    Icon(
                        Icons.Rounded.Edit,
                        contentDescription = stringResource(Res.string.edit)
                    )
                }
            }

            IconButton(onClick = onExportSetlists) {
                Icon(
                    Icons.Rounded.UploadFile,
                    contentDescription = stringResource(Res.string.main_activity_action_menu_export_selected)
                )
            }

            IconButton(onClick = onDeleteSetlists) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = stringResource(Res.string.delete)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    )
}

/** The tour holds the menu open while a step points at it or inside it. */
private val overflowMenuAnchors = setOf(
    TourAnchor.MAIN_OVERFLOW,
    TourAnchor.MAIN_MENU_IMPORT,
    TourAnchor.MAIN_MENU_EXPORT,
    TourAnchor.MAIN_MENU_CATEGORIES,
    TourAnchor.MAIN_MENU_SOFT_DELETE,
    TourAnchor.MAIN_MENU_SETTINGS
)
