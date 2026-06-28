package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.ui.MainViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentScreen by remember { mutableStateOf("home") }
                var drawingMode by remember { mutableStateOf("drawing") } // "drawing" or "collage"

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            "home" -> HomeScreen(
                                viewModel = viewModel,
                                onNavigate = { dest ->
                                    if (dest == "drawing_studio") {
                                        drawingMode = "drawing"
                                        currentScreen = "drawing_collage"
                                    } else if (dest == "collage_maker") {
                                        drawingMode = "collage"
                                        currentScreen = "drawing_collage"
                                    } else {
                                        currentScreen = dest
                                    }
                                }
                            )
                            "video_studio" -> VideoStudioScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = "home" }
                            )
                            "avatar_studio" -> AvatarStudioScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = "home" }
                            )
                            "photo_studio" -> PhotoStudioScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = "home" }
                            )
                            "drawing_collage" -> DrawingCollageScreen(
                                viewModel = viewModel,
                                mode = drawingMode,
                                onBack = { currentScreen = "home" }
                            )
                            "projects_exports" -> ProjectHistoryScreen(
                                viewModel = viewModel,
                                onLoadProject = { project ->
                                    viewModel.loadProject(project)
                                    currentScreen = "video_studio"
                                },
                                onBack = { currentScreen = "home" }
                            )
                            "about" -> AboutScreen(
                                onBack = { currentScreen = "home" }
                            )
                        }
                    }
                }
            }
        }
    }
}
