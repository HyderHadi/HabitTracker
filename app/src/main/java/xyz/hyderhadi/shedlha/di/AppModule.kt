package xyz.hyderhadi.shedlha.di

import android.content.Context
import androidx.room.Room
import xyz.hyderhadi.shedlha.data.data_source.HabitsDatabase
import xyz.hyderhadi.shedlha.data.repository.HabitOfflineRepositoryImpl
import xyz.hyderhadi.shedlha.data.repository.SettingsScreenRepositoryImpl
import xyz.hyderhadi.shedlha.data.repository.settingsDataStore
import xyz.hyderhadi.shedlha.domain.notification.DailyReminderScheduler
import xyz.hyderhadi.shedlha.domain.notification.DailyReminderSchedulerImpl
import xyz.hyderhadi.shedlha.domain.repository.HabitRepository
import xyz.hyderhadi.shedlha.domain.repository.SettingsRepository


interface AppModule {
    val habitsDatabase: HabitsDatabase
    val habitRepository: HabitRepository
    val settingsRepository: SettingsRepository
    val dailyReminderScheduler: DailyReminderScheduler
}
class AppModuleImpl(
    private val context: Context
): AppModule {
    override val habitsDatabase: HabitsDatabase by lazy {
        Room.databaseBuilder(
            context = context,
            klass = HabitsDatabase::class.java,
            name = HabitsDatabase.DATABASE_NAME
        ).build()
    }

    override val habitRepository: HabitRepository by lazy {
        HabitOfflineRepositoryImpl(habitsDatabase.habitsDao)
    }

    override val settingsRepository: SettingsRepository by lazy {
        SettingsScreenRepositoryImpl(context.settingsDataStore)
    }

    override val dailyReminderScheduler: DailyReminderScheduler by lazy {
        DailyReminderSchedulerImpl(context)
    }
}