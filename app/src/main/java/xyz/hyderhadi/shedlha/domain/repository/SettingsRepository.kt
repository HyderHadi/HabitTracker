package xyz.hyderhadi.shedlha.domain.repository

import kotlinx.coroutines.flow.Flow
import xyz.hyderhadi.shedlha.domain.model.SettingsModel


interface SettingsRepository {

    val currentSettings: Flow<SettingsModel>

    suspend fun updateDarkMode(enabled: Boolean)

    suspend fun updateNotifications(enabled: Boolean)

    suspend fun setReminderTime(time: Long?)

    suspend fun updateHapticFeedback(enabled: Boolean)

    suspend fun updateDynamicTheme(enabled: Boolean)
}