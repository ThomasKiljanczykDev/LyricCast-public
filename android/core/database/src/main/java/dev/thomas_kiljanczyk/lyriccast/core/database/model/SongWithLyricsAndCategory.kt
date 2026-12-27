package dev.thomas_kiljanczyk.lyriccast.core.database.model

import androidx.room3.Embedded
import androidx.room3.Relation
import dev.thomas_kiljanczyk.lyriccast.core.model.Song

data class SongWithLyricsAndCategory(
    @Embedded val song: SongEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["songId"]
    )
    val lyricsSections: List<LyricsSectionEntity>,
    @Relation(
        parentColumns = ["categoryId"],
        entityColumns = ["id"]
    )
    val category: CategoryEntity?
) {
    fun toGenericModel(): Song {
        val sortedLyrics = lyricsSections.sortedBy { it.orderIndex }
        return Song(
            id = song.id,
            title = song.title,
            lyrics = sortedLyrics.map { it.toGenericModel() },
            presentation = song.presentation,
            category = category?.toGenericModel()
        )
    }
}
