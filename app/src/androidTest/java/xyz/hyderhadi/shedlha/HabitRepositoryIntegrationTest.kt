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

    // Helper functions
    private fun createTestHabit(): Habit {
        return Habit(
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