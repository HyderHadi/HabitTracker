package xyz.hyderhadi.shedlha

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import xyz.hyderhadi.shedlha.data.data_source.HabitsDatabase
import xyz.hyderhadi.shedlha.data.repository.HabitOfflineRepositoryImpl
import xyz.hyderhadi.shedlha.domain.model.Habit
import java.time.LocalDate
import kotlin.jvm.java
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import xyz.hyderhadi.shedlha.domain.model.HabitCompletionEntity
import xyz.hyderhadi.shedlha.domain.model.HabitScheduleEntity

@RunWith(AndroidJUnit4::class)
class HabitRepositoryIntegrationTest {

    private lateinit var database: HabitsDatabase
    private lateinit var repositoryImpl: HabitOfflineRepositoryImpl

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            HabitsDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        repositoryImpl = HabitOfflineRepositoryImpl(database.habitsDao)
    }

    @After
    fun destruct() {
        database.close()
    }

    @Test
    fun insert_and_get_habit_by_id() = runTest {
        val insertedHabitId = repositoryImpl.upsertHabit(
            Habit(
                id = 1,
                habitName = "Measure blood pressure",
                habitTrigger = "After waking up",
                createdAt = LocalDate.now().toEpochDay()
            )
        )
        val habitRetrieved = repositoryImpl.getHabit(insertedHabitId)
        assertEquals(insertedHabitId, habitRetrieved.id)
    }

    @Test
    fun delete_habit() = runTest {
        val habit = createTestHabit()
        repositoryImpl.deleteHabit(habit)
        val habitRetrieved: Habit? = runCatching {
            repositoryImpl.getHabit(1)
        }.getOrNull()
        assertNull(habitRetrieved)
    }

    @Test
    fun delete_habit_completion() = runTest {
        val habitCompletion = createTestHabitCompletionEntity(1)
        repositoryImpl.deleteHabitCompletion(habitCompletion)
        val deletedHabitCompletion = repositoryImpl.getHabitCompletion(1, LocalDate.now().toEpochDay())
        assertNull(deletedHabitCompletion)
    }

    @Test
    fun get_today_habits() = runTest {
        val habit = createTestHabit()
        val habitScheduleEntity = createTestHabitSchedule(
            id = 1L,
            dayOfWeek = 6L // for friday (days starting from sunday [1 to 7 being saturday])
        )

        repositoryImpl.upsertHabit(habit)
        repositoryImpl.upsertHabitSchedule(habitScheduleEntity)
        repositoryImpl.getTodayHabits(
            LocalDate.now().dayOfWeek.plus(1).value.toLong()
        ).test {
            val todayHabits = awaitItem()
            assertEquals(1, todayHabits.size)
            assertEquals("Measure blood pressure", todayHabits[0].habitName)
        }
    }

    @Test
    fun get_habit_with_schedule() = runTest {
        val habit = createTestHabit()
        val habitScheduleEntity1 = createTestHabitSchedule(
            id = 1L,
            dayOfWeek = 6L // for friday (days starting from sunday [1 to 7 being saturday])
        )
        val habitScheduleEntity2 = createTestHabitSchedule(
            id = 1L,
            dayOfWeek = 7L
        )

        repositoryImpl.upsertHabit(habit)
        repositoryImpl.upsertHabitSchedule(habitScheduleEntity1)
        repositoryImpl.upsertHabitSchedule(habitScheduleEntity2)
        repositoryImpl.getHabitsWithSchedule().test {
            val habitsWithSchedule = awaitItem()
            assertEquals(1, habitsWithSchedule.size)
            assertEquals(habitScheduleEntity2, habitsWithSchedule[0].schedule[1])
        }
    }

    @Test
    fun get_habit_with_completion_and_schedule() = runTest {

        // I'm using the Arrange, Act, Fetch, Assert pattern
        // Arrange
        val habit = createTestHabit()
        val habitScheduleEntity1 = createTestHabitSchedule(
            id = 1L,
            dayOfWeek = 6L // for friday (days starting from sunday [1 to 7 being saturday])
        )
        val habitScheduleEntity2 = createTestHabitSchedule(
            id = 1L,
            dayOfWeek = 7L
        )
        val habitCompletion = createTestHabitCompletionEntity(1)

        // Act
        repositoryImpl.upsertHabit(habit)
        repositoryImpl.upsertHabitSchedule(habitScheduleEntity1)
        repositoryImpl.upsertHabitSchedule(habitScheduleEntity2)
        repositoryImpl.upsertHabitCompletion(habitCompletion)

        // Assert
        repositoryImpl.getHabitWithCompletionAndSchedule(1).test {
            val item = awaitItem()
            assertEquals(habitScheduleEntity1, item.schedule[0])
            assertEquals(habitCompletion, item.completions[0])
            assertEquals(habit.id, item.habit.id)
        }
    }


    @Test
    fun get_habit() = runTest {
        val habit = createTestHabit()

        repositoryImpl.upsertHabit(habit)
        val tmpHabit = repositoryImpl.getHabit(1)

        assertEquals(habit, tmpHabit)
    }

    @Test
    fun upsert_habit_schedule() = runTest {
        val habit = createTestHabit()
        val habitScheduleEntity1 = createTestHabitSchedule(1L, 6L)
        val habitScheduleEntity2 = createTestHabitSchedule(1L, 7L)

        repositoryImpl.upsertHabit(habit)
        repositoryImpl.upsertHabitSchedule(habitScheduleEntity1)
        repositoryImpl.upsertHabitSchedule(habitScheduleEntity2)


        repositoryImpl.getHabitsWithSchedule().test {
            val items = awaitItem()

            assertEquals(habitScheduleEntity1, items[0].schedule[0])
            assertEquals(habitScheduleEntity2, items[0].schedule[1])
        }
    }

    @Test
    fun upsert_habit_completion() = runTest {

        // Arrange
        val habit = createTestHabit()
        val habitCompletionEntity = createTestHabitCompletionEntity(1)

        // Act
        repositoryImpl.upsertHabit(habit)
        repositoryImpl.upsertHabitCompletion(habitCompletionEntity)

        // Fetch
        val testResult = repositoryImpl.getHabitCompletion(1, LocalDate.now().toEpochDay())

        // Assert
        assertEquals(habitCompletionEntity, testResult)
    }

    @Test
    fun get_today_completions() = runTest {
        val habit = createTestHabit()
        val habitCompletionEntity = createTestHabitCompletionEntity(1)

        repositoryImpl.upsertHabit(habit)
        repositoryImpl.upsertHabitCompletion(habitCompletionEntity)

        repositoryImpl.getTodayCompletions(LocalDate.now().toEpochDay()).test {
            val todayCompletions = awaitItem()

            assertEquals(habitCompletionEntity, todayCompletions[0])
        }
    }


    @Test
    fun get_habit_completion() = runTest {
        val habit = createTestHabit()
        val habitCompletionEntity = createTestHabitCompletionEntity(1)

        repositoryImpl.upsertHabit(habit)
        repositoryImpl.upsertHabitCompletion(habitCompletionEntity)

        val testResult = repositoryImpl.getHabitCompletion(1, LocalDate.now().toEpochDay())

        assertEquals(habitCompletionEntity, testResult)
    }

    @Test
    fun get_today_Unfinished_habits_count() = runTest {
        val habit = createTestHabit()
        val habitScheduleEntity1 = createTestHabitSchedule(1L, 6L)
        val habitScheduleEntity2 = createTestHabitSchedule(1L, 7L)

        repositoryImpl.upsertHabit(habit)
        repositoryImpl.upsertHabitSchedule(habitScheduleEntity1)
        repositoryImpl.upsertHabitSchedule(habitScheduleEntity2)

        repositoryImpl.getTodayUnfinishedHabitsCount(LocalDate.now().toEpochDay(), 7L).test {
            val count = awaitItem()

            assertEquals(1, count)
        }
    }
    // Helper functions
    private fun createTestHabit(): Habit {
        return Habit(
            id = 1L,
            habitName = "Measure blood pressure",
            habitTrigger = "After waking up",
            createdAt = LocalDate.now().toEpochDay()
        )
    }

    private fun createTestHabitCompletionEntity(id: Long): HabitCompletionEntity {
        return HabitCompletionEntity(
            habitId = id,
            completionDayTime = LocalDate.now().toEpochDay()
        )
    }

    private fun createTestHabitSchedule(id: Long, dayOfWeek: Long): HabitScheduleEntity {
        return HabitScheduleEntity(
            id,
            dayOfWeek = dayOfWeek
        )
    }
}