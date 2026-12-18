package com.example.mediacollection.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation(
    viewModel: MediaViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "media"
    ) {
        composable("media") {
            MediaScreen(
                viewModel = viewModel,
                onAddMedia = {
                    navController.navigate("add-media")
                },
                onAddCategory = {
                    navController.navigate("add-category")
                }
            )
        }

        composable("add-category") {
            AddCategoryScreen(
                onBack = {
                    navController.popBackStack()
                },
                onAdd = { name ->
                    viewModel.addCategory(name)
                    navController.popBackStack()
                }
            )
        }
        composable("categories") {
            CategoriesScreen()
        }

        composable("settings") {
            SettingsScreen()
        }
        composable("create_media") {
            CreateMediaScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}