package xyz.hyderhadi.shedlha.data.repository

import kotlinx.coroutines.flow.Flow
import xyz.hyderhadi.shedlha.data.data_source.HabitsDao
import xyz.hyderhadi.shedlha.domain.model.Habit
import xyz.hyderhadi.shedlha.domain.model.HabitCompletionEntity
import xyz.hyderhadi.shedlha.domain.model.HabitScheduleEntity
import xyz.hyderhadi.shedlha.domain.model.HabitWithCompletionsAndSchedule
import xyz.hyderhadi.shedlha.domain.model.HabitWithSchedule
import xyz.hyderhadi.shedlha.domain.repository.HabitRepository

class HabitOfflineRepositoryImpl(
    private val habitsDao: HabitsDao
): HabitRepository {

    override suspend fun upsertHabit(habit: Habit): Long {
        return habitsDao.upsertHabit(habit)
    }

    override suspend fun deleteHabit(habit: Habit) {
        habitsDao.deleteHabit(habit)
    }

    override fun getTodayHabits(day: Long): Flow<List<Habit>> {
        return habitsDao.getTodayHabits(day)
    }

    override fun getHabitsWithSchedule(): Flow<List<HabitWithSchedule>> {
        return habitsDao.getHabitsWithSchedule()
    }

    override fun getHabitWithCompletionAndSchedule(id: Long): Flow<HabitWithCompletionsAndSchedule> {
        return habitsDao.getHabitWithCompletionAndSchedule(id)
    }

    override suspend fun getHabit(id: Long): Habit {
        return habitsDao.getHabit(id)
    }

    override suspend fun upsertHabitSchedule(habitScheduleEntity: HabitScheduleEntity) {
        habitsDao.upsertHabitSchedule(habitScheduleEntity)
    }

    override suspend fun upsertHabitCompletion(habitCompletionEntity: HabitCompletionEntity) {
        habitsDao.upsertHabitCompletion(habitCompletionEntity)
    }

    override suspend fun deleteHabitCompletion(habitCompletionEntity: HabitCompletionEntity) {
        habitsDao.deleteHabitCompletion(habitCompletionEntity)
    }

    override fun getTodayCompletions(day: Long): Flow<List<HabitCompletionEntity>> {
        return habitsDao.getTodayCompletions(day)
    }

    override suspend fun getHabitCompletion(id: Long, day: Long): HabitCompletionEntity? {
        return habitsDao.getHabitCompletion(id, day)
    }

    override suspend fun deleteScheduleEntity(id: Long) {
        habitsDao.deleteScheduleEntity(id)
    }

    override suspend fun deleteAllHabit() {
        habitsDao.deleteAllHabit()
    }

    override fun getTodayUnfinishedHabitsCount(dayEpochDay: Long, todayAsNumber: Long): Flow<Int> {
        return habitsDao.getTodayUnfinishedHabitsCount(
            dayEpochDay,
            todayAsNumber
        )
    }
}