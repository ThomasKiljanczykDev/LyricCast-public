package dev.thomas_kiljanczyk.lyriccast.navigation

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import dev.thomas_kiljanczyk.lyriccast.feature.category.impl.navigation.categoryManagerEntry
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.navigation.mainEntry
import dev.thomas_kiljanczyk.lyriccast.feature.session.impl.navigation.sessionClientEntry
import dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.navigation.setlistControlsEntry
import dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.navigation.setlistEditorEntry
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.navigation.settingsEntry
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.navigation.songControlsEntry
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.navigation.songEditorEntry
import dev.thomas_kiljanczyk.lyriccast.tutorial.ONBOARDING_TRANSITION_MILLIS
import dev.thomas_kiljanczyk.lyriccast.tutorial.OnboardingRoute
import dev.thomas_kiljanczyk.lyriccast.tutorial.onboardingEntry
import dev.thomas_kiljanczyk.lyriccast.ui.shared.menu.gms_nearby_session.dialog.StartSessionServerDialog

/**
 * Top-level navigation graph. Navigation is organized using feature-based modules
 * following the Now in Android architecture patterns.
 *
 * @param appState Application state containing navigation controller and app-level state
 * @param activity Component activity reference for screens that require it
 * @param onOnboardingComplete called once the first-run onboarding carousel finishes
 * @param onOnboardingSkip called if the user skips the first-run onboarding carousel
 */
@Composable
fun LyricCastNavHost(
    appState: LyricCastAppState,
    activity: ComponentActivity,
    modifier: Modifier = Modifier,
    onOnboardingComplete: () -> Unit = {},
    onOnboardingSkip: () -> Unit = {},
) {
    val navigator = appState.navigator
    val onNavigateUp: () -> Unit = { navigator.pop() }

    // The nearby "start session" dialog is triggered from the main screen's overflow menu, but
    // it's hosted here rather than as its own destination: it's a transient dialog, not a place
    // to navigate back to.
    var showStartSessionDialog by remember { mutableStateOf(false) }

    if (showStartSessionDialog) {
        StartSessionServerDialog(
            onDismiss = { showStartSessionDialog = false },
            onSessionStarted = { showStartSessionDialog = false },
            onShowPermissionDialog = { showStartSessionDialog = false }
        )
    }

    NavDisplay(
        backStack = navigator.backStack,
        modifier = modifier,
        onBack = onNavigateUp,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        transitionSpec = { crossFade() },
        popTransitionSpec = { crossFade() },
        predictivePopTransitionSpec = { crossFade() },
        entryProvider = entryProvider {
            onboardingEntry(
                onComplete = onOnboardingComplete,
                onSkip = onOnboardingSkip
            )

            mainEntry(
                activity = activity,
                onNavigateToSettings = appState::navigateToSettings,
                onNavigateToSongEditor = appState::navigateToSongEditor,
                onNavigateToSetlistEditor = appState::navigateToSetlistEditor,
                onNavigateToCategoryManager = appState::navigateToCategoryManager,
                onNavigateToSessionClient = appState::navigateToSessionClient,
                onNavigateToSongControls = appState::navigateToSongControls,
                onNavigateToSetlistControls = appState::navigateToSetlistControls,
                onStartSessionServer = { showStartSessionDialog = true }
            )

            settingsEntry(onNavigateUp = onNavigateUp)
            songEditorEntry(onNavigateUp = onNavigateUp)
            songControlsEntry(
                onNavigateUp = onNavigateUp,
                onNavigateToSettings = appState::navigateToSettings,
                onInvalidSongId = appState::returnToMain
            )
            setlistEditorEntry(onNavigateBack = onNavigateUp)
            setlistControlsEntry(
                onNavigateUp = onNavigateUp,
                onNavigateToSettings = appState::navigateToSettings,
                onInvalidSetlistId = appState::returnToMain
            )
            categoryManagerEntry(onNavigateUp = onNavigateUp)
            sessionClientEntry(onNavigateUp = onNavigateUp)
        }
    )
}

private const val FADE_MILLIS = 700

private val onboardingContentKey: Any = NavEntry<NavKey>(OnboardingRoute) {}.contentKey

/** A 700 ms cross-fade; the onboarding carousel fades out faster. */
private fun AnimatedContentTransitionScope<Scene<NavKey>>.crossFade(): ContentTransform {
    val leavingOnboarding = initialState.entries.lastOrNull()?.contentKey == onboardingContentKey
    val exitMillis = if (leavingOnboarding) ONBOARDING_TRANSITION_MILLIS else FADE_MILLIS
    return fadeIn(tween(FADE_MILLIS)) togetherWith fadeOut(tween(exitMillis))
}
