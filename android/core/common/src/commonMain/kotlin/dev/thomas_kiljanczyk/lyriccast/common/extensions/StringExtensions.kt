package dev.thomas_kiljanczyk.lyriccast.common.extensions

import kotlin.uuid.Uuid

/** Strips accents, for matching. */
expect fun String.normalize(): String

fun String.toUuidOrNull(): Uuid? = Uuid.parseOrNull(this)
