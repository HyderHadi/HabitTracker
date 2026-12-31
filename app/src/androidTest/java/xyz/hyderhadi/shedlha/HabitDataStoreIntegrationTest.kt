package xyz.hyderhadi.shedlha

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import xyz.hyderhadi.shedlha.data.repository.SettingsScreenRepositoryImpl
import java.io.File
import java.time.LocalTime


@RunWith(AndroidJUnit4::class)
class HabitDataStoreIntegrationTest {

    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var repositoryImpl: SettingsScreenRepositoryImpl
    private lateinit var testFile: File
    private val testScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    @Before
    fun setup() {
        testFile = File(
            InstrumentationRegistry
                .getInstrumentation()
                .targetContext.cacheDir,
            "test.preferences_pb"
        )

        testFile.delete()
        dataStore = PreferenceDataStoreFactory.create(
            produceFile = { testFile },
            scope = testScope
        )
        repositoryImpl = SettingsScreenRepositoryImpl(dataStore)
    }

    @After
    fun destruct() {
        testScope.cancel()
        testFile.delete()
    }

    @Test
    fun update_dark_mode_boolean_value() = runTest {
        repositoryImpl.updateDarkMode(false)
        val result = repositoryImpl.currentSettings.first().isDarkTheme
        assertFalse(result)
    }

    @Test
    fun set_reminder_time_sets_up_time() = runTest {
        repositoryImpl.setReminderTime(LocalTime.now().toSecondOfDay().toLong())
        val result = repositoryImpl.currentSettings.first().reminderTime
        assertEquals(LocalTime.now().toSecondOfDay().toLong(), result)
    }

    @Test
    fun update_haptic_feedback_status() = runTest {
        repositoryImpl.updateHapticFeedback(false)
        val result = repositoryImpl.currentSettings.first().hapticFeedBackEnabled
        assertFalse(result)
    }

    @Test
    fun update_notifications_status() = runTest {
        repositoryImpl.updateNotifications(true)
        val result = repositoryImpl.currentSettings.first().notificationEnabled
        assertTrue(result)
    }

    @Test
    fun update_dynamic_theme_status() = runTest {
        repositoryImpl.updateDynamicTheme(true)
        val result = repositoryImpl.currentSettings.first().isDynamicTheme
        assertTrue(result)
    }
}