package dev.thomas_kiljanczyk.lyriccast.common.zip

private const val UTF8_FLAG = 1 shl 11

/** Names without the UTF-8 flag are Cp437, as the ZIP specification says. */
internal fun decodeZipName(bytes: ByteArray, flags: Int): String =
    if (flags and UTF8_FLAG != 0) bytes.decodeToString() else decodeCp437(bytes)

internal expect fun decodeCp437(bytes: ByteArray): String
