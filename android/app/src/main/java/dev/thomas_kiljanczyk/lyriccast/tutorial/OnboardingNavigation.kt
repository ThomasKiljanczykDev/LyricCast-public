package dev.thomas_kiljanczyk.lyriccast.tutorial

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.thomas_kiljanczyk.onboard.intro.IntroCarousel
import dev.thomas_kiljanczyk.onboard.intro.IntroPage
import kotlinx.serialization.Serializable

/**
 * Start destination on the first run.
 *
 * Unlike the tour overlay, the carousel can be a real destination, because it replaces the screen
 * rather than drawing over it.
 */
@Serializable
object OnboardingRoute

const val ONBOARDING_TRANSITION_MILLIS = 300

fun NavGraphBuilder.onboardingScreen(
    onComplete: () -> Unit,
    onSkip: () -> Unit
) {
    composable<OnboardingRoute>(
        exitTransition = { fadeOut(tween(ONBOARDING_TRANSITION_MILLIS)) }
    ) {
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
