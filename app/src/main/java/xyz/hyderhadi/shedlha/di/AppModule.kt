package xyz.hyderhadi.shedlha.di

import android.content.Context
import androidx.room.Room
import xyz.hyderhadi.shedlha.data.data_source.HabitsDatabase
import xyz.hyderhadi.shedlha.data.repository.HabitOfflineRepositoryImpl
import xyz.hyderhadi.shedlha.domain.repository.HabitRepository


interface AppModule {
    val habitsDatabase: HabitsDatabase
    val habitRepository: HabitRepository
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
}