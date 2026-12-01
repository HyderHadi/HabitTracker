package xyz.hyderhadi.shedlha.ui.details

import android.R.attr.name
import android.os.Build
import android.util.Log.i
import android.view.View
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import xyz.hyderhadi.shedlha.HabitApp
import xyz.hyderhadi.shedlha.domain.model.Habit
import xyz.hyderhadi.shedlha.domain.model.HabitCompletionEntity
import xyz.hyderhadi.shedlha.domain.model.HabitDetailsModel
import xyz.hyderhadi.shedlha.domain.model.HabitScheduleEntity
import xyz.hyderhadi.shedlha.domain.repository.HabitRepository
import xyz.hyderhadi.shedlha.ui.home.components.currentDay
import xyz.hyderhadi.shedlha.ui.util.HabitDetails
import xyz.hyderhadi.shedlha.ui.viewModelFactory
import java.time.LocalDate

class HabitDetailsViewModel(
    private val repository: HabitRepository,
    savedStateHandle: SavedStateHandle
): ViewModel() {

    private val route = savedStateHandle.toRoute<HabitDetails>()
    private val habitId = route.habitId

    @RequiresApi(Build.VERSION_CODES.O)
    val uiState: StateFlow<HabitDetailsScreenUiState> = combine(
        repository.getHabitWithCompletionAndSchedule(habitId),
        repository.getTodayCompletions(LocalDate.now().toEpochDay())
    ) { habit, completions ->

            val completionIds = completions.map { it.habitId }

            val data = HabitDetailsModel(
                id = habit.habit.id,
                name = habit.habit.habitName,
                trigger = habit.habit.habitTrigger,
                schedule = habit.schedule.map { schedule -> schedule.dayOfWeek.toInt() },
                completions = habit.completions.map { completion -> LocalDate.ofEpochDay(completion.completionDayTime).dayOfWeek.value.toLong() },
                streak = calculateStreak(
                    completions = habit.completions.map { completion -> LocalDate.ofEpochDay(completion.completionDayTime).toEpochDay() },
                    schedule = habit.schedule.map { schedule -> schedule.dayOfWeek },
                    creationDate = habit.habit.createdAt
                ),
                isDone = habit.habit.id in completionIds,
                isScheduled = LocalDate.now().dayOfWeek.plus(1).value.toLong() in habit.schedule.map { schedule -> schedule.dayOfWeek }
            )
            HabitDetailsScreenUiState.Success(data = data) as HabitDetailsScreenUiState
        }
        .catch { throwable ->
            emit(HabitDetailsScreenUiState.Error(throwable))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HabitDetailsScreenUiState.Loading
        )


    @RequiresApi(Build.VERSION_CODES.O)
    fun onCheckChange(id: Long?, isDone: Boolean) {
        viewModelScope.launch {
            val completedHabitForToday = repository.getHabitCompletion(id!!, LocalDate.now().toEpochDay())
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

    @RequiresApi(Build.VERSION_CODES.O)
    fun upsertHabit(id: Long, name: String, trigger: String = "", schedule: List<Int>) {
        viewModelScope.launch {
            repository.upsertHabit(
                Habit(
                    id = id,
                    habitName = name,
                    habitTrigger = trigger,
                    createdAt = repository.getHabit(id).createdAt
                )
            )

            repository.deleteScheduleEntity(id)
            schedule.forEach {
                repository.upsertHabitSchedule(
                    habitScheduleEntity = HabitScheduleEntity(
                        habitId = id,
                        dayOfWeek = it.toLong()
                    )
                )
            }
        }
    }

    fun deleteHabit(id: Long?) {
        viewModelScope.launch {
            val habit = repository.getHabit(id!!)
            repository.deleteHabit(habit)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun calculateStreak(
        completions: List<Long>,
        schedule: List<Long>,
        creationDate: Long
    ): Int {

        // converted to hash set for performance
        val completionDays = completions.toHashSet()

        var streak = 0
        var currentDay = LocalDate.now().toEpochDay()

        if((LocalDate.ofEpochDay(currentDay).dayOfWeek.value % 7 + 1).toLong() in schedule && LocalDate.ofEpochDay(currentDay).toEpochDay() !in completionDays) {
            currentDay = LocalDate.ofEpochDay(currentDay).minusDays(1).toEpochDay()
        }

        while (currentDay >= creationDate) {
            if((LocalDate.ofEpochDay(currentDay).dayOfWeek.value % 7 + 1).toLong() in schedule) {
                if(LocalDate.ofEpochDay(currentDay).toEpochDay() in completionDays) {
                    streak++
                } else {
                    break
                }
            }
            currentDay = LocalDate.ofEpochDay(currentDay).minusDays(1).toEpochDay()
        }
        return streak
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                HabitDetailsViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = HabitApp.appModule.habitRepository
                )
            }
        }
    }
}