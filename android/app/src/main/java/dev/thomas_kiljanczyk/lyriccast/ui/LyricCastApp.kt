package dev.thomas_kiljanczyk.lyriccast.ui

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.settings.SettingsRepository
import dev.thomas_kiljanczyk.lyriccast.core.designsystem.theme.LyricCastTheme
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.ThemeOption
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.navigation.MainRoute
import dev.thomas_kiljanczyk.lyriccast.navigation.LyricCastNavHost
import dev.thomas_kiljanczyk.lyriccast.navigation.appDeepLinkParser
import dev.thomas_kiljanczyk.lyriccast.navigation.rememberLyricCastAppState
import dev.thomas_kiljanczyk.lyriccast.tutorial.OnboardingRoute
import dev.thomas_kiljanczyk.lyriccast.tutorial.TutorialPhase
import dev.thomas_kiljanczyk.lyriccast.tutorial.TutorialViewModel
import dev.thomas_kiljanczyk.lyriccast.tutorial.rememberTourSteps
import dev.thomas_kiljanczyk.onboard.tour.TourHost
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun LyricCastApp(
    activity: ComponentActivity,
    settingsRepository: SettingsRepository,
    warmIntents: SharedFlow<Intent>,
    modifier: Modifier = Modifier,
) {
    val appTheme by settingsRepository.appTheme.collectAsStateWithLifecycle(initialValue = null)
    val themeOption = appTheme?.let { ThemeOption.fromValue(it) }

    val tutorialViewModel: TutorialViewModel = metroViewModel(viewModelStoreOwner = activity)

    // Avoid drawing before the persisted theme is known, otherwise the first frame renders in the
    // wrong theme and flashes once DataStore delivers the real value.
    ReportDrawnWhen { appTheme != null }

    LyricCastTheme(themeOption = themeOption) {
        if (tutorialViewModel.phase == TutorialPhase.LOADING) {
            Surface(modifier.fillMaxSize()) { }
        } else {
            TutorialAwareNavHost(
                activity = activity,
                tutorialViewModel = tutorialViewModel,
                warmIntents = warmIntents,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun TutorialAwareNavHost(
    activity: ComponentActivity,
    tutorialViewModel: TutorialViewModel,
    warmIntents: SharedFlow<Intent>,
    modifier: Modifier = Modifier
) {
    // The root of the back stack.
    val startKey: NavKey = if (tutorialViewModel.phase == TutorialPhase.CAROUSEL) {
        OnboardingRoute
    } else {
        MainRoute
    }

    val appState = rememberLyricCastAppState {
        listOfNotNull(startKey, activity.intent.dataString?.let(appDeepLinkParser::parse)).distinct()
    }
    val navigator = appState.navigator

    // "Show tutorial again" flips the phase while the back stack already exists.
    val startedOnCarousel = remember { tutorialViewModel.phase == TutorialPhase.CAROUSEL }
    LaunchedEffect(tutorialViewModel.phase) {
        if (tutorialViewModel.phase == TutorialPhase.CAROUSEL && !startedOnCarousel) {
            navigator.popTo(MainRoute)
            navigator.push(OnboardingRoute)
        }
    }

    // The launch intent seeds the back stack; one delivered to a running activity replaces it.
    val currentStartKey by rememberUpdatedState(startKey)
    LaunchedEffect(navigator) {
        warmIntents.collect { intent ->
            val target = intent.dataString?.let(appDeepLinkParser::parse) ?: return@collect
            navigator.replaceAll(listOf(currentStartKey, target).distinct())
        }
    }

    val steps = rememberTourSteps(appState)
    SideEffect { tutorialViewModel.tourState.steps = steps }

    TourHost(
        state = tutorialViewModel.tourState,
        modifier = modifier,
        // The tour ends on Settings, so finishing has to unwind the screens it navigated through.
        onFinish = {
            tutorialViewModel.finish()
            navigator.popTo(MainRoute)
        }
    ) {
        LyricCastNavHost(
            appState = appState,
            activity = activity,
            modifier = Modifier.fillMaxSize(),
            onOnboardingComplete = {
                tutorialViewModel.startTour()
                navigator.replaceAll(listOf(MainRoute))
            },
            onOnboardingSkip = {
                tutorialViewModel.finish()
                navigator.replaceAll(listOf(MainRoute))
            }
        )
    }
}
