package dev.thomas_kiljanczyk.lyriccast.core.database

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

fun createDatabase(context: Context, name: String): LyricCastDatabase =
    Room.databaseBuilder<LyricCastDatabase>(context, name)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
