package dev.thomas_kiljanczyk.lyriccast.core.nearby_test.di

import com.google.android.gms.nearby.connection.ConnectionsClient
import dev.thomas_kiljanczyk.lyriccast.core.nearby.di.NearbyModule
import dev.thomas_kiljanczyk.lyriccast.core.nearby_test.fake.TestConnectionsClient
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class, replaces = [NearbyModule::class])
object TestNearbyModule {

    @Provides
    fun provideConnectionsClient(): ConnectionsClient = TestConnectionsClient()
}
