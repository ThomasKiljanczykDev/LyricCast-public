package dev.thomas_kiljanczyk.lyriccast.core.database

import android.content.Context
import androidx.room.Room

fun openDatabase(context: Context, name: String): LyricCastDatabase =
    Room.databaseBuilder(context, LyricCastDatabase::class.java, name).build()
