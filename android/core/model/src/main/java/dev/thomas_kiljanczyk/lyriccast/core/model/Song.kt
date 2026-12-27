package dev.thomas_kiljanczyk.lyriccast.core.model

import dev.thomas_kiljanczyk.lyriccast.common.helpers.UUIDv7
import kotlin.uuid.Uuid

data class Song(
    var id: Uuid = UUIDv7.randomUUID(),
    var title: String,
    var lyrics: List<LyricsSection>,
    var presentation: List<String>,
    var category: Category? = null
) {

    data class LyricsSection(
        var name: String,
        var text: String
    )

    val lyricsMap: Map<String, String> = lyrics.associate { it.name to it.text }

    val lyricsList: List<String> = presentation.map { lyricsMap[it]!! }

    constructor() : this(
        id = UUIDv7.randomUUID(),
        title = "", lyrics = listOf(),
        presentation = listOf(),
        category = null
    )
}
