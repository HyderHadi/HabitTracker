package xyz.hyderhadi.shedlha.data.data_source

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import xyz.hyderhadi.shedlha.domain.model.Habit
import xyz.hyderhadi.shedlha.domain.model.HabitCompletionEntity
import xyz.hyderhadi.shedlha.domain.model.HabitScheduleEntity
import xyz.hyderhadi.shedlha.domain.model.HabitWithCompletionsAndSchedule
import xyz.hyderhadi.shedlha.domain.model.HabitWithSchedule

@Dao
interface HabitsDao {

    @Upsert
    suspend fun upsertHabit(habit: Habit): Long

    @Upsert
    suspend fun upsertHabitSchedule(habitScheduleEntity: HabitScheduleEntity)

    @Upsert
    suspend fun upsertHabitCompletion(habitCompletionEntity: HabitCompletionEntity)

    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Query("DELETE FROM habits_table")
    suspend fun deleteAllHabit()

    @Delete
    suspend fun deleteHabitCompletion(habitCompletionEntity: HabitCompletionEntity)

    @Query("""
    SELECT
        habits_table.id,
        habits_table.habitName,
        habits_table.habitTrigger,
        habits_table.createdAt
    FROM habits_table
    INNER JOIN habit_schedule_entity
        ON habits_table.id = habit_schedule_entity.habit_id
    WHERE habit_schedule_entity.day_of_week = :day
    """)
    fun getTodayHabits(day: Long): Flow<List<Habit>>

    @Transaction
    @Query("SELECT * FROM habits_table")
    fun getHabitsWithSchedule(): Flow<List<HabitWithSchedule>>

    @Transaction
    @Query("SELECT * FROM habits_table WHERE id = :id")
    fun getHabitWithCompletionAndSchedule(id: Long): Flow<HabitWithCompletionsAndSchedule>

    @Query("SELECT * FROM habits_table WHERE id = :id")
    suspend fun getHabit(id: Long): Habit

    @Query("SELECT * FROM habit_completion_entity WHERE completion_day = :day")
    fun getTodayCompletions(day: Long): Flow<List<HabitCompletionEntity>>

    @Query("SELECT * FROM habit_completion_entity WHERE habit_id = :id AND completion_day = :day")
    suspend fun getHabitCompletion(id: Long, day: Long): HabitCompletionEntity?

    @Query("DELETE FROM habit_schedule_entity WHERE habit_id = :id")
    suspend fun deleteScheduleEntity(id: Long)

    @Query("""
    SELECT COUNT(DISTINCT id)
    FROM habits_table
    INNER JOIN habit_schedule_entity
        ON habits_table.id = habit_schedule_entity.habit_id
    WHERE habit_schedule_entity.day_of_week = :todayAsNumber
    AND NOT EXISTS (
        SELECT 1
        FROM habit_completion_entity
        WHERE habit_completion_entity.habit_id = habits_table.id
        AND habit_completion_entity.completion_day = :dayEpochDay
    )
    """)
    fun getTodayUnfinishedHabitsCount(
        dayEpochDay: Long,
        todayAsNumber: Long
    ): Flow<Int>
}