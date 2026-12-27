package xyz.hyderhadi.shedlha

import xyz.hyderhadi.shedlha.domain.notification.DailyReminderScheduler

class FakeDailyReminderScheduler: DailyReminderScheduler {

    var scheduledHour: Int? = null
    var scheduledMinute: Int? = null
    var isCancelled = false
    var isScheduled = false

    override fun deleteReminder() {
        isCancelled = true
        isScheduled = false
    }

    override fun scheduleDailyReminder(hour: Int, minute: Int) {
        scheduledHour = hour
        scheduledMinute = minute
        isScheduled = true
        isCancelled = false
    }
}