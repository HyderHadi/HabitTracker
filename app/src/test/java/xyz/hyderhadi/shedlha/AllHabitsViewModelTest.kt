package xyz.hyderhadi.shedlha

import app.cash.turbine.test
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import xyz.hyderhadi.shedlha.ui.habits.HabitsScreenUiState
import xyz.hyderhadi.shedlha.ui.habits.HabitsScreenViewModel

class AllHabitsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeSettingsRepository: FakeSettingsRepository
    private lateinit var habitsViewModelTest: HabitsScreenViewModel
    private lateinit var fakeHabitsRepository: FakeHabitsRepository

    @Before
    fun setup() {
        fakeSettingsRepository = FakeSettingsRepository()
        fakeHabitsRepository = FakeHabitsRepository()
        habitsViewModelTest = HabitsScreenViewModel(
            repository = fakeHabitsRepository,
            settingsRepository = fakeSettingsRepository
        )
    }

    @Test
    fun `pressing add habit, upsert the habit and update the state`() = runTest {
        habitsViewModelTest.upsertHabit(
            name = "Drink Water",
            trigger = "Near PC",
            schedule = listOf(1,2,3,4,5,6,7)
        )
        habitsViewModelTest.uiState.test {
            assertEquals(HabitsScreenUiState.Loading, awaitItem())
            val updatedState = awaitItem() as HabitsScreenUiState.Success
            assertEquals("Drink Water", updatedState.data[0].habit.habitName)
            assertEquals("Near PC", updatedState.data[0].habit.habitTrigger)
        }
    }
}