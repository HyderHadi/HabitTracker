package xyz.hyderhadi.shedlha

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import org.junit.Before
import xyz.hyderhadi.shedlha.data.data_source.HabitsDao
import xyz.hyderhadi.shedlha.data.data_source.HabitsDatabase


//@RunWith(AndroidJUnit4::class)
//class HabitDaoTest {
//    private lateinit var db: HabitsDatabase
//    private lateinit var dao: HabitsDao
//
//    @Before
//    fun setUp() {
//        val context = ApplicationProvider.getApplicationContext<Context>()
//
//        db = Room.inMemoryDatabaseBuilder(
//            context = context,
//            HabitsDatabase::class.java
//        ).allowMainThreadQueries().build()
//
//        dao = db.habitsDao
//    }
//
//    @After
//    fun tearDown() {
//        db.close()
//    }
//
//    @Test
//    fun insertHabit_thenReadItBack() = runBlocking {
//
//
//        dao.saveHabit(habit = habit)
//        val saved = dao.getAllHabits().first()
//    }
//}