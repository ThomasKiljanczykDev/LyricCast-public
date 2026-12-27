package dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.main

import dev.thomas_kiljanczyk.lyriccast.common.helpers.logError
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SetlistsRepository
import dev.thomas_kiljanczyk.lyriccast.core.domain.resources.Res
import dev.thomas_kiljanczyk.lyriccast.core.domain.resources.delete_setlists_failed
import dev.thomas_kiljanczyk.lyriccast.core.model.DeleteSetlistsResult
import dev.thomas_kiljanczyk.lyriccast.core.model.UiText
import dev.zacsweers.metro.Inject
import kotlin.uuid.Uuid

@Inject
class DeleteSetlistsUseCase(
    private val setlistsRepository: SetlistsRepository
) {
    private companion object {
        const val TAG = "DeleteSetlistsUseCase"
    }

    suspend operator fun invoke(
        setlistIds: List<Uuid>
    ): DeleteSetlistsResult {
        if (setlistIds.isEmpty()) {
            return DeleteSetlistsResult.Success(0)
        }

        return try {
            setlistsRepository.deleteSetlists(setlistIds)
            DeleteSetlistsResult.Success(setlistIds.size)
        } catch (e: Exception) {
            logError(TAG, "Failed to delete setlists", e)
            DeleteSetlistsResult.Error(
                e.message?.let { UiText.DynamicString(it) }
                    ?: UiText.StringResource(Res.string.delete_setlists_failed)
            )
        }
    }
}
