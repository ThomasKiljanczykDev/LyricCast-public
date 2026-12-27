package dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.setlist_editor

import dev.thomas_kiljanczyk.lyriccast.common.helpers.logError
import dev.thomas_kiljanczyk.lyriccast.common.helpers.logWarning
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SongsRepository
import dev.thomas_kiljanczyk.lyriccast.core.model.Song
import dev.zacsweers.metro.Inject
import kotlin.uuid.Uuid

@Inject
class GetSongsByIdsUseCase(
    private val songsRepository: SongsRepository
) {
    private companion object {
        const val TAG = "GetSongsByIdsUseCase"
    }

    suspend operator fun invoke(songIds: List<Uuid>): List<Song> {
        return try {
            val songs = songIds.mapNotNull { songId ->
                val song = songsRepository.getSong(songId)
                if (song == null) {
                    logWarning(TAG, "Song with ID $songId not found")
                }
                song
            }
            songs
        } catch (e: Exception) {
            logError(TAG, "Failed to retrieve songs by IDs", e)
            emptyList()
        }
    }
}
