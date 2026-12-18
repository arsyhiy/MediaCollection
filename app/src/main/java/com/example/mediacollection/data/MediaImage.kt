package com.example.mediacollection.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "media_images",
    foreignKeys = [
        ForeignKey(
            entity = Media::class,
            parentColumns = ["id"],
            childColumns = ["mediaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("mediaId")]
)
data class MediaImage(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val mediaId: Int,
    val uri: String,
    val position: Int
)