package dev.thomas_kiljanczyk.lyriccast.core.database.model

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import dev.thomas_kiljanczyk.lyriccast.core.model.Song
import kotlin.uuid.Uuid

@Entity(
    tableName = "songs",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["categoryId"])]
)
data class SongEntity(
    @PrimaryKey
    val id: Uuid,
    val title: String,
    val categoryId: Uuid?,
    val presentation: List<String>
) {
    constructor(song: Song) : this(
        id = song.id,
        title = song.title,
        categoryId = song.category?.id,
        presentation = song.presentation
    )
}
