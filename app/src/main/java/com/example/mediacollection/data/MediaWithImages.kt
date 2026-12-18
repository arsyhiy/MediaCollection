
package com.example.mediacollection.data

import androidx.room.Embedded
import androidx.room.Relation

data class MediaWithImages(
    @Embedded
    val media: Media,

    @Relation(
        parentColumn = "id",
        entityColumn = "mediaId"
    )
    val images: List<MediaImage>
)
