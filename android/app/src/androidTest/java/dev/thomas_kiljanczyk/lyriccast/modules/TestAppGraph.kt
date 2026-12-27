package dev.thomas_kiljanczyk.lyriccast.modules

import android.app.Application
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.CategoriesRepository
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SetlistsRepository
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SongsRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metrox.viewmodel.ViewModelGraph

@DependencyGraph(AppScope::class)
internal interface TestAppGraph : ViewModelGraph {
    val songsRepository: SongsRepository
    val categoriesRepository: CategoriesRepository
    val setlistsRepository: SetlistsRepository

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides application: Application): TestAppGraph
    }
}
