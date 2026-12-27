package dev.thomas_kiljanczyk.lyriccast.feature.main.impl.navigation

import androidx.activity.ComponentActivity
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.thomas_kiljanczyk.lyriccast.core.navigation.uriDeepLink
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.ui.main.MainScreen
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
data object MainRoute : NavKey

object MainDeepLinks {
    const val SCHEME = "lyriccast"
    const val HOST = "app"
    const val MAIN_PATTERN = "$SCHEME://$HOST/main"
}

val mainDeepLinks = listOf(uriDeepLink<MainRoute>(MainDeepLinks.MAIN_PATTERN))

val mainNavKeys = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(MainRoute::class, MainRoute.serializer())
    }
}

fun EntryProviderScope<NavKey>.mainEntry(
    activity: ComponentActivity,
    onNavigateToSettings: () -> Unit,
    onNavigateToSongEditor: (Uuid?) -> Unit,
    onNavigateToSetlistEditor: (Uuid?, List<Uuid>?) -> Unit,
    onNavigateToCategoryManager: () -> Unit,
    onNavigateToSessionClient: () -> Unit,
    onNavigateToSongControls: (Uuid) -> Unit,
    onNavigateToSetlistControls: (Uuid) -> Unit,
    onStartSessionServer: () -> Unit = {},
) {
    entry<MainRoute> {
        MainScreen(
            activity = activity,
            onNavigateToSettings = onNavigateToSettings,
            onNavigateToSongEditor = onNavigateToSongEditor,
            onNavigateToSetlistEditor = onNavigateToSetlistEditor,
            onNavigateToCategoryManager = onNavigateToCategoryManager,
            onNavigateToSessionClient = onNavigateToSessionClient,
            onNavigateToSongControls = onNavigateToSongControls,
            onNavigateToSetlistControls = onNavigateToSetlistControls,
            onStartSessionServer = onStartSessionServer,
        )
    }
}
