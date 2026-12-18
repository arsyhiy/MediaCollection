
package com.example.mediacollection.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mediacollection.data.Category
import com.example.mediacollection.data.CategoryDao
import com.example.mediacollection.data.Media
import com.example.mediacollection.data.MediaDAO
import com.example.mediacollection.data.MediaWithImages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class MediaViewModel(
    private val mediaDao: MediaDAO,
    private val categoryDao: CategoryDao,
    private val context: Context
) : ViewModel() {

    companion object {
        const val UNCATEGORIZED_ID = -1
    }

    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    val selectedCategoryId = _selectedCategoryId.asStateFlow()

    val categories = categoryDao.getAllCategories().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Выбранная категория

    fun selectCategory(id: Int?) {
        _selectedCategoryId.value = id
    }

    // Получение обычного списка Media

    @OptIn(ExperimentalCoroutinesApi::class)
    val media = selectedCategoryId
        .flatMapLatest { categoryId ->
            when (categoryId) {
                null -> mediaDao.getAllMedia()
                UNCATEGORIZED_ID ->
                    mediaDao.getUncategorizedMedia()
                else ->
                    mediaDao.getMediaByCategory(categoryId)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Получение Media вместе с фотографиями

    @OptIn(ExperimentalCoroutinesApi::class)
    val mediaWithImages = selectedCategoryId
        .flatMapLatest { categoryId ->
            when (categoryId) {
                null -> mediaDao.getAllMediaWithImages()
                UNCATEGORIZED_ID ->
                    mediaDao.getUncategorizedMediaWithImages()
                else ->
                    mediaDao.getMediaByCategoryWithImages(categoryId)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Получение одной записи вместе с фотографиями

    fun getMediaWithImages(mediaId: Int) =
        mediaDao.getMediaWithImagesById(mediaId)

    // Создание категории

    fun addCategory(name: String) {
        val normalizedName = name.trim()

        if (normalizedName.isBlank()) return

        viewModelScope.launch {
            if (!categoryDao.categoryExists(normalizedName)) {
                categoryDao.insertCategory(
                    Category(name = normalizedName)
                )
            }
        }
    }

    // Создание Media вместе с фотографиями

    fun addMedia(
        title: String,
        description: String,
        imageUris: List<Uri>,
        onSaved: () -> Unit,
        onError: (String) -> Unit
    ) {
        val normalizedTitle = title.trim()
        val normalizedDescription = description.trim()

        if (normalizedTitle.isBlank()) return

        viewModelScope.launch {
            val copiedFiles = mutableListOf<File>()

            try {
                val selectedId = selectedCategoryId.value

                val categoryId = when (selectedId) {
                    null, UNCATEGORIZED_ID -> null
                    else -> selectedId
                }

                val savedPaths = withContext(Dispatchers.IO) {
                    val directory = File(
                        context.filesDir,
                        "media_images"
                    )

                    if (!directory.exists() && !directory.mkdirs()) {
                        throw IllegalStateException(
                            "Не удалось создать папку для фотографий"
                        )
                    }

                    imageUris.map { uri ->
                        val file = File(
                            directory,
                            "${UUID.randomUUID()}.jpg"
                        )

                        val input = context.contentResolver
                            .openInputStream(uri)
                            ?: throw IllegalStateException(
                                "Не удалось открыть изображение"
                            )

                        input.use { source ->
                            FileOutputStream(file).use { output ->
                                source.copyTo(output)
                            }
                        }

                        copiedFiles.add(file)

                        file.absolutePath
                    }
                }

                mediaDao.insertMediaWithImages(
                    media = Media(
                        title = normalizedTitle,
                        description = normalizedDescription,
                        categoryId = categoryId
                    ),
                    imageUris = savedPaths
                )

                onSaved()

            } catch (e: Exception) {
                withContext(Dispatchers.IO) {
                    copiedFiles.forEach { file ->
                        file.delete()
                    }
                }

                onError(
                    e.message ?: "Не удалось сохранить запись"
                )
            }
        }
    }

    // Изменение Media

    fun updateMedia(media: Media) {
        viewModelScope.launch {
            mediaDao.updateMedia(media)
        }
    }

    // Удаление Media вместе с фотографиями

    fun deleteMedia(media: Media) {
        viewModelScope.launch {
            try {
                val images = mediaDao.getImagesForMediaOnce(media.id)

                mediaDao.deleteMedia(media)

                withContext(Dispatchers.IO) {
                    images.forEach { image ->
                        File(image.uri).delete()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
