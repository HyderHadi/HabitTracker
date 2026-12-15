package xyz.hyderhadi.shedlha.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import xyz.hyderhadi.shedlha.domain.model.SettingsModel
import xyz.hyderhadi.shedlha.domain.repository.SettingsRepository


val Context.settingsDataStore by preferencesDataStore(name = "settings")

class SettingsScreenRepositoryImpl(
    private val dataStore: DataStore<Preferences>
): SettingsRepository {

    private object PreferencesKeys {
        val DARK_MODE = booleanPreferencesKey("dark_mode_enabled")
        val NOTIFICATION = booleanPreferencesKey("notifications_enabled")
        val REMINDER_TIME = longPreferencesKey("reminder_time")
        val HAPTIC_FEEDBACK_ENABLED = booleanPreferencesKey("haptic_feedback_enabled")
        val DYNAMIC_THEME = booleanPreferencesKey("dynamic_theme")
    }

    override val currentSettings: Flow<SettingsModel> = dataStore.data
        .catch { exception ->
            if(exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            SettingsModel(
                isDarkTheme = preferences[PreferencesKeys.DARK_MODE] ?: true,
                notificationEnabled = preferences[PreferencesKeys.NOTIFICATION] ?: false,
                reminderTime = preferences[PreferencesKeys.REMINDER_TIME],
                hapticFeedBackEnabled = preferences[PreferencesKeys.HAPTIC_FEEDBACK_ENABLED] ?: true,
                isDynamicTheme = preferences[PreferencesKeys.DYNAMIC_THEME] ?: false
            )
        }


    override suspend fun updateDarkMode(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.DARK_MODE] = enabled }
    }

    override suspend fun setReminderTime(time: Long?) {
        dataStore.edit {
            if(time == null) {
                it.remove(PreferencesKeys.REMINDER_TIME)
            } else {
                it[PreferencesKeys.REMINDER_TIME] = time
            }
        }
    }

    override suspend fun updateHapticFeedback(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.HAPTIC_FEEDBACK_ENABLED] = enabled }
    }

    override suspend fun updateNotifications(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.NOTIFICATION] = enabled }
    }

    override suspend fun updateDynamicTheme(enabled: Boolean) {
        dataStore.edit { it[PreferencesKeys.DYNAMIC_THEME] = enabled }
    }
}