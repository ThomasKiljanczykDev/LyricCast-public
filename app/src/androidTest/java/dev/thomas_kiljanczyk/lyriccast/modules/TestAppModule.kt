package dev.thomas_kiljanczyk.lyriccast.modules

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.okio.OkioSerializer
import com.google.android.gms.cast.framework.CastContext
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.settings.AppSettingsSerializer
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.settings.createSettingsDataStore
import dev.thomas_kiljanczyk.lyriccast.common.di.ApplicationScope
import dev.thomas_kiljanczyk.lyriccast.common.di.Dispatcher
import dev.thomas_kiljanczyk.lyriccast.common.di.LyricCastDispatchers
import dev.thomas_kiljanczyk.lyriccast.common.helpers.UUIDv7
import dev.thomas_kiljanczyk.lyriccast.core.cast.MessageTransport
import dev.thomas_kiljanczyk.lyriccast.core.cast.SlidePresentationBus
import dev.thomas_kiljanczyk.lyriccast.core.model.onboarding.CURRENT_ONBOARDING_VERSION
import dev.thomas_kiljanczyk.lyriccast.core.nearby.PayloadTransport
import dev.thomas_kiljanczyk.lyriccast.core.playback.PlaybackController
import dev.thomas_kiljanczyk.lyriccast.core.session.SessionMessageCodec
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.AppSettings
import dev.thomas_kiljanczyk.lyriccast.di.AppModule
import dev.thomas_kiljanczyk.lyriccast.shared.misc.PlaybackControllerImpl
import dev.thomas_kiljanczyk.lyriccast.shared.misc.SlidePresentationBusImpl
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import okio.Path.Companion.toPath
import java.io.File

@BindingContainer
@ContributesTo(AppScope::class, replaces = [AppModule::class])
object TestAppModule {
    private const val TEST_DATASTORE_FILENAME = "settings"

    var dataStore: DataStore<AppSettings>? = null
    var dataStoreFile: File? = null

    /**
     * Defaults to "already onboarded":
     * tests start from a blank DataStore and an empty library,
     * exactly the state that triggers the tutorial,
     * so every UI test would otherwise open on the carousel.
     *
     * Tests that want the tutorial set this before launching.
     */
    var initialOnboardingVersion: Int = CURRENT_ONBOARDING_VERSION

    private val testSerializer = object : OkioSerializer<AppSettings> by AppSettingsSerializer {
        override val defaultValue: AppSettings
            get() = AppSettingsSerializer.defaultValue.copy(onboardingCompletedVersion = initialOnboardingVersion)
    }

    fun initializeDataStore(appContext: Context): DataStore<AppSettings> {
        dataStoreFile?.delete()

        val newDataStoreFile =
            appContext.filesDir.resolve("datastore/$TEST_DATASTORE_FILENAME-${UUIDv7.randomUUID()}")
        dataStoreFile = newDataStoreFile

        return createSettingsDataStore(testSerializer) { newDataStoreFile.absolutePath.toPath() }
    }

    fun cleanupDataStore() {
        dataStoreFile?.delete()
        dataStoreFile = null
        dataStore = null
        initialOnboardingVersion = CURRENT_ONBOARDING_VERSION
    }

    @Provides
    @SingleIn(AppScope::class)
    fun provideDataStore(appContext: Context): DataStore<AppSettings> {
        var dataStore = dataStore
        if (dataStore == null) {
            dataStore = initializeDataStore(appContext)
            this.dataStore = dataStore
        }

        return dataStore
    }

    @Provides
    @SingleIn(AppScope::class)
    fun provideSlidePresentationBus(
        castMessageTransport: MessageTransport?,
        payloadTransport: PayloadTransport,
        codec: SessionMessageCodec,
        @ApplicationScope scope: CoroutineScope,
        @Dispatcher(LyricCastDispatchers.IO) ioDispatcher: CoroutineDispatcher
    ): SlidePresentationBus {
        return SlidePresentationBusImpl(
            castMessageTransport,
            payloadTransport,
            codec,
            scope,
            ioDispatcher
        )
    }

    @Provides
    fun providePlaybackController(
        dataStore: DataStore<AppSettings>,
        bus: SlidePresentationBus,
        payloadTransport: PayloadTransport,
        codec: SessionMessageCodec,
        @Dispatcher(LyricCastDispatchers.Main) mainDispatcher: CoroutineDispatcher,
        @Dispatcher(LyricCastDispatchers.Default) defaultDispatcher: CoroutineDispatcher,
        castContext: CastContext?
    ): PlaybackController {
        return PlaybackControllerImpl(
            dataStore,
            bus,
            payloadTransport,
            codec,
            mainDispatcher,
            defaultDispatcher,
            castContext
        )
    }
}
