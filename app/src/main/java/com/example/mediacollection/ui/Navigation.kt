
package com.example.mediacollection.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation(viewModel: MediaViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "media"
    ) {
        composable("media") {
            MediaScreen(
                viewModel = viewModel,
                onAddMedia = {
                    navController.navigate("create_media")
                },
                onAddCategory = {
                    navController.navigate("add-category")
                },
                onMediaClick = { mediaId ->
                    navController.navigate("media_detail/$mediaId")
                }
            )
        }

        composable("create_media") {
            CreateMediaScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "media_detail/{mediaId}",
            arguments = listOf(
                navArgument("mediaId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->
            val mediaId = entry.arguments?.getInt("mediaId") ?: return@composable

            MediaDetailScreen(
                viewModel = viewModel,
                mediaId = mediaId,
                onBack = {
                    navController.popBackStack()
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
    }
}
