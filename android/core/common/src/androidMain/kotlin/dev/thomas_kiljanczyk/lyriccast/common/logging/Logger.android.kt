package dev.thomas_kiljanczyk.lyriccast.common.logging

import android.util.Log

// java.util.logging on Android drops FINE and cuts tags to their last 23 characters; Log keeps both.
internal actual fun writeLog(name: String, level: LogLevel, message: String, throwable: Throwable?) {
    when (level) {
        LogLevel.FINE -> Log.d(name, message, throwable)
        LogLevel.INFO -> Log.i(name, message, throwable)
        LogLevel.WARNING -> Log.w(name, message, throwable)
        LogLevel.SEVERE -> Log.e(name, message, throwable)
    }
}
