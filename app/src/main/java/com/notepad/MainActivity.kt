package com.notepad

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.notepad.ui.screens.EditorScreen
import com.notepad.ui.screens.FileListScreen
import com.notepad.ui.theme.NotepadTheme
import com.notepad.viewmodel.NotepadViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NotepadTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NotepadApp()
                }
            }
        }
    }
}

sealed class Screen(val route: String) {
    object FileList : Screen("file_list")
    object Editor : Screen("editor?fileName={fileName}") {
        fun createRoute(fileName: String? = null): String {
            return if (fileName != null) {
                "editor?fileName=$fileName"
            } else {
                "editor"
            }
        }
    }
}

@Composable
fun NotepadApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val viewModel: NotepadViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(
            context.applicationContext as Application
        )
    )

    NavHost(
        navController = navController,
        startDestination = Screen.FileList.route
    ) {
        composable(Screen.FileList.route) {
            FileListScreen(
                viewModel = viewModel,
                onNewFile = {
                    viewModel.newFile()
                    navController.navigate(Screen.Editor.createRoute())
                },
                onOpenFile = { fileName ->
                    viewModel.openFile(fileName)
                    navController.navigate(Screen.Editor.createRoute(fileName))
                }
            )
        }

        composable(
            route = Screen.Editor.route,
            arguments = listOf(
                navArgument("fileName") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            EditorScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    viewModel.loadFiles()
                    navController.popBackStack()
                }
            )
        }
    }
}
