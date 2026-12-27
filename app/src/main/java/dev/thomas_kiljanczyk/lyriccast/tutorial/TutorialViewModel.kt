package dev.thomas_kiljanczyk.lyriccast.tutorial

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SetlistsRepository
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SongsRepository
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.settings.SettingsRepository
import dev.thomas_kiljanczyk.lyriccast.core.model.onboarding.CURRENT_ONBOARDING_VERSION
import dev.thomas_kiljanczyk.lyriccast.core.model.onboarding.OnboardingOutcome
import dev.thomas_kiljanczyk.lyriccast.core.model.onboarding.decideOnboarding
import dev.thomas_kiljanczyk.onboard.tour.TourState
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class TutorialPhase {
    /** The gating decision has not landed yet, so the navigation graph must not compose. */
    LOADING,
    CAROUSEL,
    TOUR,
    NONE
}

/**
 * Owns tutorial progress for the lifetime of the Activity.
 *
 * [tourState] lives here rather than in `rememberTourState`:
 * it survives Activity recreation but not process death,
 * so a process death restarts the tutorial rather than restoring a navigation position.
 */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class TutorialViewModel(
    private val settingsRepository: SettingsRepository,
    private val songsRepository: SongsRepository,
    private val setlistsRepository: SetlistsRepository
) : ViewModel() {

    var phase by mutableStateOf(TutorialPhase.LOADING)
        private set

    /** Steps are set from composition, where their navigation callbacks are built. */
    val tourState = TourState()

    init {
        viewModelScope.launch {
            val hasContent = songsRepository.getAllSongs().first().isNotEmpty() ||
                setlistsRepository.getAllSetlists().first().isNotEmpty()

            settingsRepository.onboardingCompletedVersion.collect { completedVersion ->
                if (phase == TutorialPhase.CAROUSEL || phase == TutorialPhase.TOUR) {
                    return@collect
                }

                phase = when (decideOnboarding(completedVersion, hasContent)) {
                    OnboardingOutcome.RUN -> TutorialPhase.CAROUSEL

                    OnboardingOutcome.SKIP_AND_RECORD -> {
                        recordCompleted()
                        TutorialPhase.NONE
                    }

                    OnboardingOutcome.ALREADY_DONE -> TutorialPhase.NONE
                }
            }
        }
    }

    fun startTour() {
        tourState.start()
        phase = TutorialPhase.TOUR
    }

    /** Ends the tutorial for good, whether the user completed or skipped it. */
    fun finish() {
        phase = TutorialPhase.NONE
        viewModelScope.launch { recordCompleted() }
    }

    private suspend fun recordCompleted() {
        settingsRepository.updateOnboardingCompletedVersion(CURRENT_ONBOARDING_VERSION)
    }
}
