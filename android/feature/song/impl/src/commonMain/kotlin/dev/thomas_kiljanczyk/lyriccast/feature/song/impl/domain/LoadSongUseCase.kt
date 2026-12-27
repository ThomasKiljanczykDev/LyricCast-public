
package dev.thomas_kiljanczyk.lyriccast.feature.song.impl.domain

import dev.thomas_kiljanczyk.lyriccast.common.helpers.logDebug
import dev.thomas_kiljanczyk.lyriccast.common.helpers.logError
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SongsRepository
import dev.thomas_kiljanczyk.lyriccast.core.model.UiText
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.model.LoadSongResult
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.resources.Res
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.resources.song_editor_load_failed
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.resources.song_editor_song_not_found
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.ui.song_editor.LyricsSection
import dev.zacsweers.metro.Inject
import kotlin.uuid.Uuid

@Inject
class LoadSongUseCase(
    private val songsRepository: SongsRepository
) {
    private companion object {
        const val TAG = "LoadSongUseCase"
    }

    suspend operator fun invoke(songId: Uuid): LoadSongResult {
        return try {
            val song = songsRepository.getSong(songId)
                ?: return LoadSongResult.Error(
                    UiText.StringResource(Res.string.song_editor_song_not_found)
                )

            logDebug(TAG, "Loaded song: $song")

            val sections = song.presentation.map { sectionName ->
                val content = song.lyricsMap[sectionName] ?: ""
                LyricsSection(name = sectionName, content = content)
            }

            LoadSongResult.Success(
                song = song,
                sections = sections
            )
        } catch (e: Exception) {
            logError(TAG, "Failed to load song", e)
            LoadSongResult.Error(
                e.message?.let { UiText.DynamicString(it) }
                    ?: UiText.StringResource(Res.string.song_editor_load_failed)
            )
        }
    }
}
