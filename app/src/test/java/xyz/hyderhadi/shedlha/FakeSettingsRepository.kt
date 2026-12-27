package xyz.hyderhadi.shedlha

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import xyz.hyderhadi.shedlha.domain.model.SettingsModel
import xyz.hyderhadi.shedlha.domain.repository.SettingsRepository

class FakeSettingsRepository: SettingsRepository {
    private val _currentSettings = MutableStateFlow(
        SettingsModel(
            isDarkTheme = true,
            notificationEnabled = false,
            reminderTime = null,
            hapticFeedBackEnabled = true,
            isDynamicTheme = false
        )
    )

    override val currentSettings: Flow<SettingsModel> =
        _currentSettings.asStateFlow()

    override suspend fun setReminderTime(time: Long?) {
        _currentSettings.update {
            it.copy(reminderTime = time)
        }
    }

    override suspend fun updateDarkMode(enabled: Boolean) {
        _currentSettings.update {
            it.copy(isDarkTheme = enabled)
        }
    }

    override suspend fun updateDynamicTheme(enabled: Boolean) {
        _currentSettings.update {
            it.copy(isDynamicTheme = enabled)
        }
    }

    override suspend fun updateHapticFeedback(enabled: Boolean) {
        _currentSettings.update {
            it.copy(hapticFeedBackEnabled = enabled)
        }
    }

    override suspend fun updateNotifications(enabled: Boolean) {
        _currentSettings.update {
            it.copy(notificationEnabled = enabled)
        }
    }
}