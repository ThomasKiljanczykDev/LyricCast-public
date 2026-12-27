package dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.main

import dev.thomas_kiljanczyk.lyriccast.common.helpers.logError
import dev.thomas_kiljanczyk.lyriccast.common.helpers.logWarning
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SetlistsRepository
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SongsRepository
import dev.thomas_kiljanczyk.lyriccast.core.domain.resources.Res
import dev.thomas_kiljanczyk.lyriccast.core.domain.resources.delete_songs_failed
import dev.thomas_kiljanczyk.lyriccast.core.model.DeleteSongsResult
import dev.thomas_kiljanczyk.lyriccast.core.model.UiText
import dev.zacsweers.metro.Inject
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.first

@Inject
class DeleteSongsUseCase(
    private val songsRepository: SongsRepository,
    private val setlistsRepository: SetlistsRepository
) {
    private companion object {
        const val TAG = "DeleteSongsUseCase"
    }

    suspend operator fun invoke(
        songIds: List<Uuid>
    ): DeleteSongsResult {
        if (songIds.isEmpty()) {
            return DeleteSongsResult.Success(0)
        }

        return try {
            val songsInUse = checkSongsInUse(songIds)
            if (songsInUse.isNotEmpty()) {
                return DeleteSongsResult.SongsInUse(songsInUse)
            }

            songsRepository.deleteSongs(songIds)
            DeleteSongsResult.Success(songIds.size)
        } catch (e: Exception) {
            logError(TAG, "Failed to delete songs", e)
            DeleteSongsResult.Error(
                e.message?.let { UiText.DynamicString(it) }
                    ?: UiText.StringResource(Res.string.delete_songs_failed)
            )
        }
    }

    private suspend fun checkSongsInUse(songIds: List<Uuid>): List<Uuid> {
        return try {
            val allSetlists = setlistsRepository.getAllSetlists().first()
            val usedSongIds = allSetlists.flatMap { setlist ->
                setlist.presentation.map { it.id }
            }.toSet()
            songIds.filter { songId -> songId in usedSongIds }
        } catch (e: Exception) {
            logWarning(TAG, "Failed to check song usage, assuming none are in use", e)
            // If we can't check usage, assume none are in use to avoid blocking deletion
            // The actual deletion will fail safely at the repository level if there are constraints
            emptyList()
        }
    }
}
