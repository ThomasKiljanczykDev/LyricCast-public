package dev.thomas_kiljanczyk.lyriccast.core.database.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import dev.thomas_kiljanczyk.lyriccast.core.model.Category
import kotlin.uuid.Uuid

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey
    val id: Uuid,
    val name: String,
    val color: Int?
) {
    constructor(category: Category) : this(
        id = category.id,
        name = category.name,
        color = category.color
    )

    fun toGenericModel(): Category {
        return Category(
            id = id,
            name = name,
            color = color
        )
    }
}
