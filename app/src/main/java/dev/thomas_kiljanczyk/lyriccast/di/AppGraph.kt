package dev.thomas_kiljanczyk.lyriccast.di

import android.app.Application
import dev.thomas_kiljanczyk.lyriccast.application.LyricCastApplication
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metrox.viewmodel.ViewModelGraph

@DependencyGraph(AppScope::class)
internal interface AppGraph : ViewModelGraph {

    fun inject(application: LyricCastApplication)

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides application: Application): AppGraph
    }
}
