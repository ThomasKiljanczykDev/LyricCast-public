package dev.thomas_kiljanczyk.lyriccast.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import dev.thomas_kiljanczyk.lyriccast.core.navigation.Navigator
import dev.thomas_kiljanczyk.lyriccast.feature.category.impl.navigation.CategoryManagerRoute
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.navigation.MainRoute
import dev.thomas_kiljanczyk.lyriccast.feature.session.impl.navigation.SessionClientRoute
import dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.navigation.SetlistControlsRoute
import dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.navigation.SetlistEditorRoute
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.navigation.SettingsRoute
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.navigation.SongControlsRoute
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.navigation.SongEditorRoute
import kotlin.uuid.Uuid

/** [initialStack] applies only when there is no saved back stack to restore. */
@Composable
fun rememberLyricCastAppState(initialStack: () -> List<NavKey>): LyricCastAppState {
    val elements = remember { initialStack() }
    val backStack = rememberNavBackStack(appSavedStateConfiguration, *elements.toTypedArray())
    return remember(backStack) { LyricCastAppState(Navigator(backStack)) }
}

@Stable
class LyricCastAppState(
    val navigator: Navigator,
) {
    fun navigateToSettings() {
        navigator.push(SettingsRoute)
    }

    fun navigateToSongEditor(songId: Uuid? = null) {
        navigator.push(SongEditorRoute(songId = songId?.toString()))
    }

    fun navigateToSetlistEditor(setlistId: Uuid? = null, presentation: List<Uuid>? = null) {
        navigator.push(
            SetlistEditorRoute(
                setlistId = setlistId?.toString(),
                presentation = presentation?.map { it.toString() }
            )
        )
    }

    fun navigateToCategoryManager() {
        navigator.push(CategoryManagerRoute)
    }

    fun navigateToSessionClient() {
        navigator.push(SessionClientRoute)
    }

    fun navigateToSongControls(songId: Uuid) {
        navigator.push(SongControlsRoute(songId = songId.toString()))
    }

    fun navigateToSetlistControls(setlistId: Uuid) {
        navigator.push(SetlistControlsRoute(setlistId = setlistId.toString()))
    }

    fun returnToMain() {
        navigator.replaceAll(listOf(MainRoute))
    }
}
