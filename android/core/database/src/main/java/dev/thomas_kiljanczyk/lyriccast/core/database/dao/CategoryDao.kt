package dev.thomas_kiljanczyk.lyriccast.core.database.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import dev.thomas_kiljanczyk.lyriccast.core.database.model.CategoryEntity
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategory(id: Uuid): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(categories: List<CategoryEntity>)

    @Query("DELETE FROM categories WHERE id IN (:categoryIds)")
    suspend fun deleteCategories(categoryIds: Collection<Uuid>)

    @Query("DELETE FROM categories")
    suspend fun deleteAllCategories()

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)
}
