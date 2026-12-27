package dev.thomas_kiljanczyk.lyriccast.common.zip

internal actual fun decodeCp437(bytes: ByteArray): String = String(bytes, charset("Cp437"))
