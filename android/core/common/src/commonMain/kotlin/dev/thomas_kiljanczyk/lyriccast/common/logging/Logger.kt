package dev.thomas_kiljanczyk.lyriccast.common.logging

enum class LogLevel {
    FINE,
    INFO,
    WARNING,
    SEVERE
}

/** Writes to logcat on Android and `java.util.logging` on the JVM. */
class Logger(private val name: String) {
    fun fine(message: String) = writeLog(name, LogLevel.FINE, message, null)

    fun info(message: String, throwable: Throwable? = null) = writeLog(name, LogLevel.INFO, message, throwable)

    fun warning(message: String, throwable: Throwable? = null) = writeLog(name, LogLevel.WARNING, message, throwable)

    fun error(message: String, throwable: Throwable? = null) = writeLog(name, LogLevel.SEVERE, message, throwable)
}

internal expect fun writeLog(name: String, level: LogLevel, message: String, throwable: Throwable?)
