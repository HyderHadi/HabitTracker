package xyz.hyderhadi.shedlha

import app.cash.turbine.test
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import xyz.hyderhadi.shedlha.domain.model.Habit
import xyz.hyderhadi.shedlha.ui.settings.SettingsScreenUiState
import xyz.hyderhadi.shedlha.ui.settings.SettingsScreenViewModel
import java.time.LocalDate
import java.time.LocalTime

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeSettingsRepository: FakeSettingsRepository
    private lateinit var settingsViewModelTest: SettingsScreenViewModel
    private lateinit var fakeHabitsRepository: FakeHabitsRepository
    private lateinit var fakeDailyReminderScheduler: FakeDailyReminderScheduler

    @Before
    fun setup() {
        fakeSettingsRepository = FakeSettingsRepository()
        fakeDailyReminderScheduler = FakeDailyReminderScheduler()
        fakeHabitsRepository = FakeHabitsRepository()
        settingsViewModelTest = SettingsScreenViewModel(
            settingsRepository = fakeSettingsRepository,
            repository = fakeHabitsRepository,
            dailyReminderScheduler = fakeDailyReminderScheduler
        )
    }


    @Test
    fun `daily reminder switch pressed, notifications are enabled`() = runTest {
        settingsViewModelTest.onNotificationSwitchPress(true)
        settingsViewModelTest.uiState.test {
            assertEquals(SettingsScreenUiState.Loading, awaitItem())

            val updatedState = awaitItem() as SettingsScreenUiState.Success
            assertTrue(updatedState.data.notificationEnabled)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `pressing delete all habits, delete all habits`() = runTest {
            val habit = createTestHabit()
            fakeHabitsRepository.upsertHabit(habit)
            assertEquals(habit, fakeHabitsRepository.getHabit(1L))

            settingsViewModelTest.deleteAllHabits()

            advanceUntilIdle()
            val retrievedHabit = runCatching {
                fakeHabitsRepository.getHabit(1L)
            }.getOrNull()
            assertNull(retrievedHabit)
        }

    @Test
    fun `haptic feedback switch pressed, haptics gets toggled to true`() =
        runTest {
            settingsViewModelTest.updateHapticFeedbackStatus(false)
            settingsViewModelTest.uiState.test {
                assertEquals(SettingsScreenUiState.Loading, awaitItem())
                val updatedState = awaitItem() as SettingsScreenUiState.Success
                assertFalse(updatedState.data.hapticFeedBackEnabled)
            }
        }

    @Test
    fun `theme state will change, when toggling the theme switch`() = runTest {
        settingsViewModelTest.onThemeChange(false)
        settingsViewModelTest.uiState.test {
            assertEquals(SettingsScreenUiState.Loading, awaitItem())
            val updatedState = awaitItem() as SettingsScreenUiState.Success
            assertFalse(updatedState.data.isDarkTheme)
        }
    }

    @Test
    fun `dynamic theme state will change, upon toggling the switch`() = runTest {
        settingsViewModelTest.onDynamicThemeSwitch(true)
        settingsViewModelTest.uiState.test {
            assertEquals(SettingsScreenUiState.Loading, awaitItem())
            val updatedState = awaitItem() as SettingsScreenUiState.Success
            assertTrue(updatedState.data.isDynamicTheme)
        }
    }

    @Test
    fun `update reminder time, will set up the reminder state`() = runTest {
        settingsViewModelTest.updateReminderTime(9, 30)
        val time = LocalTime.of(9, 30).toSecondOfDay().toLong()
        settingsViewModelTest.uiState.test {
            assertEquals(SettingsScreenUiState.Loading, awaitItem())
            val updatedState = awaitItem() as SettingsScreenUiState.Success
            assertEquals(time, updatedState.data.reminderTime)
        }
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