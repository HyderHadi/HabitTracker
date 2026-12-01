package xyz.hyderhadi.shedlha.ui.habits

import kotlinx.coroutines.flow.StateFlow
import xyz.hyderhadi.shedlha.domain.model.HabitWithSchedule

sealed interface HabitsScreenUiState {
    object Loading: HabitsScreenUiState
    data class Success(val data: List<HabitWithSchedule>, val todayHabitCount: Int): HabitsScreenUiState
    data class Error(val throwable: Throwable): HabitsScreenUiState
}