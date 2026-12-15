package xyz.hyderhadi.shedlha.ui.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import xyz.hyderhadi.shedlha.HabitApp
import xyz.hyderhadi.shedlha.ui.home.components.HomeContent
import xyz.hyderhadi.shedlha.ui.viewModelFactory


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModel = viewModel(factory = viewModelFactory {
        HomeScreenViewModel(
            repository = HabitApp.appModule.habitRepository,
            settingsRepository = HabitApp.appModule.settingsRepository
        )
    })
) {

     val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        uiState = uiState,
        onCheckChange = viewModel::onCheckChange
    )
}