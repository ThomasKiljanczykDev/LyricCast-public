package dev.thomas_kiljanczyk.lyriccast.common.helpers

import android.util.Log

actual fun logDebug(tag: String, message: String) {
    Log.d(tag, message)
}

actual fun logError(tag: String, message: String, error: Throwable?) {
    Log.e(tag, message, error)
}

actual fun logWarning(tag: String, message: String, error: Throwable?) {
    Log.w(tag, message, error)
}
