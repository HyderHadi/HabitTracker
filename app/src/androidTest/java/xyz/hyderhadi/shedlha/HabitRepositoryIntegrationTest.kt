package xyz.hyderhadi.shedlha

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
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
}