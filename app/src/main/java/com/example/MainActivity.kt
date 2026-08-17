package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ui.screens.AnalyzingScreen
import com.example.ui.screens.CameraCaptureScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ItemDetailSheet
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ThingIdentifierTheme
import com.example.ui.viewmodel.ThingViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: ThingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ThingIdentifierTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ThingIdentifierApp(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThingIdentifierApp(viewModel: ThingViewModel) {
    var currentScreen by remember { mutableStateOf("home") }
    val selectedDetailItem by viewModel.selectedDetailItem.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Handle back button behavior
    BackHandler(enabled = currentScreen != "home") {
        if (currentScreen == "analyzing") {
            // Cancel scanning
            currentScreen = "home"
        } else {
            currentScreen = "home"
        }
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            if (targetState == "result" || targetState == "history" || targetState == "settings" || targetState == "analyzing" || targetState == "camera") {
                slideInHorizontally { width -> width } + fadeIn() togetherWith
                        slideOutHorizontally { width -> -width } + fadeOut()
            } else {
                slideInHorizontally { width -> -width } + fadeIn() togetherWith
                        slideOutHorizontally { width -> width } + fadeOut()
            }
        },
        label = "screen_navigation"
    ) { screen ->
        when (screen) {
            "home" -> HomeScreen(
                viewModel = viewModel,
                onNavigateToCamera = { currentScreen = "camera" },
                onNavigateToHistory = { currentScreen = "history" },
                onNavigateToSettings = { currentScreen = "settings" },
                onStartScan = { currentScreen = "analyzing" }
            )

            "camera" -> CameraCaptureScreen(
                viewModel = viewModel,
                onClose = { currentScreen = "home" },
                onCaptured = { currentScreen = "analyzing" }
            )

            "analyzing" -> AnalyzingScreen(
                viewModel = viewModel,
                onCancel = { currentScreen = "home" }
            )

            "result" -> ResultScreen(
                viewModel = viewModel,
                onBackToHome = { currentScreen = "home" }
            )

            "history" -> HistoryScreen(
                viewModel = viewModel,
                onBack = { currentScreen = "home" },
                onNavigateToScan = { currentScreen = "home" }
            )

            "settings" -> SettingsScreen(
                viewModel = viewModel,
                onBack = { currentScreen = "home" }
            )
        }
    }

    // Automatically navigate to Result when analysis completes while on analyzing screen
    if (currentScreen == "analyzing" && !isAnalyzing && viewModel.currentResult.collectAsState().value != null) {
        currentScreen = "result"
    }

    // Item Detail Bottom Sheet
    if (selectedDetailItem != null) {
        ItemDetailSheet(
            item = selectedDetailItem,
            onDismiss = { viewModel.closeDetail() },
            onToggleFavorite = { id, currentStatus ->
                viewModel.toggleFavorite(id, currentStatus)
            },
            onDelete = { item ->
                viewModel.deleteThing(item)
            },
            sheetState = sheetState
        )
    }
}
