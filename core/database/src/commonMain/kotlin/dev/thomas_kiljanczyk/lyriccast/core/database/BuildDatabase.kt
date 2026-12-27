package dev.thomas_kiljanczyk.lyriccast.core.database

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

internal fun RoomDatabase.Builder<LyricCastDatabase>.buildLyricCastDatabase(): LyricCastDatabase =
    setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
