package dev.thomas_kiljanczyk.lyriccast.core.database.model

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import dev.thomas_kiljanczyk.lyriccast.common.helpers.UUIDv7
import dev.thomas_kiljanczyk.lyriccast.core.model.Song
import kotlin.uuid.Uuid

@Entity(
    tableName = "lyrics_sections",
    foreignKeys = [
        ForeignKey(
            entity = SongEntity::class,
            parentColumns = ["id"],
            childColumns = ["songId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["songId"])]
)
data class LyricsSectionEntity(
    @PrimaryKey
    val id: Uuid = UUIDv7.randomUUID(),
    val songId: Uuid,
    val name: String,
    val text: String,
    val orderIndex: Int
) {
    fun toGenericModel(): Song.LyricsSection {
        return Song.LyricsSection(
            name = name,
            text = text
        )
    }
}
