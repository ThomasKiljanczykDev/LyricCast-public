package dev.thomas_kiljanczyk.lyriccast.core.database.di

import android.content.Context
import dev.thomas_kiljanczyk.lyriccast.core.database.LyricCastDatabase
import dev.thomas_kiljanczyk.lyriccast.core.database.createDatabase
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(AppScope::class)
object DatabaseModule {

    @Provides
    @SingleIn(AppScope::class)
    fun provideLyricCastDatabase(context: Context): LyricCastDatabase = createDatabase(context, "lyriccast_database")
}
