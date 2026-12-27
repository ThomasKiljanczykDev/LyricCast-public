package dev.thomas_kiljanczyk.lyriccast.core.session

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SessionMessageCodecTest {

    private val content = ShowLyricsContent(
        songTitle = "Zażółć",
        slideText = "Line 1\nLine 2",
        slideNumber = 1,
        totalSlides = 3,
        setlist = SetlistContent(listOf(SetlistSongContent("id", "Zażółć")), currentSongIndex = 0)
    )

    @Test
    fun decodesWhatItEncodes() = runTest {
        val codec = SessionMessageCodecImpl(ZstdCompressionUtil(UnconfinedTestDispatcher(testScheduler)))

        assertThat(codec.decode<ShowLyricsContent>(codec.encode(content))).isEqualTo(content)
    }

    @Test
    fun decodesUncompressedJsonAndIgnoresUnknownKeys() = runTest {
        val codec = SessionMessageCodecImpl(ZstdCompressionUtil(UnconfinedTestDispatcher(testScheduler)))
        val json = """{"songTitle":"A","slideText":"b","slideNumber":0,"totalSlides":1,"added":true}"""

        val decoded = codec.decode<ShowLyricsContent>(json.encodeToByteArray())

        assertThat(decoded).isEqualTo(ShowLyricsContent("A", "b", 0, 1))
    }
}
