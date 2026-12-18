
package com.example.mediacollection.ui

import android.net.Uri
import android.widget.ImageView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaDetailScreen(
    viewModel: MediaViewModel,
    mediaId: Int,
    onBack: () -> Unit
) {
    val item by viewModel
        .getMediaWithImages(mediaId)
        .collectAsStateWithLifecycle(initialValue = null)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(item?.media?.title ?: "Media")
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Назад")
                    }
                }
            )
        }
    ) { padding ->
        if (item == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = item!!.media.title,
                    style = MaterialTheme.typography.headlineSmall
                )

                if (item!!.media.description.isNotBlank()) {
                    Text(
                        text = item!!.media.description,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                Text(
                    text = "Фотографии",
                    style = MaterialTheme.typography.titleMedium
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = item!!.images.sortedBy { it.position },
                        key = { it.id }
                    ) { image ->
                        AndroidView(
                            factory = { context ->
                                ImageView(context).apply {
                                    scaleType =
                                        ImageView.ScaleType.FIT_CENTER
                                }
                            },
                            update = { imageView ->
                                imageView.setImageURI(
                                    Uri.fromFile(File(image.uri))
                                )
                            },
                            modifier = Modifier
                                .width(280.dp)
                                .height(280.dp)
                        )
                    }
                }
            }
        }
    }
}
