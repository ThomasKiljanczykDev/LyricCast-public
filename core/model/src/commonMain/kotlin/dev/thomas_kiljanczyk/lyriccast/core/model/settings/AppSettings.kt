package dev.thomas_kiljanczyk.lyriccast.core.model.settings

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

/** Persisted in the settings DataStore as protobuf. A number is never reused or renumbered. */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class AppSettings(
    @ProtoNumber(1) val appTheme: Int = 0,
    @ProtoNumber(2) val controlButtonsHeight: Int = 0,
    @ProtoNumber(3) val blankOnStart: Boolean = false,
    @ProtoNumber(4) val backgroundColor: String = "",
    @ProtoNumber(5) val fontColor: String = "",
    @ProtoNumber(6) val maxFontSize: Int = 0,
    @ProtoNumber(7) val onboardingCompletedVersion: Int = 0
)
