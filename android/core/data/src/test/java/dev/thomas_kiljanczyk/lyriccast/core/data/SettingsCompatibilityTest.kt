package dev.thomas_kiljanczyk.lyriccast.core.data

import com.google.common.truth.Truth.assertThat
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.settings.AppSettingsSerializer
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.AppSettings
import kotlinx.coroutines.runBlocking
import okio.Buffer
import okio.ByteString.Companion.decodeHex
import org.junit.Test

/** The settings file written by installed versions must keep reading and writing byte for byte. */
class SettingsCompatibilityTest {

    private companion object {
        // Every field set.
        const val FULL = "0802106018012203526564" +
            "2a04426c756530463803"

        // A replayed onboarding: the version is negative, every other field unset.
        const val REPLAY = "38ffffffffffffffffff01"
    }

    private fun read(hex: String): AppSettings = runBlocking {
        AppSettingsSerializer.readFrom(Buffer().write(hex.decodeHex()))
    }

    private fun write(settings: AppSettings): String = runBlocking {
        val output = Buffer()
        AppSettingsSerializer.writeTo(settings, output)
        output.readByteString().hex()
    }

    @Test
    fun readsEveryField() {
        val settings = read(FULL)

        assertThat(settings.appTheme).isEqualTo(2)
        assertThat(settings.controlButtonsHeight).isEqualTo(96)
        assertThat(settings.blankOnStart).isTrue()
        assertThat(settings.backgroundColor).isEqualTo("Red")
        assertThat(settings.fontColor).isEqualTo("Blue")
        assertThat(settings.maxFontSize).isEqualTo(70)
        assertThat(settings.onboardingCompletedVersion).isEqualTo(3)
    }

    @Test
    fun writesTheSameBytes() {
        assertThat(write(read(FULL))).isEqualTo(FULL)
    }

    @Test
    fun emptyFileReadsAsTheDefaults() {
        val settings = read("")

        assertThat(settings.appTheme).isEqualTo(-1)
        assertThat(settings.controlButtonsHeight).isEqualTo(88)
        assertThat(settings.blankOnStart).isFalse()
        assertThat(settings.backgroundColor).isEqualTo("Black")
        assertThat(settings.fontColor).isEqualTo("White")
        assertThat(settings.maxFontSize).isEqualTo(90)
        assertThat(settings.onboardingCompletedVersion).isEqualTo(0)
    }

    @Test
    fun negativeValuesSurvive() {
        assertThat(read(REPLAY).onboardingCompletedVersion).isEqualTo(-1)
    }
}
