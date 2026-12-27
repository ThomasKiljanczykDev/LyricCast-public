package dev.thomas_kiljanczyk.lyriccast.core.data.repository

/** The stages of an import, in the order they are reported. */
enum class ImportProgress {
    IMPORTING_CATEGORIES,
    IMPORTING_SONGS,
    IMPORTING_SETLISTS,
    FINISHING
}
