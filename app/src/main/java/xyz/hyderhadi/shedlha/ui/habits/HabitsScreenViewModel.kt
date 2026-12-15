package xyz.hyderhadi.shedlha.ui.habits

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import xyz.hyderhadi.shedlha.domain.model.Habit
import xyz.hyderhadi.shedlha.domain.model.HabitScheduleEntity
import xyz.hyderhadi.shedlha.domain.repository.HabitRepository
import xyz.hyderhadi.shedlha.domain.repository.SettingsRepository
import java.time.LocalDate

class HabitsScreenViewModel(
    private val repository: HabitRepository,
    private val  settingsRepository: SettingsRepository
): ViewModel() {

    @RequiresApi(Build.VERSION_CODES.O)
    val todayHabitCount = repository
        .getTodayHabits(day = (LocalDate.now().dayOfWeek.value % 7 + 1).toLong())
        .map { it.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )
    @RequiresApi(Build.VERSION_CODES.O)
    val uiState: StateFlow<HabitsScreenUiState> = combine(
        repository.getHabitsWithSchedule(),
        todayHabitCount,
        settingsRepository.currentSettings
    ) { habitWithSchedules, count , currentSettings->
        HabitsScreenUiState.Success(data = habitWithSchedules, todayHabitCount = count, isHapticEnabled = currentSettings.hapticFeedBackEnabled) as HabitsScreenUiState
        }
        .catch { throwable ->
            emit(HabitsScreenUiState.Error(throwable))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HabitsScreenUiState.Loading
        )

    @RequiresApi(Build.VERSION_CODES.O)
    fun upsertHabit(name: String, trigger: String, schedule: List<Int>) {
        viewModelScope.launch {
            val habitId = repository.upsertHabit(
                Habit(
                    habitName = name,
                    habitTrigger = trigger,
                    createdAt = LocalDate.now().toEpochDay()
                )
            )
            schedule.forEach {
                repository.upsertHabitSchedule(
                    habitScheduleEntity = HabitScheduleEntity(
                        habitId = habitId,
                        dayOfWeek = it.toLong()
                    )
                )
            }
        }
    }
}