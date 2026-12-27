package dev.thomas_kiljanczyk.lyriccast.core.database

import android.content.Context
import androidx.room3.Room

fun createDatabase(context: Context, name: String): LyricCastDatabase =
    Room.databaseBuilder<LyricCastDatabase>(context, name).buildLyricCastDatabase()
