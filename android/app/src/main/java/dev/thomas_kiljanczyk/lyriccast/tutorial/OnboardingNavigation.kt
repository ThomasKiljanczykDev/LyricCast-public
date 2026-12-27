package dev.thomas_kiljanczyk.lyriccast.tutorial

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.thomas_kiljanczyk.onboard.intro.IntroCarousel
import dev.thomas_kiljanczyk.onboard.intro.IntroPage
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/**
 * Start destination on the first run.
 *
 * Unlike the tour overlay, the carousel can be a real destination, because it replaces the screen
 * rather than drawing over it.
 */
@Serializable
data object OnboardingRoute : NavKey

val onboardingNavKeys = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(OnboardingRoute::class, OnboardingRoute.serializer())
    }
}

const val ONBOARDING_TRANSITION_MILLIS = 300

fun EntryProviderScope<NavKey>.onboardingEntry(
    onComplete: () -> Unit,
    onSkip: () -> Unit
) {
    entry<OnboardingRoute> {
        // Skip also ends the tour: the user skipped onboarding, not only the slides.
        IntroCarousel(pageCount = introSlides.size, onComplete = onComplete, onSkip = onSkip) { page ->
            val slide = introSlides[page]
            IntroPage(
                illustration = { Icon(slide.icon, contentDescription = null, modifier = Modifier.fillMaxSize()) },
                title = { Text(stringResource(slide.titleRes)) },
                body = { Text(stringResource(slide.bodyRes)) }
            )
        }
    }
}
