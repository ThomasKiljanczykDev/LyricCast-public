package dev.thomas_kiljanczyk.lyriccast.core.cast_test.di

import android.content.Context
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import dev.thomas_kiljanczyk.lyriccast.common.di.Dispatcher
import dev.thomas_kiljanczyk.lyriccast.common.di.LyricCastDispatchers
import dev.thomas_kiljanczyk.lyriccast.core.cast.CastMessagingContext
import dev.thomas_kiljanczyk.lyriccast.core.cast.MessageTransport
import dev.thomas_kiljanczyk.lyriccast.core.cast.di.CastModule
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(AppScope::class, replaces = [CastModule::class])
object TestCastModule {

    @Provides
    fun provideCastContext(context: Context): CastContext? {
        val castApi = GoogleApiAvailability.getInstance()
        if (castApi.isGooglePlayServicesAvailable(context) != ConnectionResult.SUCCESS) {
            return null
        }

        return try {
            CastContext.getSharedInstance(context)
        } catch (_: Exception) {
            // Cast framework not available in tests
            null
        }
    }

    @Provides
    @SingleIn(AppScope::class)
    fun provideMessageTransport(
        castContext: CastContext?,
        @Dispatcher(LyricCastDispatchers.Main) mainDispatcher: CoroutineDispatcher
    ): MessageTransport? {
        return castContext?.let { CastMessagingContext(it, mainDispatcher) }
    }
}
