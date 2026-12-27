package dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.thomas_kiljanczyk.lyriccast.core.navigation.uriDeepLink
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.ui.SettingsScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
data object SettingsRoute : NavKey

object SettingsDeepLinks {
    const val SCHEME = "lyriccast"
    const val HOST = "app"
    const val SETTINGS_PATTERN = "$SCHEME://$HOST/settings"
}

val settingsDeepLinks = listOf(uriDeepLink<SettingsRoute>(SettingsDeepLinks.SETTINGS_PATTERN))

val settingsNavKeys = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(SettingsRoute::class, SettingsRoute.serializer())
    }
}

fun EntryProviderScope<NavKey>.settingsEntry(
    onNavigateUp: () -> Unit
) {
    entry<SettingsRoute> {
        SettingsScreen(
            onNavigateUp = onNavigateUp
        )
    }
}
