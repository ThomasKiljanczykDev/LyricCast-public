
package dev.thomas_kiljanczyk.lyriccast.feature.song.impl.ui.song_controls

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SongsRepository
import dev.thomas_kiljanczyk.lyriccast.core.playback.PlaybackController
import dev.thomas_kiljanczyk.lyriccast.core.playback.PlaybackState
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

interface SongControlsState {
    val playbackState: PlaybackState
}

class MutableSongControlsState(initialPlaybackState: PlaybackState) : SongControlsState {
    override var playbackState by mutableStateOf(initialPlaybackState)
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class SongControlsViewModel(
    private val songsRepository: SongsRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    val state: SongControlsState
        field = MutableSongControlsState(playbackController.state.value)

    init {
        playbackController.state.onEach { state.playbackState = it }.launchIn(viewModelScope)
        playbackController.bind(viewModelScope)
    }

    override fun onCleared() {
        playbackController.unbind()
    }

    suspend fun loadSong(songId: Uuid) {
        val song = songsRepository.getSong(songId)!!
        playbackController.loadSong(song)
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

    suspend fun sendSlide() {
        playbackController.sendCurrentSlide()
    }
}
