package xyz.hyderhadi.shedlha

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import app.cash.turbine.test
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.checkerframework.checker.units.qual.A
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import xyz.hyderhadi.shedlha.domain.model.Habit
import xyz.hyderhadi.shedlha.ui.details.HabitDetailsScreenUiState
import xyz.hyderhadi.shedlha.ui.details.HabitDetailsViewModel
import xyz.hyderhadi.shedlha.ui.habits.HabitsScreenUiState
import xyz.hyderhadi.shedlha.ui.util.HabitDetails
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class HabitDetailsViewModelTest {


    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeHabitsRepository: FakeHabitsRepository
    private lateinit var fakeSettingsRepository: FakeSettingsRepository
    private lateinit var habitDetailsViewModelTest: HabitDetailsViewModel
    private lateinit var savedStateHandle: SavedStateHandle

    @Before
    fun setup() {
        fakeHabitsRepository = FakeHabitsRepository()
        fakeSettingsRepository = FakeSettingsRepository()
        savedStateHandle = SavedStateHandle(
            mapOf("habitId" to createTestHabit().id)
        )
        habitDetailsViewModelTest = HabitDetailsViewModel(
            repository = fakeHabitsRepository,
            settingsRepository = fakeSettingsRepository,
            savedStateHandle = savedStateHandle
        )
    }

    @Test
    fun `pressing the check button, changes the state of the habit`() = runTest {
        val testHabit = createTestHabit()
        fakeHabitsRepository.upsertHabit(testHabit)
        habitDetailsViewModelTest.onCheckChange(testHabit.id, isDone = true)
        habitDetailsViewModelTest.uiState.test {
            assertEquals(HabitDetailsScreenUiState.Loading, awaitItem())
            val updatedState = awaitItem() as HabitDetailsScreenUiState.Success
            assertEquals(true, updatedState.data.isDone)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `deleting the habit, remove it from the ui state`() = runTest {
        val testHabit = createTestHabit()
        fakeHabitsRepository.upsertHabit(testHabit)
        habitDetailsViewModelTest.deleteHabit(1L)
        advanceUntilIdle()
        val fetchResult = runCatching {
            fakeHabitsRepository.getHabit(1L)
        }.getOrNull()
        assertNull(fetchResult)
    }

    // Helpers
    private fun createTestHabit(): Habit {
        return Habit(
            id = 1L,
            habitName = "Measure blood pressure",
            habitTrigger = "After waking up",
            createdAt = LocalDate.now().toEpochDay()
        )
    }
}
