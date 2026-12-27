package dev.thomas_kiljanczyk.lyriccast.core.database.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import dev.thomas_kiljanczyk.lyriccast.core.model.Setlist
import kotlin.uuid.Uuid

@Entity(tableName = "setlists")
data class SetlistEntity(
    @PrimaryKey
    val id: Uuid,
    val name: String
) {
    constructor(setlist: Setlist) : this(
        id = setlist.id,
        name = setlist.name
    )
}
