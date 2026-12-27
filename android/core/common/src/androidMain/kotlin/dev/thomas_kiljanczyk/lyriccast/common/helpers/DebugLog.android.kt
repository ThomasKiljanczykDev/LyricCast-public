package dev.thomas_kiljanczyk.lyriccast.common.helpers

import android.util.Log

internal actual fun logDebug(tag: String, message: String) {
    Log.d(tag, message)
}
