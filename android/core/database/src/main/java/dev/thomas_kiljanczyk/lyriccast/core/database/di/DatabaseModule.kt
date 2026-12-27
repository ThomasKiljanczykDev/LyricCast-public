package dev.thomas_kiljanczyk.lyriccast.core.database.di

import android.content.Context
import androidx.room.Room
import dev.thomas_kiljanczyk.lyriccast.core.database.LyricCastDatabase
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
    fun provideLyricCastDatabase(context: Context): LyricCastDatabase {
        return Room.databaseBuilder(
            context,
            LyricCastDatabase::class.java,
            "lyriccast_database"
        ).build()
    }
}
