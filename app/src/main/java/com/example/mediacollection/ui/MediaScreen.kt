package com.example.mediacollection.ui

import android.net.Uri
import android.widget.ImageView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mediacollection.data.MediaWithImages
import kotlinx.coroutines.launch
import java.io.File
import androidx.compose.ui.text.font.FontWeight
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaScreen(
    viewModel: MediaViewModel,
    onAddMedia: () -> Unit,
    onAddCategory: () -> Unit,
    onMediaClick: (Int) -> Unit
) {
    val media by viewModel.mediaWithImages.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val selectedCategoryId by
    viewModel.selectedCategoryId.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(
        initialValue = DrawerValue.Closed
    )
    val scope = rememberCoroutineScope()

    val currentTitle = when (selectedCategoryId) {
        null -> "Все записи"
        else -> categories
            .find { it.id == selectedCategoryId }
            ?.name ?: "Категория"
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            CategoryDrawer(
                categories = categories,
                selectedCategoryId = selectedCategoryId,
                onSelect = { id ->
                    viewModel.selectCategory(id)
                    scope.launch {
                        drawerState.close()
                    }
                },
                onAddCategory = {
                    scope.launch {
                        drawerState.close()
                    }
                    onAddCategory()
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(currentTitle)
                    },
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onAddMedia
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Добавить медиа"
                    )
                }
            }
        ) { padding ->
            if (media.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Записей пока нет",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = media,
                        key = { it.media.id }
                    ) { item ->
                        MediaItem(
                            item = item,
                            onClick = {
                                onMediaClick(item.media.id)
                            },
                            onDelete = {
                                viewModel.deleteMedia(item.media)
                            }
                        )
                    }
                }
            }
        }
    }
}

//@Composable
//fun MediaItem(
//    item: MediaWithImages,
//    onClick: () -> Unit,
//    onDelete: () -> Unit
//) {
//    Card(
//        modifier = Modifier
//            .fillMaxWidth()
//            .clickable(onClick = onClick)
//    ) {
//        Column {
//            val firstImage = item.images.minByOrNull {
//                it.position
//            }
//
//            if (firstImage != null) {
//                AndroidView(
//                    factory = { context ->
//                        ImageView(context).apply {
//                            scaleType = ImageView.ScaleType.CENTER_CROP
//                        }
//                    },
//                    update = { imageView ->
//                        imageView.setImageURI(
//                            Uri.fromFile(File(firstImage.uri))
//                        )
//                    },
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(190.dp)
//                )
//            } else {
//                Box(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(120.dp),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text("Нет фотографии")
//                }
//            }
//
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(start = 16.dp, end = 8.dp),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Text(
//                    text = item.media.title,
//                    style = MaterialTheme.typography.titleMedium,
//                    modifier = Modifier.weight(1f)
//                )
//
//                TextButton(
//                    onClick = onDelete
//                ) {
//                    Text("Удалить")
//                }
//            }
//        }
//    }
//}


@Composable
fun MediaItem(
    item: MediaWithImages,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val firstImage = item.images.minByOrNull {
        it.position
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
        ) {
            // Левая часть — название и удаление
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(
                        start = 16.dp,
                        top = 12.dp,
                        bottom = 4.dp,
                        end = 8.dp
                    ),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.media.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                TextButton(
                    onClick = onDelete
                ) {
                    Text("Удалить")
                }
            }

            // Правая часть — фотография
            if (firstImage != null) {
                AndroidView(
                    factory = { context ->
                        ImageView(context).apply {
                            scaleType =
                                ImageView.ScaleType.CENTER_CROP
                        }
                    },
                    update = { imageView ->
                        imageView.setImageURI(
                            Uri.fromFile(File(firstImage.uri))
                        )
                    },
                    modifier = Modifier
                        .width(96.dp)
                        .fillMaxHeight()
                )
            } else {
                Box(
                    modifier = Modifier
                        .width(96.dp)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Нет фото",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

