package dev.thomas_kiljanczyk.lyriccast.common.helpers

import kotlin.uuid.Uuid

object UUIDv7 {
    fun randomUUID(): Uuid = Uuid.generateV7()
}
