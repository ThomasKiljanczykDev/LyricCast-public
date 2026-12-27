package dev.thomas_kiljanczyk.lyriccast.core.navigation

import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule

/** `NavKey` is an open interface, so every key that can be saved must be registered in one of [keyModules]. */
fun navSavedStateConfiguration(vararg keyModules: SerializersModule): SavedStateConfiguration =
    SavedStateConfiguration {
        serializersModule = SerializersModule {
            keyModules.forEach { include(it) }
        }
    }
