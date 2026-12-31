package xyz.hyderhadi.shedlha.domain.notification

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

interface DailyReminderScheduler {
    fun scheduleDailyReminder(hour: Int, minute: Int)
    fun deleteReminder()
}

class DailyReminderSchedulerImpl(
    private val context: Context
): DailyReminderScheduler {

    private val scheduleWorkManager = WorkManager.getInstance(context)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun scheduleDailyReminder(
        hour: Int,
        minute: Int
    ) {
        val now = LocalDateTime.now()
        var reminderTime = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if(reminderTime.isBefore(now)) {
            reminderTime = reminderTime.plusDays(1)
        }

        val delayMinutesToReminder = Duration.between(now, reminderTime).toMinutes()

        val workRequest = PeriodicWorkRequestBuilder<ScheduleWorker>(
            repeatInterval = 24,
            repeatIntervalTimeUnit = TimeUnit.HOURS
        )
            .setInitialDelay(delayMinutesToReminder, TimeUnit.MINUTES)
            .build()

        scheduleWorkManager.enqueueUniquePeriodicWork(
            "daily_unfinished_habits_reminder",
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    override fun deleteReminder() {
        scheduleWorkManager.cancelUniqueWork("daily_unfinished_habits_reminder")
    }
}