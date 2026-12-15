package xyz.hyderhadi.shedlha.domain.repository

import kotlinx.coroutines.flow.Flow
import xyz.hyderhadi.shedlha.domain.model.Habit
import xyz.hyderhadi.shedlha.domain.model.HabitCompletionEntity
import xyz.hyderhadi.shedlha.domain.model.HabitScheduleEntity
import xyz.hyderhadi.shedlha.domain.model.HabitWithCompletionsAndSchedule
import xyz.hyderhadi.shedlha.domain.model.HabitWithSchedule

interface HabitRepository {


    suspend fun upsertHabit(habit: Habit): Long

    suspend fun deleteHabit(habit: Habit)

    suspend fun deleteHabitCompletion(habitCompletionEntity: HabitCompletionEntity)

    fun getTodayHabits(day: Long): Flow<List<Habit>>

    fun getHabitsWithSchedule(): Flow<List<HabitWithSchedule>>

    fun getHabitWithCompletionAndSchedule(id: Long): Flow<HabitWithCompletionsAndSchedule>

    suspend fun getHabit(id: Long): Habit

    suspend fun upsertHabitSchedule(habitScheduleEntity: HabitScheduleEntity)

    suspend fun upsertHabitCompletion(habitCompletionEntity: HabitCompletionEntity)

    fun getTodayCompletions(day: Long): Flow<List<HabitCompletionEntity>>

    suspend fun getHabitCompletion(id: Long, day: Long): HabitCompletionEntity?

    suspend fun deleteScheduleEntity(id: Long)

    suspend fun deleteAllHabit()

    fun getTodayUnfinishedHabitsCount(dayEpochDay: Long, todayAsNumber: Long): Flow<Int>
}