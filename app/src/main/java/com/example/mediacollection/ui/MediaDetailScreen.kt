package com.example.mediacollection.ui

import android.net.Uri
import android.widget.ImageView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
                title = {},
                navigationIcon = {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = onBack) {
                            Text("Back")
                        }
                        HorizontalDivider()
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

            val images = item!!.images.sortedBy { it.position }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Title
                Text(
                    text = item!!.media.title,
                    style = MaterialTheme.typography.headlineSmall
                )

                // Photos
                images.forEach { image ->

                    AndroidView(
                        factory = { context ->
                            ImageView(context).apply {
                                scaleType = ImageView.ScaleType.FIT_CENTER
                            }
                        },
                        update = { imageView ->
                            imageView.setImageURI(
                                Uri.fromFile(File(image.uri))
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp, max = 450.dp)
                    )
                }

                // Description
                if (item!!.media.description.isNotBlank()) {
                    Text(
                        text = item!!.media.description,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}
