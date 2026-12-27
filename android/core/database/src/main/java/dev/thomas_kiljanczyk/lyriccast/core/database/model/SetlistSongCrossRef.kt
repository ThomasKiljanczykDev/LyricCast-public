package dev.thomas_kiljanczyk.lyriccast.core.database.model

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import kotlin.uuid.Uuid

@Entity(
    tableName = "setlist_songs",
    primaryKeys = ["setlistId", "songId", "position"],
    foreignKeys = [
        ForeignKey(
            entity = SetlistEntity::class,
            parentColumns = ["id"],
            childColumns = ["setlistId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SongEntity::class,
            parentColumns = ["id"],
            childColumns = ["songId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["setlistId"]),
        Index(value = ["songId"])
    ]
)
data class SetlistSongCrossRef(
    val setlistId: Uuid,
    val songId: Uuid,
    val position: Int
)
