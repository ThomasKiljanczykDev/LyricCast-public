package dev.thomas_kiljanczyk.lyriccast.core.database

import androidx.room3.Room

fun createDatabase(path: String): LyricCastDatabase =
    Room.databaseBuilder<LyricCastDatabase>(path).buildLyricCastDatabase()
