package com.example.mediacollection.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        Media::class,
        Category::class
    ],
    version = 4,
    exportSchema = false
)
abstract class MediaDatabase : RoomDatabase() {

    abstract fun mediaDao(): MediaDAO

    abstract fun categoryDao(): CategoryDao
}