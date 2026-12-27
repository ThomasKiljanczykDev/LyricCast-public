package dev.thomas_kiljanczyk.lyriccast.feature.category.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.thomas_kiljanczyk.lyriccast.core.navigation.uriDeepLink
import dev.thomas_kiljanczyk.lyriccast.feature.category.impl.ui.CategoryManagerScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
data object CategoryManagerRoute : NavKey

object CategoryDeepLinks {
    const val SCHEME = "lyriccast"
    const val HOST = "app"
    const val CATEGORY_MANAGER_PATTERN = "$SCHEME://$HOST/categories"
}

val categoryDeepLinks = listOf(uriDeepLink<CategoryManagerRoute>(CategoryDeepLinks.CATEGORY_MANAGER_PATTERN))

val categoryNavKeys = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(CategoryManagerRoute::class, CategoryManagerRoute.serializer())
    }
}

fun EntryProviderScope<NavKey>.categoryManagerEntry(
    onNavigateUp: () -> Unit
) {
    entry<CategoryManagerRoute> {
        CategoryManagerScreen(
            onNavigateUp = onNavigateUp
        )
    }
}
