package xyz.hyderhadi.shedlha.ui.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import xyz.hyderhadi.shedlha.domain.model.HabitCompletionEntity
import xyz.hyderhadi.shedlha.domain.model.HabitHomeModel
import xyz.hyderhadi.shedlha.domain.repository.HabitRepository
import xyz.hyderhadi.shedlha.domain.repository.SettingsRepository
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
class HomeScreenViewModel(
    private val repository: HabitRepository,
    settingsRepository: SettingsRepository
): ViewModel() {

    val uiState: StateFlow<HomeScreenUiState> = combine(
        settingsRepository.currentSettings,
        repository.getTodayHabits(LocalDate.now().dayOfWeek.plus(1).value.toLong()),
        repository.getTodayCompletions(LocalDate.now().toEpochDay())
    )
    { settings, todayHabits, completions ->

        val completedId = completions.map { it.habitId }

        val data = todayHabits.map {
            HabitHomeModel(
                id = it.id,
                habitName = it.habitName,
                habitTrigger = it.habitTrigger,
                isDone = it.id in completedId
            )
        }
        HomeScreenUiState.Success(data = data, settings.hapticFeedBackEnabled) as HomeScreenUiState
    }
        .catch { throwable ->
            emit(HomeScreenUiState.Error(throwable))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeScreenUiState.Loading
        )

    fun onCheckChange(id: Long, isDone: Boolean) {
        viewModelScope.launch {
            val completedHabitForToday = repository.getHabitCompletion(id, LocalDate.now().toEpochDay())
            if(isDone && completedHabitForToday != null) {
                repository.deleteHabitCompletion(completedHabitForToday)
            } else {
                repository.upsertHabitCompletion(
                    habitCompletionEntity = HabitCompletionEntity(
                        habitId = id,
                        completionDayTime = LocalDate.now().toEpochDay()
                    )
                )
            }
        }
    }
}