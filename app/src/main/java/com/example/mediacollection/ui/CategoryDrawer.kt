package com.example.mediacollection.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mediacollection.data.Category

@Composable
fun CategoryDrawer(
    categories: List<Category>,
    selectedCategoryId: Int?,
    onSelect: (Int?) -> Unit,
    onAddCategory: (String) -> Unit
) {
    var categoryName by remember {
        mutableStateOf("")
    }

    ModalDrawerSheet {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Категории",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(16.dp))

            NavigationDrawerItem(
                label = { Text("Все записи") },
                selected = selectedCategoryId == null,
                onClick = { onSelect(null) }
            )

            NavigationDrawerItem(
                label = { Text("Без категории") },
                selected = selectedCategoryId ==
                        MediaViewModel.UNCATEGORIZED_ID,
                onClick = {
                    onSelect(MediaViewModel.UNCATEGORIZED_ID)
                }
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp)
            )

            categories.forEach { category ->
                NavigationDrawerItem(
                    label = { Text(category.name) },
                    selected = selectedCategoryId == category.id,
                    onClick = {
                        onSelect(category.id)
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = categoryName,
                onValueChange = { categoryName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Новая категория") },
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    onAddCategory(categoryName)
                    categoryName = ""
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = categoryName.isNotBlank()
            ) {
                Text("Создать категорию")
            }
        }
    }
}