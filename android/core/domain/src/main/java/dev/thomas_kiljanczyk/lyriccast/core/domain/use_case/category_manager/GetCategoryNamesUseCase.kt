package dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.category_manager

import dev.thomas_kiljanczyk.lyriccast.core.data.repository.CategoriesRepository
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Use case for retrieving category names.
 * Optimized to return only the category names instead of full category objects.
 */
@Inject
class GetCategoryNamesUseCase(
    private val categoriesRepository: CategoriesRepository
) {
    operator fun invoke(): Flow<Set<String>> =
        categoriesRepository.getAllCategories()
            .map { categories -> categories.map { it.name }.toSet() }
}
