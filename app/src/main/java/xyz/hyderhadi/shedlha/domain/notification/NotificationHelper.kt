package xyz.hyderhadi.shedlha.domain.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import xyz.hyderhadi.shedlha.MainActivity
import xyz.hyderhadi.shedlha.R

class NotificationHelper(
    private val context: Context
) {
    companion object {
        const val HABIT_CHANNEL_ID = "habits_notification"
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun createNotificationChannel() {
        val habitNotificationChannel = NotificationChannel(
            HABIT_CHANNEL_ID,
            "Habits app alarm notification",
            NotificationManager.IMPORTANCE_HIGH
        )
        habitNotificationChannel.description = "A notification that reminds of unfinished habits"
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(habitNotificationChannel)
    }

    fun showHabitAppSingleNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntentForMainActivity = PendingIntent.getActivity(
            context,
            1,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, HABIT_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_adaptive_fore)
            .setContentTitle("Unfinished tasks")
            .setContentText("Hey! You have unfinished tasks, check it out")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntentForMainActivity)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.notify(1, notification)
    }
}