package dev.thomas_kiljanczyk.lyriccast.common.logging

import java.util.logging.Level
import java.util.logging.Logger as JulLogger

internal actual fun writeLog(name: String, level: LogLevel, message: String, throwable: Throwable?) {
    val julLevel = when (level) {
        LogLevel.FINE -> Level.FINE
        LogLevel.INFO -> Level.INFO
        LogLevel.WARNING -> Level.WARNING
        LogLevel.SEVERE -> Level.SEVERE
    }
    JulLogger.getLogger(name).log(julLevel, message, throwable)
}
