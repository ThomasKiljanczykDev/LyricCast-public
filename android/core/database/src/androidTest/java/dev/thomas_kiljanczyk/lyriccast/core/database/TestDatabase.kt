package dev.thomas_kiljanczyk.lyriccast.core.database

import android.content.Context

fun openDatabase(context: Context, name: String): LyricCastDatabase = createDatabase(context, name)
