package dev.thomas_kiljanczyk.lyriccast.core.model

import kotlin.uuid.Uuid

sealed class DeleteSongsResult {
    data class Success(val deletedCount: Int) : DeleteSongsResult()
    data class SongsInUse(val songIds: List<Uuid>) : DeleteSongsResult()
    data class Error(val message: UiText) : DeleteSongsResult()
}
