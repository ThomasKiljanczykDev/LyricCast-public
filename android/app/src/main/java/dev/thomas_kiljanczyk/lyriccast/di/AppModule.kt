package dev.thomas_kiljanczyk.lyriccast.di

import android.content.Context
import androidx.datastore.core.DataStore
import com.google.android.gms.cast.framework.CastContext
import dev.thomas_kiljanczyk.lyriccast.common.di.ApplicationScope
import dev.thomas_kiljanczyk.lyriccast.common.di.Dispatcher
import dev.thomas_kiljanczyk.lyriccast.common.di.LyricCastDispatchers
import dev.thomas_kiljanczyk.lyriccast.core.cast.MessageTransport
import dev.thomas_kiljanczyk.lyriccast.core.cast.SlidePresentationBus
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.settings.createSettingsDataStore
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.AppSettings
import dev.thomas_kiljanczyk.lyriccast.core.nearby.PayloadTransport
import dev.thomas_kiljanczyk.lyriccast.core.playback.PlaybackController
import dev.thomas_kiljanczyk.lyriccast.core.session.SessionMessageCodec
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

@BindingContainer
@ContributesTo(AppScope::class)
object AppModule {

    @Provides
    @SingleIn(AppScope::class)
    fun provideSettingsDataStore(context: Context): DataStore<AppSettings> {
        return createSettingsDataStore {
            context.filesDir.resolve("datastore/settings.proto").absolutePath.toPath()
        }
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
