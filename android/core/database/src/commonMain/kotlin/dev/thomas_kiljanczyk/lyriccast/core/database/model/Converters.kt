package dev.thomas_kiljanczyk.lyriccast.core.database.model

import androidx.room3.ColumnTypeConverter
import kotlin.uuid.Uuid

class Converters {
    @ColumnTypeConverter
    fun fromUUID(uuid: Uuid): String {
        return uuid.toString()
    }

    @ColumnTypeConverter
    fun toUUID(uuidString: String): Uuid {
        return Uuid.parse(uuidString)
    }

    @ColumnTypeConverter
    fun fromStringList(value: List<String>): String {
        return value.joinToString(separator = "|||")
    }

    @ColumnTypeConverter
    fun toStringList(value: String): List<String> {
        return if (value.isEmpty()) {
            emptyList()
        } else {
            value.split("|||")
        }
    }
}
