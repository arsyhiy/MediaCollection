package com.example.mediacollection.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDAO {

    @Query("SELECT * FROM media ORDER BY id DESC")
    fun getAllMedia(): Flow<List<Media>>

    @Query("""
        SELECT * FROM media
        WHERE categoryId IS NULL
        ORDER BY id DESC
    """)
    fun getUncategorizedMedia(): Flow<List<Media>>

    @Query("""
        SELECT * FROM media
        WHERE categoryId = :categoryId
        ORDER BY id DESC
    """)
    fun getMediaByCategory(categoryId: Int): Flow<List<Media>>

    @Insert
    suspend fun insertMedia(media: Media)

    @Update
    suspend fun updateMedia(media: Media)

    @Delete
    suspend fun deleteMedia(media: Media)
}