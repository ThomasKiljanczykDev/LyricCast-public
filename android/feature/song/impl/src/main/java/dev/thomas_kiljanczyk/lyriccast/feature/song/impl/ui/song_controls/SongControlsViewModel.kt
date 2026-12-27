
package dev.thomas_kiljanczyk.lyriccast.feature.song.impl.ui.song_controls

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.cast.framework.CastContext
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SongsRepository
import dev.thomas_kiljanczyk.lyriccast.core.playback.PlaybackController
import dev.thomas_kiljanczyk.lyriccast.core.playback.PlaybackState
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.StateFlow

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class SongControlsViewModel(
    private val songsRepository: SongsRepository,
    private val playbackController: PlaybackController,
    private val castContext: CastContext?
) : ViewModel() {

    val state: StateFlow<PlaybackState> get() = playbackController.state

    init {
        playbackController.bind(viewModelScope, castContext)
    }

    override fun onCleared() {
        playbackController.unbind(castContext)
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
