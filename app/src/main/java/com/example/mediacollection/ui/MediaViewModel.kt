package com.example.mediacollection.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import com.example.mediacollection.data.Category
import com.example.mediacollection.data.CategoryDao
import com.example.mediacollection.data.Media
import com.example.mediacollection.data.MediaDAO

class MediaViewModel(
    private val mediaDao: MediaDAO,
    private val categoryDao: CategoryDao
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

    fun selectCategory(id: Int?) {
        _selectedCategoryId.value = id
    }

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

    fun addMedia(
        title: String,
        description: String
    ) {
        val normalizedTitle = title.trim()
        val normalizedDescription = description.trim()

        if (normalizedTitle.isBlank()) return

        viewModelScope.launch {
            val selectedId = selectedCategoryId.value

            val categoryId = when (selectedId) {
                null, UNCATEGORIZED_ID -> null
                else -> selectedId
            }

            mediaDao.insertMedia(
                Media(
                    title = normalizedTitle,
                    description = normalizedDescription,
                    categoryId = categoryId
                )
            )
        }
    }

    fun updateMedia(media: Media) {
        viewModelScope.launch {
            mediaDao.updateMedia(media)
        }
    }

    fun deleteMedia(media: Media) {
        viewModelScope.launch {
            mediaDao.deleteMedia(media)
        }
    }
}