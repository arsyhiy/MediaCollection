package com.example.mediacollection.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        Media::class,
        Category::class,
        MediaImage::class
    ],
    version = 5,
    exportSchema = false
)
abstract class MediaDatabase : RoomDatabase() {
    abstract fun mediaDao(): MediaDAO
    abstract fun categoryDao(): CategoryDao
}