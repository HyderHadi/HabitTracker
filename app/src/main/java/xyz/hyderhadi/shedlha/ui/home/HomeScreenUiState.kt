package xyz.hyderhadi.shedlha.ui.home

import xyz.hyderhadi.shedlha.domain.model.HabitHomeModel

sealed interface HomeScreenUiState {
    object Loading: HomeScreenUiState
    data class Success(val data: List<HabitHomeModel>): HomeScreenUiState
    data class Error(val throwable: Throwable): HomeScreenUiState
}