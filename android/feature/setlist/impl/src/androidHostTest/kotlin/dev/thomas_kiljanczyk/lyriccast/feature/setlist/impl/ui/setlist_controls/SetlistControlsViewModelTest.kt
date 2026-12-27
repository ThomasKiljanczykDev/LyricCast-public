package dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.ui.setlist_controls

import com.google.common.truth.Truth.assertThat
import dev.thomas_kiljanczyk.lyriccast.core.data_test.repository.SetlistsRepositoryFakeImpl
import dev.thomas_kiljanczyk.lyriccast.core.model.Setlist
import dev.thomas_kiljanczyk.lyriccast.core.model.Song
import dev.thomas_kiljanczyk.lyriccast.core.playback.PlaybackController
import dev.thomas_kiljanczyk.lyriccast.core.playback.PlaybackState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SetlistControlsViewModelTest {
    private val controller = FakePlaybackController()

    @Before
    fun setMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `state starts with the current playback state`() {
        controller.state.value = PlaybackState(songTitle = "Before")

        val viewModel = SetlistControlsViewModel(SetlistsRepositoryFakeImpl(), controller)

        assertThat(viewModel.state.playbackState.songTitle).isEqualTo("Before")
    }

    @Test
    fun `state follows later playback changes`() {
        val viewModel = SetlistControlsViewModel(SetlistsRepositoryFakeImpl(), controller)

        controller.state.value = PlaybackState(currentSlide = 2, isBlanked = false)

        assertThat(viewModel.state.playbackState).isEqualTo(PlaybackState(currentSlide = 2, isBlanked = false))
    }

    private class FakePlaybackController : PlaybackController {
        override val state = MutableStateFlow(PlaybackState())

        override fun bind(scope: CoroutineScope) = Unit
        override fun unbind() = Unit
        override suspend fun loadSong(song: Song) = Unit
        override suspend fun loadSetlist(setlist: Setlist) = Unit
        override suspend fun goToPreviousSlide() = Unit
        override suspend fun goToNextSlide() = Unit
        override suspend fun selectSong(position: Int, fromStart: Boolean) = Unit
        override suspend fun sendCurrentSlide() = Unit
        override suspend fun setBlank() = Unit
    }
}
