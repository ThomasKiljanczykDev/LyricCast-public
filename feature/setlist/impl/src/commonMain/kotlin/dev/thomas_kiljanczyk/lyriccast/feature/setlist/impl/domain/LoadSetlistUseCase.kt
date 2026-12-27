
package dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.domain

import dev.thomas_kiljanczyk.lyriccast.common.logging.Logger
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SetlistsRepository
import dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.setlist_editor.GetSongsByIdsUseCase
import dev.thomas_kiljanczyk.lyriccast.core.model.SongItem
import dev.thomas_kiljanczyk.lyriccast.core.model.UiText
import dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.model.LoadSetlistResult
import dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.model.SetlistSongItem
import dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.resources.Res
import dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.resources.setlist_editor_load_failed
import dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.resources.setlist_editor_setlist_not_found
import dev.zacsweers.metro.Inject
import kotlin.uuid.Uuid

@Inject
class LoadSetlistUseCase(
    private val setlistsRepository: SetlistsRepository,
    private val getSongsByIdsUseCase: GetSongsByIdsUseCase
) {
    private companion object {
        val logger = Logger("LoadSetlistUseCase")
    }

    suspend operator fun invoke(
        setlistId: Uuid
    ): LoadSetlistResult {
        return try {
            val setlist = setlistsRepository.getSetlist(setlistId)
                ?: return LoadSetlistResult.Error(
                    UiText.StringResource(Res.string.setlist_editor_setlist_not_found)
                )

            logger.fine("Loaded setlist: $setlist")

            val songIds = setlist.presentation.map { it.id }
            val songs = getSongsByIdsUseCase(songIds)

            val setlistSongItems = songs.map { song ->
                SetlistSongItem(SongItem.fromSong(song))
            }

            LoadSetlistResult.Success(
                setlist = setlist,
                setlistSongItems = setlistSongItems
            )
        } catch (e: Exception) {
            logger.error("Failed to load setlist", e)
            LoadSetlistResult.Error(
                e.message?.let { UiText.DynamicString(it) }
                    ?: UiText.StringResource(Res.string.setlist_editor_load_failed)
            )
        }
    }
}
