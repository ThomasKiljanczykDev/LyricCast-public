package dev.thomas_kiljanczyk.lyriccast.core.data_test.di

import dev.thomas_kiljanczyk.lyriccast.common.di.Dispatcher
import dev.thomas_kiljanczyk.lyriccast.common.di.LyricCastDispatchers
import dev.thomas_kiljanczyk.lyriccast.core.data.di.DataTransferModule
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.CategoriesRepository
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.DataTransferRepository
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SetlistsRepository
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SongsRepository
import dev.thomas_kiljanczyk.lyriccast.core.data_test.repository.DataTransferRepositoryFakeImpl
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(AppScope::class, replaces = [DataTransferModule::class])
object TestDataTransferModule {
    @Provides
    @SingleIn(AppScope::class)
    fun dataTransferRepository(
        songsRepository: SongsRepository,
        setlistsRepository: SetlistsRepository,
        categoriesRepository: CategoriesRepository,
        @Dispatcher(LyricCastDispatchers.Default) defaultDispatcher: CoroutineDispatcher
    ): DataTransferRepository = DataTransferRepositoryFakeImpl(
        songsRepository,
        setlistsRepository,
        categoriesRepository,
        defaultDispatcher
    )
}
