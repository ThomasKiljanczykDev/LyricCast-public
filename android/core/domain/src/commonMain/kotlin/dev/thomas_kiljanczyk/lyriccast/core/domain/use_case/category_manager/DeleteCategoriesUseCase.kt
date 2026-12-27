package dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.category_manager

import dev.thomas_kiljanczyk.lyriccast.common.helpers.logError
import dev.thomas_kiljanczyk.lyriccast.common.helpers.logWarning
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.CategoriesRepository
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SongsRepository
import dev.thomas_kiljanczyk.lyriccast.core.domain.resources.Res
import dev.thomas_kiljanczyk.lyriccast.core.domain.resources.category_manager_delete_failed
import dev.thomas_kiljanczyk.lyriccast.core.model.DeleteCategoriesResult
import dev.thomas_kiljanczyk.lyriccast.core.model.UiText
import dev.zacsweers.metro.Inject
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.first

@Inject
class DeleteCategoriesUseCase(
    private val categoriesRepository: CategoriesRepository,
    private val songsRepository: SongsRepository
) {
    suspend operator fun invoke(
        categoryIds: List<Uuid>
    ): DeleteCategoriesResult {
        if (categoryIds.isEmpty()) {
            return DeleteCategoriesResult.Success(0)
        }

        return try {
            categoriesRepository.deleteCategories(categoryIds)
            DeleteCategoriesResult.Success(categoryIds.size)
        } catch (e: Exception) {
            logError("DeleteCategoriesUseCase", "Failed to delete categories", e)
            DeleteCategoriesResult.Error(
                e.message?.let { UiText.DynamicString(it) }
                    ?: UiText.StringResource(Res.string.category_manager_delete_failed)
            )
        }
    }

    private suspend fun checkCategoriesInUse(categoryIds: List<Uuid>): List<Uuid> {
        return try {
            val allSongs = songsRepository.getAllSongs().first()
            val usedCategoryIds = allSongs.mapNotNull { song -> song.category?.id }.toSet()
            categoryIds.filter { categoryId -> categoryId in usedCategoryIds }
        } catch (e: Exception) {
            logWarning("DeleteCategoriesUseCase", "Failed to check category usage, assuming none are in use", e)
            // If we can't check usage, assume none are in use to avoid blocking deletion
            // The actual deletion will fail safely at the repository level if there are constraints
            emptyList()
        }
    }
}
