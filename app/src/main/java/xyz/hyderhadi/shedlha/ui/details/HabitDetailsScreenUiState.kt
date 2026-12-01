package xyz.hyderhadi.shedlha.ui.details

import xyz.hyderhadi.shedlha.domain.model.HabitDetailsModel


sealed interface HabitDetailsScreenUiState {
    data object Loading: HabitDetailsScreenUiState
    data class Error(val throwable: Throwable): HabitDetailsScreenUiState
    data class Success(val data: HabitDetailsModel): HabitDetailsScreenUiState
}