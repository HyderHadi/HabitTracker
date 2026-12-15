package xyz.hyderhadi.shedlha

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import xyz.hyderhadi.shedlha.di.AppModule
import xyz.hyderhadi.shedlha.di.AppModuleImpl
import xyz.hyderhadi.shedlha.domain.notification.NotificationHelper

class HabitApp: Application() {

    companion object {
        lateinit var appModule: AppModule
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()
        appModule = AppModuleImpl(this)
        NotificationHelper(this).createNotificationChannel()
    }
}