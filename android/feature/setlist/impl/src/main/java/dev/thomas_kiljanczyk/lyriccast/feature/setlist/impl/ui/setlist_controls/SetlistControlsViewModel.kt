
package dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.ui.setlist_controls

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.cast.framework.CastContext
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SetlistsRepository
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
class SetlistControlsViewModel(
    private val castContext: CastContext?,
    private val setlistsRepository: SetlistsRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    val state: StateFlow<PlaybackState> get() = playbackController.state

    init {
        playbackController.bind(viewModelScope, castContext)
    }

    override fun onCleared() {
        playbackController.unbind(castContext)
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
