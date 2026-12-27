package dev.thomas_kiljanczyk.lyriccast.common.helpers

import java.util.logging.Level
import java.util.logging.Logger

actual fun logDebug(tag: String, message: String) {
    Logger.getLogger(tag).fine(message)
}

actual fun logError(tag: String, message: String, error: Throwable?) {
    Logger.getLogger(tag).log(Level.SEVERE, message, error)
}

actual fun logWarning(tag: String, message: String, error: Throwable?) {
    Logger.getLogger(tag).log(Level.WARNING, message, error)
}
