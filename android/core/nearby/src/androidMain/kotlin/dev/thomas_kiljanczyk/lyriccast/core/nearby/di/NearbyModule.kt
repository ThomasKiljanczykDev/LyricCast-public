package dev.thomas_kiljanczyk.lyriccast.core.nearby.di

import android.content.Context
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.ConnectionsClient
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object NearbyModule {

    @Provides
    fun provideConnectionsClient(context: Context): ConnectionsClient {
        return Nearby.getConnectionsClient(context)
    }
}
