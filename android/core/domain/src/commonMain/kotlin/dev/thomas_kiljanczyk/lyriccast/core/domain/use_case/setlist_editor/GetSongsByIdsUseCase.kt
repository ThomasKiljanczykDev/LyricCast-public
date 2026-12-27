package dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.setlist_editor

import dev.thomas_kiljanczyk.lyriccast.common.logging.Logger
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SongsRepository
import dev.thomas_kiljanczyk.lyriccast.core.model.Song
import dev.zacsweers.metro.Inject
import kotlin.uuid.Uuid

@Inject
class GetSongsByIdsUseCase(
    private val songsRepository: SongsRepository
) {
    private companion object {
        val logger = Logger("GetSongsByIdsUseCase")
    }

    suspend operator fun invoke(songIds: List<Uuid>): List<Song> {
        return try {
            val songs = songIds.mapNotNull { songId ->
                val song = songsRepository.getSong(songId)
                if (song == null) {
                    logger.warning("Song with ID $songId not found")
                }
                song
            }
            songs
        } catch (e: Exception) {
            logger.error("Failed to retrieve songs by IDs", e)
            emptyList()
        }
    }
}
