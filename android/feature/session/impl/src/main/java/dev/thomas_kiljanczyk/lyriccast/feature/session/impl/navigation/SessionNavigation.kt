package dev.thomas_kiljanczyk.lyriccast.feature.session.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.thomas_kiljanczyk.lyriccast.core.navigation.uriDeepLink
import dev.thomas_kiljanczyk.lyriccast.feature.session.impl.ui.session_client.SessionClientScreen
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
data object SessionClientRoute : NavKey

object SessionDeepLinks {
    const val SCHEME = "lyriccast"
    const val HOST = "app"
    const val SESSION_CLIENT_PATTERN = "$SCHEME://$HOST/session"
}

val sessionDeepLinks = listOf(uriDeepLink<SessionClientRoute>(SessionDeepLinks.SESSION_CLIENT_PATTERN))

val sessionNavKeys = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(SessionClientRoute::class, SessionClientRoute.serializer())
    }
}

fun EntryProviderScope<NavKey>.sessionClientEntry(
    onNavigateUp: () -> Unit
) {
    entry<SessionClientRoute> {
        SessionClientScreen(
            onNavigateUp = onNavigateUp,
            viewModel = metroViewModel(key = SessionClientRoute.toString())
        )
    }
}
