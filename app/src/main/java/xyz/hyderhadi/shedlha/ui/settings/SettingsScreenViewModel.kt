package xyz.hyderhadi.shedlha.ui.settings

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import xyz.hyderhadi.shedlha.domain.notification.DailyReminderScheduler
import xyz.hyderhadi.shedlha.domain.repository.HabitRepository
import xyz.hyderhadi.shedlha.domain.repository.SettingsRepository
import java.time.LocalTime

class SettingsScreenViewModel(
    private val repository: HabitRepository,
    private val settingsRepository: SettingsRepository,
    private val dailyReminderScheduler: DailyReminderScheduler
): ViewModel() {


    val uiState: StateFlow<SettingsScreenUiState> = settingsRepository
        .currentSettings
        .map { settings ->
            SettingsScreenUiState.Success(data = settings) as SettingsScreenUiState
        }
        .catch { throwable ->
            emit(SettingsScreenUiState.Error(throwable))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsScreenUiState.Loading
        )

    fun deleteAllHabits() {
        viewModelScope.launch {
            repository.deleteAllHabit()
        }
    }

    fun updateHapticFeedbackStatus(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateHapticFeedback(enabled = enabled)
        }
    }

    fun onThemeChange(isDarkTheme: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateDarkMode(isDarkTheme)
        }
    }

    fun onDynamicThemeSwitch(isDynamic: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateDynamicTheme(isDynamic)
        }
    }

    fun onNotificationSwitchPress(isEnabled: Boolean) {
        viewModelScope.launch {
            if(isEnabled) {
                settingsRepository.updateNotifications(true)
            } else {
                settingsRepository.updateNotifications(false)
                settingsRepository.setReminderTime(null)
                dailyReminderScheduler.deleteReminder()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun updateReminderTime(hours: Int, minutes: Int) {
        viewModelScope.launch {
            val timeAsLong = LocalTime.of(hours, minutes).toSecondOfDay().toLong()
            settingsRepository.setReminderTime(timeAsLong)
            dailyReminderScheduler.deleteReminder()
            dailyReminderScheduler.scheduleDailyReminder(hours, minutes)
        }
    }
}