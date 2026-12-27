package dev.thomas_kiljanczyk.lyriccast.core.database

import android.content.Context
import androidx.test.core.app.ApplicationProvider

private val context get() = ApplicationProvider.getApplicationContext<Context>()

fun openDatabase(context: Context, name: String): LyricCastDatabase = createDatabase(context, name)

fun openTestDatabase(name: String): LyricCastDatabase {
    context.deleteDatabase(name)
    return createDatabase(context, name)
}

fun deleteTestDatabase(name: String) {
    context.deleteDatabase(name)
}
