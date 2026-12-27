package dev.thomas_kiljanczyk.lyriccast.core.database

import java.io.File

private fun file(name: String) = File(System.getProperty("java.io.tmpdir"), "lyriccast-$name.db")

fun openTestDatabase(name: String): LyricCastDatabase {
    deleteTestDatabase(name)
    return createDatabase(file(name).path)
}

fun deleteTestDatabase(name: String) {
    listOf("", "-wal", "-shm", ".lck").forEach { File(file(name).path + it).delete() }
}
