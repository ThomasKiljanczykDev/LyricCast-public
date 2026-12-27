package dev.thomas_kiljanczyk.lyriccast.feature.song.impl.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.thomas_kiljanczyk.lyriccast.common.extensions.toUuidOrNull
import dev.thomas_kiljanczyk.lyriccast.core.navigation.uriDeepLink
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.ui.song_controls.SongControlsScreen
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.ui.song_editor.SongEditorScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
data class SongEditorRoute(val songId: String? = null) : NavKey

@Serializable
data class SongControlsRoute(val songId: String) : NavKey

object SongDeepLinks {
    const val SCHEME = "lyriccast"
    const val HOST = "app"

    const val SONG_EDITOR_PATTERN = "$SCHEME://$HOST/song/editor?songId={songId}"
    const val SONG_CONTROLS_PATTERN = "$SCHEME://$HOST/song/controls/{songId}"
}

val songDeepLinks = listOf(
    uriDeepLink<SongEditorRoute>(SongDeepLinks.SONG_EDITOR_PATTERN),
    uriDeepLink<SongControlsRoute>(SongDeepLinks.SONG_CONTROLS_PATTERN)
)

val songNavKeys = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(SongEditorRoute::class, SongEditorRoute.serializer())
        subclass(SongControlsRoute::class, SongControlsRoute.serializer())
    }
}

fun EntryProviderScope<NavKey>.songEditorEntry(
    onNavigateUp: () -> Unit,
) {
    entry<SongEditorRoute> { route ->
        val songId = route.songId?.toUuidOrNull()

        SongEditorScreen(
            songId = songId,
            onNavigateUp = onNavigateUp,
        )
    }
}

fun EntryProviderScope<NavKey>.songControlsEntry(
    onNavigateUp: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onInvalidSongId: () -> Unit,
) {
    entry<SongControlsRoute> { route ->
        // Deep links can carry any string.
        val songId = route.songId.toUuidOrNull()
        if (songId == null) {
            LaunchedEffect(Unit) { onInvalidSongId() }
            return@entry
        }

        SongControlsScreen(
            songId = songId,
            onNavigateUp = onNavigateUp,
            onNavigateToSettings = onNavigateToSettings,
        )
    }
}
