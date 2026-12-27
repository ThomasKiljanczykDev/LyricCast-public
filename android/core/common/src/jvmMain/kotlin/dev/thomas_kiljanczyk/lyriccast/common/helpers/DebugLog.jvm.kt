package dev.thomas_kiljanczyk.lyriccast.common.helpers

import java.util.logging.Logger

internal actual fun logDebug(tag: String, message: String) {
    Logger.getLogger(tag).fine(message)
}
