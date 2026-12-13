package dev.thomas_kiljanczyk.lyriccast.tutorial

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import dev.thomas_kiljanczyk.lyriccast.R
import dev.thomas_kiljanczyk.lyriccast.core.ui.tutorial.TourAnchor
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.navigation.MainRoute
import dev.thomas_kiljanczyk.lyriccast.navigation.LyricCastAppState
import dev.thomas_kiljanczyk.onboard.tour.TourCardPosition
import dev.thomas_kiljanczyk.onboard.tour.TourStep

/**
 * The guided tour: Main → song editor → setlist editor → Settings. Lives in `:app` because it
 * is the only layer that sees every feature; every step targets chrome that exists on a fresh
 * install, so none of it depends on the user already having songs.
 *
 * Overflow menu items sit in a popup above the overlay, so their steps set `anchorInPopup`.
 * Steps inside a menu pin the card to the edge the menu grows away from.
 */
@Composable
fun rememberTourSteps(appState: LyricCastAppState): List<TourStep> =
    remember(appState) {
        // Return to Main first, so the tour never stacks two editors.
        // Nothing has been typed, so nothing is lost.
        val toMain: () -> Unit = {
            appState.navController.popBackStack(MainRoute, inclusive = false)
        }

        listOf(
            TourStep(
                key = "main_tabs",
                anchor = TourAnchor.MAIN_TABS,
                onEnter = toMain,
                title = { Text(stringResource(R.string.tour_main_tabs_title)) },
                body = { Text(stringResource(R.string.tour_main_tabs_body)) }
            ),
            TourStep(
                key = "main_fab",
                anchor = TourAnchor.MAIN_FAB_MENU,
                cardPosition = TourCardPosition.Top,
                title = { Text(stringResource(R.string.tour_main_fab_title)) },
                body = { Text(stringResource(R.string.tour_main_fab_body)) }
            ),
            TourStep(
                key = "main_overflow",
                anchor = TourAnchor.MAIN_OVERFLOW,
                cardPosition = TourCardPosition.Bottom,
                title = { Text(stringResource(R.string.tour_main_overflow_title)) },
                body = { Text(stringResource(R.string.tour_main_overflow_body)) }
            ),
            TourStep(
                key = "main_categories",
                anchor = TourAnchor.MAIN_MENU_CATEGORIES,
                anchorInPopup = true,
                cardPosition = TourCardPosition.Bottom,
                title = { Text(stringResource(R.string.tour_main_categories_title)) },
                body = { Text(stringResource(R.string.tour_main_categories_body)) }
            ),
            TourStep(
                key = "main_settings",
                anchor = TourAnchor.MAIN_MENU_SETTINGS,
                anchorInPopup = true,
                cardPosition = TourCardPosition.Bottom,
                title = { Text(stringResource(R.string.tour_main_settings_title)) },
                body = { Text(stringResource(R.string.tour_main_settings_body)) }
            ),
            TourStep(
                key = "main_cast",
                anchor = TourAnchor.MAIN_CAST_BUTTON,
                // The Cast button hides until a receiver is discovered,
                // common indoors on first run,
                // and casting is too central to silently drop.
                keepWhenAnchorMissing = true,
                title = { Text(stringResource(R.string.tour_main_cast_title)) },
                body = { Text(stringResource(R.string.tour_main_cast_body)) }
            ),
            TourStep(
                key = "main_sessions",
                anchor = TourAnchor.MAIN_SESSION_BUTTON,
                title = { Text(stringResource(R.string.tour_main_sessions_title)) },
                body = { Text(stringResource(R.string.tour_main_sessions_body)) }
            ),

            TourStep(
                key = "song_editor_title",
                anchor = TourAnchor.SONG_EDITOR_TITLE,
                onEnter = { appState.navigateToSongEditor(null) },
                title = { Text(stringResource(R.string.tour_song_editor_title_title)) },
                body = { Text(stringResource(R.string.tour_song_editor_title_body)) }
            ),
            TourStep(
                key = "song_editor_structure",
                anchor = TourAnchor.SONG_EDITOR_STRUCTURE,
                title = { Text(stringResource(R.string.tour_song_editor_structure_title)) },
                body = { Text(stringResource(R.string.tour_song_editor_structure_body)) }
            ),
            TourStep(
                key = "song_editor_save",
                anchor = TourAnchor.SONG_EDITOR_SAVE,
                title = { Text(stringResource(R.string.tour_song_editor_save_title)) },
                body = { Text(stringResource(R.string.tour_song_editor_save_body)) }
            ),

            TourStep(
                key = "setlist_editor_name",
                anchor = TourAnchor.SETLIST_EDITOR_NAME,
                onEnter = {
                    toMain()
                    appState.navigateToSetlistEditor(null, null)
                },
                title = { Text(stringResource(R.string.tour_setlist_editor_name_title)) },
                body = { Text(stringResource(R.string.tour_setlist_editor_name_body)) }
            ),
            TourStep(
                key = "setlist_editor_picker",
                anchor = TourAnchor.SETLIST_EDITOR_SONG_PICKER,
                // Empty on a fresh install,
                // but the explanation of ordering still matters.
                keepWhenAnchorMissing = true,
                title = { Text(stringResource(R.string.tour_setlist_editor_picker_title)) },
                body = { Text(stringResource(R.string.tour_setlist_editor_picker_body)) }
            ),

            TourStep(
                key = "settings_appearance",
                anchor = TourAnchor.SETTINGS_APPEARANCE,
                onEnter = {
                    toMain()
                    appState.navigateToSettings()
                },
                title = { Text(stringResource(R.string.tour_settings_appearance_title)) },
                body = { Text(stringResource(R.string.tour_settings_appearance_body)) }
            ),
            TourStep(
                key = "settings_blank",
                anchor = TourAnchor.SETTINGS_BLANK_ON_START,
                title = { Text(stringResource(R.string.tour_settings_blank_title)) },
                body = { Text(stringResource(R.string.tour_settings_blank_body)) }
            ),
            TourStep(
                key = "settings_feedback",
                anchor = TourAnchor.SETTINGS_FEEDBACK,
                title = { Text(stringResource(R.string.tour_settings_feedback_title)) },
                body = { Text(stringResource(R.string.tour_settings_feedback_body)) }
            ),
            TourStep(
                key = "settings_donate",
                anchor = TourAnchor.SETTINGS_DONATE,
                title = { Text(stringResource(R.string.tour_settings_donate_title)) },
                body = { Text(stringResource(R.string.tour_settings_donate_body)) }
            )
        )
    }
