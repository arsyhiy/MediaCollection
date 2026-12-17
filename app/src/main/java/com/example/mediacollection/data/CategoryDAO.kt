package com.example.mediacollection.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Query("SELECT * FROM categories ORDER BY name COLLATE NOCASE")
    fun getAllCategories(): Flow<List<Category>>

    @Insert
    suspend fun insertCategory(category: Category)

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM categories
            WHERE name = :name COLLATE NOCASE
        )
    """)
    suspend fun categoryExists(name: String): Boolean
}