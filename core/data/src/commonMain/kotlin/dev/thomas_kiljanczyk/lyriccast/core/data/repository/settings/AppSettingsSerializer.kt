package dev.thomas_kiljanczyk.lyriccast.core.data.repository.settings

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.okio.OkioSerializer
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.AppSettings
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.ColorOption
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.ControlButtonHeightOption
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.ThemeOption
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.protobuf.ProtoBuf
import okio.BufferedSink
import okio.BufferedSource

const val DEFAULT_MAX_FONT_SIZE = 90

/** A fresh install has completed no onboarding version. */
private const val DEFAULT_ONBOARDING_COMPLETED_VERSION = 0

@OptIn(ExperimentalSerializationApi::class)
object AppSettingsSerializer : OkioSerializer<AppSettings> {
    override val defaultValue: AppSettings =
        AppSettings(onboardingCompletedVersion = DEFAULT_ONBOARDING_COMPLETED_VERSION)

    override suspend fun readFrom(source: BufferedSource): AppSettings {
        try {
            return withDefaults(ProtoBuf.decodeFromByteArray(AppSettings.serializer(), source.readByteArray()))
        } catch (exception: SerializationException) {
            throw CorruptionException("Cannot read proto.", exception)
        } catch (exception: IllegalArgumentException) {
            throw CorruptionException("Cannot read proto.", exception)
        }
    }

    override suspend fun writeTo(t: AppSettings, sink: BufferedSink) {
        sink.write(ProtoBuf.encodeToByteArray(AppSettings.serializer(), t))
    }

    private fun withDefaults(settings: AppSettings): AppSettings = settings.copy(
        appTheme = settings.appTheme.takeUnless { it == 0 } ?: ThemeOption.SYSTEM.value,
        controlButtonsHeight = settings.controlButtonsHeight.takeUnless { it == 0 }
            ?: ControlButtonHeightOption.DEFAULT.value,
        backgroundColor = settings.backgroundColor.ifBlank { ColorOption.BLACK.value },
        fontColor = settings.fontColor.ifBlank { ColorOption.WHITE.value },
        maxFontSize = settings.maxFontSize.takeUnless { it == 0 } ?: DEFAULT_MAX_FONT_SIZE
    )
}
