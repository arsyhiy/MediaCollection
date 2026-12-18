package com.example.mediacollection

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room

import com.example.mediacollection.data.MediaDatabase
import com.example.mediacollection.data.MediaViewModelFactory
import com.example.mediacollection.ui.AppNavigation
import com.example.mediacollection.ui.MediaScreen
import com.example.mediacollection.ui.MediaViewModel

class MainActivity : ComponentActivity() {

    private lateinit var database: MediaDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        database = Room.databaseBuilder(
            applicationContext,
            MediaDatabase::class.java,
            "media_database"
        )
            .fallbackToDestructiveMigration()
            .build()

        val factory = MediaViewModelFactory(
            database.mediaDao(),
            database.categoryDao()
        )

        val viewModel = ViewModelProvider(
            this,
            factory
        )[MediaViewModel::class.java]

        setContent {
            AppNavigation(viewModel = viewModel)
        }
    }
}