package dev.thomas_kiljanczyk.lyriccast.core.model

import dev.thomas_kiljanczyk.lyriccast.common.helpers.UUIDv7
import kotlin.uuid.Uuid

data class Setlist(
    var id: Uuid = UUIDv7.randomUUID(),
    var name: String,
    var presentation: List<Song>
)
