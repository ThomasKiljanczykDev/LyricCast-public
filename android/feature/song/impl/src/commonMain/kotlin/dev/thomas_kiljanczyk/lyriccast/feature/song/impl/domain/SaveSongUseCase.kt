
package dev.thomas_kiljanczyk.lyriccast.feature.song.impl.domain

import dev.thomas_kiljanczyk.lyriccast.common.helpers.UUIDv7
import dev.thomas_kiljanczyk.lyriccast.common.logging.Logger
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SongsRepository
import dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.song_editor.ValidateSongTitleUseCase
import dev.thomas_kiljanczyk.lyriccast.core.model.Category
import dev.thomas_kiljanczyk.lyriccast.core.model.CategoryItem
import dev.thomas_kiljanczyk.lyriccast.core.model.Song
import dev.thomas_kiljanczyk.lyriccast.core.model.UiText
import dev.thomas_kiljanczyk.lyriccast.core.model.enums.NameValidationState
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.model.SaveSongResult
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.resources.Res
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.resources.song_editor_enter_title
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.resources.song_editor_save_failed
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.resources.song_editor_sections_must_have_names
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.resources.song_editor_title_already_used
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.ui.song_editor.LyricsSection
import dev.zacsweers.metro.Inject
import kotlin.uuid.Uuid

@Inject
class SaveSongUseCase(
    private val songsRepository: SongsRepository,
    private val validateSongTitleUseCase: ValidateSongTitleUseCase
) {
    private companion object {
        val logger = Logger("SaveSongUseCase")
    }

    suspend operator fun invoke(
        songId: Uuid?,
        title: String,
        sections: List<LyricsSection>,
        category: CategoryItem?,
        existingTitles: Set<String>,
        currentTitle: String? = null
    ): SaveSongResult {
        return try {
            if (sections.any { it.name.isBlank() }) {
                return SaveSongResult.ValidationError(
                    UiText.StringResource(Res.string.song_editor_sections_must_have_names)
                )
            }

            val titleValidation = validateSongTitleUseCase(title, existingTitles, currentTitle)
            if (titleValidation != NameValidationState.VALID) {
                val errorMessage = when (titleValidation) {
                    NameValidationState.EMPTY -> UiText.StringResource(Res.string.song_editor_enter_title)

                    NameValidationState.ALREADY_IN_USE ->
                        UiText.StringResource(Res.string.song_editor_title_already_used)

                    NameValidationState.VALID ->
                        throw IllegalStateException("Unreachable: VALID title did not pass validation")
                }
                return SaveSongResult.ValidationError(errorMessage)
            }

            val presentation = sections.map { it.name }
            val lyricsMap = sections.groupBy { it.name }.map { (name, sectionList) ->
                Song.LyricsSection(name, sectionList.first().content)
            }

            val song = Song(
                id = songId ?: UUIDv7.randomUUID(),
                title = title,
                lyrics = lyricsMap,
                presentation = presentation,
                category = category?.let {
                    Category(
                        id = it.id,
                        name = it.name,
                        color = it.color
                    )
                }
            )

            songsRepository.upsertSong(song)
            SaveSongResult.Success(song)
        } catch (e: Exception) {
            logger.error("Failed to save song", e)
            SaveSongResult.Error(
                e.message?.let { UiText.DynamicString(it) }
                    ?: UiText.StringResource(Res.string.song_editor_save_failed)
            )
        }
    }
}
