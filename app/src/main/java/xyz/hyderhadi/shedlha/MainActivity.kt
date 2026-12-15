package xyz.hyderhadi.shedlha

import android.os.Build
import android.os.Bundle
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import xyz.hyderhadi.shedlha.ui.AppNavigation
import xyz.hyderhadi.shedlha.ui.settings.SettingsScreenUiState
import xyz.hyderhadi.shedlha.ui.settings.SettingsScreenViewModel
import xyz.hyderhadi.shedlha.ui.theme.SHEDLHATheme
import xyz.hyderhadi.shedlha.ui.viewModelFactory

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
            HabitAppRoot(window = window)
        }
    }
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HabitAppRoot(
    window: Window,
    settingsScreenViewModel: SettingsScreenViewModel = viewModel(factory = viewModelFactory {
        SettingsScreenViewModel(
            repository = HabitApp.appModule.habitRepository,
            settingsRepository = HabitApp.appModule.settingsRepository,
            dailyReminderScheduler = HabitApp.appModule.dailyReminderScheduler
        )
    })
) {
    val uiState by settingsScreenViewModel.uiState.collectAsStateWithLifecycle()
    when(uiState) {
        is SettingsScreenUiState.Success -> {

            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !(uiState as SettingsScreenUiState.Success)
                    .data.isDarkTheme
                controller.isAppearanceLightNavigationBars = !(uiState as SettingsScreenUiState.Success)
                    .data.isDarkTheme
            }
            SHEDLHATheme(
                darkTheme = (uiState as SettingsScreenUiState.Success).data.isDarkTheme,
                dynamicColor = (uiState as SettingsScreenUiState.Success).data.isDynamicTheme
            ) {
                AppNavigation()
            }
        }

        is SettingsScreenUiState.Error -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = (uiState as SettingsScreenUiState.Error).throwable.message ?: "Something went bad"
                )
            }
        }
        is SettingsScreenUiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LoadingIndicator()
            }
        }
    }
}