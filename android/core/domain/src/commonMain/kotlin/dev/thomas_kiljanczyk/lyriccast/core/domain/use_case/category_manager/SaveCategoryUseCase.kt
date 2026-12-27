package dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.category_manager

import dev.thomas_kiljanczyk.lyriccast.common.helpers.UUIDv7
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.CategoriesRepository
import dev.thomas_kiljanczyk.lyriccast.core.domain.resources.Res
import dev.thomas_kiljanczyk.lyriccast.core.domain.resources.category_manager_save_failed
import dev.thomas_kiljanczyk.lyriccast.core.model.Category
import dev.thomas_kiljanczyk.lyriccast.core.model.SaveCategoryResult
import dev.thomas_kiljanczyk.lyriccast.core.model.UiText
import dev.zacsweers.metro.Inject
import kotlin.uuid.Uuid

@Inject
class SaveCategoryUseCase(
    private val categoriesRepository: CategoriesRepository
) {
    suspend operator fun invoke(
        name: String,
        colorValue: Int,
        categoryId: Uuid?
    ): SaveCategoryResult {
        return try {
            val category = Category(
                name = name.trim().uppercase(),
                color = colorValue,
                id = categoryId ?: UUIDv7.randomUUID()
            )

            categoriesRepository.upsertCategory(category)
            SaveCategoryResult.Success(category)
        } catch (e: Exception) {
            SaveCategoryResult.Error(
                e.message?.let { UiText.DynamicString(it) }
                    ?: UiText.StringResource(Res.string.category_manager_save_failed)
            )
        }
    }
}
