package dev.thomas_kiljanczyk.lyriccast.common.helpers

expect fun logDebug(tag: String, message: String)

expect fun logError(tag: String, message: String, error: Throwable? = null)

expect fun logWarning(tag: String, message: String, error: Throwable? = null)
