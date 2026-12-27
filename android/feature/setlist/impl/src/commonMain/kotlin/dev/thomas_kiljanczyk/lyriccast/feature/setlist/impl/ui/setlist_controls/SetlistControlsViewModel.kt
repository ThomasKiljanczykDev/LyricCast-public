
package dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.ui.setlist_controls

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SetlistsRepository
import dev.thomas_kiljanczyk.lyriccast.core.playback.PlaybackController
import dev.thomas_kiljanczyk.lyriccast.core.playback.PlaybackState
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

interface SetlistControlsState {
    val playbackState: PlaybackState
}

class MutableSetlistControlsState(initialPlaybackState: PlaybackState) : SetlistControlsState {
    override var playbackState by mutableStateOf(initialPlaybackState)
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class SetlistControlsViewModel(
    private val setlistsRepository: SetlistsRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    val state: SetlistControlsState
        field = MutableSetlistControlsState(playbackController.state.value)

    init {
        playbackController.state.onEach { state.playbackState = it }.launchIn(viewModelScope)
        playbackController.bind(viewModelScope)
    }

    override fun onCleared() {
        playbackController.unbind()
    }

    suspend fun loadSetlist(setlistId: Uuid) {
        val setlist = setlistsRepository.getSetlist(setlistId)!!
        playbackController.loadSetlist(setlist)
    }

    suspend fun goToPreviousSlide() {
        playbackController.goToPreviousSlide()
    }

    suspend fun goToNextSlide() {
        playbackController.goToNextSlide()
    }

    suspend fun sendBlank() {
        playbackController.setBlank()
    }

    suspend fun selectSong(position: Int, fromStart: Boolean = false) {
        playbackController.selectSong(position, fromStart)
    }

    suspend fun sendSlide() {
        playbackController.sendCurrentSlide()
    }
}
