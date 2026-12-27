package dev.thomas_kiljanczyk.lyriccast.core.database.di

import dev.thomas_kiljanczyk.lyriccast.core.database.LyricCastDatabase
import dev.thomas_kiljanczyk.lyriccast.core.database.dao.CategoryDao
import dev.thomas_kiljanczyk.lyriccast.core.database.dao.SetlistDao
import dev.thomas_kiljanczyk.lyriccast.core.database.dao.SongDao
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(AppScope::class)
object DaosModule {

    @Provides
    @SingleIn(AppScope::class)
    fun provideCategoryDao(database: LyricCastDatabase): CategoryDao = database.categoryDao()

    @Provides
    @SingleIn(AppScope::class)
    fun provideSongDao(database: LyricCastDatabase): SongDao = database.songDao()

    @Provides
    @SingleIn(AppScope::class)
    fun provideSetlistDao(database: LyricCastDatabase): SetlistDao = database.setlistDao()
}
