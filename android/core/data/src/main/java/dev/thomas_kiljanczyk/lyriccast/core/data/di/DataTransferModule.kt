package dev.thomas_kiljanczyk.lyriccast.core.data.di

import dev.thomas_kiljanczyk.lyriccast.common.di.Dispatcher
import dev.thomas_kiljanczyk.lyriccast.common.di.LyricCastDispatchers
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.DataTransferRepository
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.DataTransferRepositoryRoomImpl
import dev.thomas_kiljanczyk.lyriccast.core.database.dao.CategoryDao
import dev.thomas_kiljanczyk.lyriccast.core.database.dao.SetlistDao
import dev.thomas_kiljanczyk.lyriccast.core.database.dao.SongDao
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher

/** A container, not `@ContributesBinding`: the implementation inherits the interface from a base class. */
@BindingContainer
@ContributesTo(AppScope::class)
object DataTransferModule {
    @Provides
    @SingleIn(AppScope::class)
    fun dataTransferRepository(
        categoryDao: CategoryDao,
        songDao: SongDao,
        setlistDao: SetlistDao,
        @Dispatcher(LyricCastDispatchers.IO) ioDispatcher: CoroutineDispatcher,
        @Dispatcher(LyricCastDispatchers.Default) defaultDispatcher: CoroutineDispatcher
    ): DataTransferRepository =
        DataTransferRepositoryRoomImpl(categoryDao, songDao, setlistDao, ioDispatcher, defaultDispatcher)
}
