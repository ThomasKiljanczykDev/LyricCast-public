package dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.setlist_editor

import android.util.Log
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
                    Log.w(TAG, "Song with ID $songId not found")
                }
                song
            }
            songs
        } catch (e: Exception) {
            Log.e(TAG, "Failed to retrieve songs by IDs", e)
            emptyList()
        }
    }
}
