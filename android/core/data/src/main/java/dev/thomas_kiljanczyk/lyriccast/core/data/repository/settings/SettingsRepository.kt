package dev.thomas_kiljanczyk.lyriccast.core.data.repository.settings

import androidx.datastore.core.DataStore
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.ColorOption
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.ControlButtonHeightOption
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.ThemeOption
import dev.thomas_kiljanczyk.lyriccast.datastore.proto.AppSettings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Inject
@SingleIn(AppScope::class)
class SettingsRepository(
    private val dataStore: DataStore<AppSettings>
) {
    val appTheme: Flow<Int> =
        dataStore.data.map { it.appTheme }.distinctUntilChanged()

    val onboardingCompletedVersion: Flow<Int> =
        dataStore.data.map { it.onboardingCompletedVersion }.distinctUntilChanged()

    fun getAllSettings(): Flow<AppSettings> = dataStore.data

    suspend fun updateOnboardingCompletedVersion(version: Int) {
        dataStore.updateData { currentSettings ->
            currentSettings.toBuilder()
                .setOnboardingCompletedVersion(version)
                .build()
        }
    }

    suspend fun updateTheme(theme: ThemeOption) {
        dataStore.updateData { currentSettings ->
            currentSettings.toBuilder()
                .setAppTheme(theme.value)
                .build()
        }
    }

    suspend fun updateButtonHeight(height: ControlButtonHeightOption) {
        dataStore.updateData { currentSettings ->
            currentSettings.toBuilder()
                .setControlButtonsHeight(height.value)
                .build()
        }
    }

    suspend fun updateBlankEnabled(enabled: Boolean) {
        dataStore.updateData { currentSettings ->
            currentSettings.toBuilder()
                .setBlankOnStart(enabled)
                .build()
        }
    }

    suspend fun updateBackgroundColor(color: ColorOption) {
        dataStore.updateData { currentSettings ->
            currentSettings.toBuilder()
                .setBackgroundColor(color.value)
                .build()
        }
    }

    suspend fun updateFontColor(color: ColorOption) {
        dataStore.updateData { currentSettings ->
            currentSettings.toBuilder()
                .setFontColor(color.value)
                .build()
        }
    }

    suspend fun updateMaxFontSize(size: Int) {
        dataStore.updateData { currentSettings ->
            currentSettings.toBuilder()
                .setMaxFontSize(size)
                .build()
        }
    }
}
