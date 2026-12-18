
package com.example.mediacollection.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDAO {

    // Получение всех записей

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


    // Получение записей вместе с фотографиями

    @Transaction
    @Query("SELECT * FROM media ORDER BY id DESC")
    fun getAllMediaWithImages(): Flow<List<MediaWithImages>>

    @Transaction
    @Query("""
        SELECT * FROM media
        WHERE categoryId IS NULL
        ORDER BY id DESC
    """)
    fun getUncategorizedMediaWithImages(): Flow<List<MediaWithImages>>

    @Transaction
    @Query("""
        SELECT * FROM media
        WHERE categoryId = :categoryId
        ORDER BY id DESC
    """)
    fun getMediaByCategoryWithImages(
        categoryId: Int
    ): Flow<List<MediaWithImages>>

    @Transaction
    @Query("SELECT * FROM media WHERE id = :mediaId")
    fun getMediaWithImagesById(
        mediaId: Int
    ): Flow<MediaWithImages?>


    // Работа с фотографиями

    @Insert
    suspend fun insertImages(images: List<MediaImage>)

    @Query("""
        SELECT * FROM media_images
        WHERE mediaId = :mediaId
        ORDER BY position ASC
    """)
    fun getImagesForMedia(mediaId: Int): Flow<List<MediaImage>>

    @Query("""
        SELECT * FROM media_images
        WHERE mediaId = :mediaId
    """)
    suspend fun getImagesForMediaOnce(
        mediaId: Int
    ): List<MediaImage>


    // Создание записи вместе с фотографиями

    @Insert
    suspend fun insertMedia(media: Media): Long

    @Transaction
    suspend fun insertMediaWithImages(
        media: Media,
        imageUris: List<String>
    ) {
        val mediaId = insertMedia(media).toInt()

        if (imageUris.isNotEmpty()) {
            insertImages(
                imageUris.mapIndexed { index, uri ->
                    MediaImage(
                        mediaId = mediaId,
                        uri = uri,
                        position = index
                    )
                }
            )
        }
    }


    // Изменение и удаление записей

    @Update
    suspend fun updateMedia(media: Media)

    @Delete
    suspend fun deleteMedia(media: Media)
}
