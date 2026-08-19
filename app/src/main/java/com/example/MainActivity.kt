package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ProjectRepository
import com.example.data.db.AppDatabase
import com.example.data.db.ProjectEntity
import com.example.model.ScreenshotSlide
import com.example.ui.projects.ProjectsScreen
import com.example.ui.studio.StudioScreen
import com.example.ui.studio.StudioViewModel
import com.example.ui.theme.ScreenshotMagicTheme
import kotlinx.coroutines.launch

enum class AppScreen {
    STUDIO,
    PROJECTS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ScreenshotMagicTheme {
                ScreenshotMagicApp()
            }
        }
    }
}

@Composable
fun ScreenshotMagicApp(
    viewModel: StudioViewModel = viewModel()
) {
    val database = AppDatabase.getDatabase(androidx.compose.ui.platform.LocalContext.current)
    val repository = remember { ProjectRepository(database.projectDao()) }
    val projects by repository.allProjects.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()

    var currentScreen by remember { mutableStateOf(AppScreen.STUDIO) }

    Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
        when (screen) {
            AppScreen.STUDIO -> {
                StudioScreen(
                    viewModel = viewModel,
                    onNavigateToProjects = { currentScreen = AppScreen.PROJECTS },
                    modifier = Modifier.fillMaxSize()
                )
            }
            AppScreen.PROJECTS -> {
                ProjectsScreen(
                    projects = projects,
                    onSelectProject = { project ->
                        viewModel.loadProject(project)
                        currentScreen = AppScreen.STUDIO
                    },
                    onNewProject = {
                        val newId = "proj_${System.currentTimeMillis()}"
                        val newSlide = ProjectRepository.createDefaultSlide()
                        val newProject = ProjectEntity(
                            id = newId,
                            name = "New Mockup Deck",
                            description = "1 Slide • App Store",
                            category = "Productivity & AI",
                            slideCount = 1,
                            slidesJson = ProjectRepository.serializeSlides(listOf(newSlide))
                        )
                        scope.launch {
                            repository.saveProject(newProject)
                            viewModel.loadProject(newProject)
                            currentScreen = AppScreen.STUDIO
                        }
                    },
                    onDeleteProject = { id ->
                        scope.launch {
                            repository.deleteProject(id)
                        }
                    },
                    onNavigateBack = { currentScreen = AppScreen.STUDIO },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
