package dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.thomas_kiljanczyk.lyriccast.common.extensions.toUuidOrNull
import dev.thomas_kiljanczyk.lyriccast.core.navigation.uriDeepLink
import dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.ui.setlist_controls.SetlistControlsScreen
import dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.ui.setlist_editor.SetlistEditorScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
data class SetlistEditorRoute(
    val setlistId: String? = null,
    val presentation: List<String>? = null
) : NavKey

@Serializable
data class SetlistControlsRoute(val setlistId: String) : NavKey

object SetlistDeepLinks {
    private const val SCHEME = "lyriccast"
    private const val HOST = "app"

    const val EDITOR_PATTERN = "$SCHEME://$HOST/setlist/editor?setlistId={setlistId}"
    const val CONTROLS_PATTERN = "$SCHEME://$HOST/setlist/controls/{setlistId}"
}

val setlistDeepLinks = listOf(
    uriDeepLink<SetlistEditorRoute>(SetlistDeepLinks.EDITOR_PATTERN),
    uriDeepLink<SetlistControlsRoute>(SetlistDeepLinks.CONTROLS_PATTERN)
)

val setlistNavKeys = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(SetlistEditorRoute::class, SetlistEditorRoute.serializer())
        subclass(SetlistControlsRoute::class, SetlistControlsRoute.serializer())
    }
}

fun EntryProviderScope<NavKey>.setlistEditorEntry(
    onNavigateBack: () -> Unit,
) {
    entry<SetlistEditorRoute> { route ->
        val setlistId = route.setlistId?.toUuidOrNull()
        val presentation = route.presentation?.mapNotNull { it.toUuidOrNull() }

        SetlistEditorScreen(
            setlistId = setlistId,
            presentation = presentation,
            onNavigateBack = onNavigateBack,
        )
    }
}

fun EntryProviderScope<NavKey>.setlistControlsEntry(
    onNavigateUp: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onInvalidSetlistId: () -> Unit,
) {
    entry<SetlistControlsRoute> { route ->
        // Deep links can carry any string.
        val setlistId = route.setlistId.toUuidOrNull()
        if (setlistId == null) {
            LaunchedEffect(Unit) { onInvalidSetlistId() }
            return@entry
        }

        SetlistControlsScreen(
            setlistId = setlistId,
            onNavigateUp = onNavigateUp,
            onNavigateToSettings = onNavigateToSettings,
        )
    }
}
