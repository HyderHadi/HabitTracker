package xyz.hyderhadi.shedlha.ui.habits

import xyz.hyderhadi.shedlha.domain.model.HabitWithSchedule

sealed interface HabitsScreenUiState {
    object Loading: HabitsScreenUiState
    data class Success(val data: List<HabitWithSchedule>, val todayHabitCount: Int, val isHapticEnabled: Boolean): HabitsScreenUiState
    data class Error(val throwable: Throwable): HabitsScreenUiState
}