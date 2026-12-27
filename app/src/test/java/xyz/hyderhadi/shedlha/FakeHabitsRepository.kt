package xyz.hyderhadi.shedlha

import androidx.work.impl.Schedulers.schedule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import xyz.hyderhadi.shedlha.domain.model.Habit
import xyz.hyderhadi.shedlha.domain.model.HabitCompletionEntity
import xyz.hyderhadi.shedlha.domain.model.HabitScheduleEntity
import xyz.hyderhadi.shedlha.domain.model.HabitWithCompletionsAndSchedule
import xyz.hyderhadi.shedlha.domain.model.HabitWithSchedule
import xyz.hyderhadi.shedlha.domain.repository.HabitRepository

class FakeHabitsRepository: HabitRepository {
    private val habitsList = MutableStateFlow<List<Habit>>(emptyList())
    private val habitScheduleEntityList = MutableStateFlow<List<HabitScheduleEntity>>(emptyList())
    private val habitCompletionEntityList = MutableStateFlow<List<HabitCompletionEntity>>(emptyList())

    override suspend fun deleteAllHabit() {
        habitsList.update {
            emptyList()
        }
    }

    override suspend fun deleteHabit(habit: Habit) {
        habitsList.update { habits ->
            habits.filterNot { it == habit }
        }
    }

    override suspend fun deleteHabitCompletion(habitCompletionEntity: HabitCompletionEntity) {
        habitCompletionEntityList.update { list ->
            list.filterNot { it == habitCompletionEntity }
        }
    }

    override suspend fun deleteScheduleEntity(id: Long) {
        habitScheduleEntityList.update { list ->
            list.filterNot { it.habitId ==  id }
        }
    }

    override suspend fun getHabit(id: Long): Habit {
        return habitsList.value.find { it.id == id }!!
    }

    override suspend fun getHabitCompletion(id: Long, day: Long): HabitCompletionEntity? {
        return habitCompletionEntityList.value.find {
            it.habitId == id && it.completionDayTime == day
        }
    }

    override fun getHabitWithCompletionAndSchedule(id: Long): Flow<HabitWithCompletionsAndSchedule> {
        return combine(
            habitsList,
            habitCompletionEntityList,
            habitScheduleEntityList
        ) { habits, completions, schedules ->

            HabitWithCompletionsAndSchedule(
                habit = habits.find { it.id == id }!!,
                completions = completions.filter { it.habitId == id },
                schedule = schedules.filter { it.habitId == id }
            )
        }
    }

    override fun getHabitsWithSchedule(): Flow<List<HabitWithSchedule>> {
        return combine(
            habitsList,
            habitScheduleEntityList
        ) { habits, schedules ->

            habits.map { habit ->
                HabitWithSchedule(
                    habit,
                    schedule = schedules.filter { it.habitId == habit.id }
                )
            }
        }
    }

    override fun getTodayCompletions(day: Long): Flow<List<HabitCompletionEntity>> {
        return habitCompletionEntityList.map {
            it.map { completionEntity ->
                HabitCompletionEntity(
                    habitId = completionEntity.habitId,
                    completionDayTime = day
                )
            }
        }
    }

    override fun getTodayHabits(day: Long): Flow<List<Habit>> {
        return habitsList.map {
            it.map { habit ->
                Habit(
                    id = habit.id,
                    habitName = habit.habitName,
                    habitTrigger = habit.habitTrigger,
                    createdAt = habit.createdAt
                )
            }
        }
    }

    override fun getTodayUnfinishedHabitsCount(dayEpochDay: Long, todayAsNumber: Long): Flow<Int> {
        return habitCompletionEntityList.map { list ->
            list.count {
                it.completionDayTime == dayEpochDay
            }
        }
    }

    override suspend fun upsertHabit(habit: Habit): Long {
        habitsList.update {
            it + habit
        }
        return habit.id
    }

    override suspend fun upsertHabitCompletion(habitCompletionEntity: HabitCompletionEntity) {
        habitCompletionEntityList.update {
            it + habitCompletionEntity
        }
    }

    override suspend fun upsertHabitSchedule(habitScheduleEntity: HabitScheduleEntity) {
        habitScheduleEntityList.update {
            it + habitScheduleEntity
        }
    }
}