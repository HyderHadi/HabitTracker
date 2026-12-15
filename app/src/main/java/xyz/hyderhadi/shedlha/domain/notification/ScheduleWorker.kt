package xyz.hyderhadi.shedlha.domain.notification

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.flow.first
import xyz.hyderhadi.shedlha.HabitApp
import java.time.LocalDate

class ScheduleWorker(
    private val context: Context,
    params: WorkerParameters
): CoroutineWorker(context, params) {
    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("RestrictedApi")
    override suspend fun doWork(): Result {
        return try {
            val repository = HabitApp.appModule.habitRepository

            val unfinishedHabitsForToday = repository.getTodayUnfinishedHabitsCount(
                dayEpochDay = LocalDate.now().toEpochDay(),
                todayAsNumber = (LocalDate.now().dayOfWeek.value % 7 + 1).toLong()
            ).first()

            if(unfinishedHabitsForToday > 0) {
                NotificationHelper(context)
                    .showHabitAppSingleNotification()
            }
            Result.Success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}