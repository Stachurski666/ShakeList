package com.example.shake_list.notifications

import android.content.Context
import androidx.work.*
import java.util.Calendar
import java.util.concurrent.TimeUnit

// Harmonogram powiadomień: planuje lub usuwa codzienne uruchomienie WorkManagera o wybranej godzinie.
object ReminderScheduler {

    // Unikalna nazwa worka, dzięki czemu zawsze mamy tylko jedno zaplanowane przypomnienie.
    private const val UNIQUE_WORK_NAME = "daily_reminder_work"

    // Planowanie jednorazowego worka na najbliższą wskazaną godzinę (potem Worker sam planuje kolejne uruchomienie).
    fun scheduleDaily(context: Context, hour: Int, minute: Int) {
        val delayMinutes = computeInitialDelayMinutes(hour, minute)

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
            .addTag(UNIQUE_WORK_NAME)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                UNIQUE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
    }

    // Wyłączenie przypomnień (usuwa zaplanowany work).
    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
    }

    // Wylicza opóźnienie do najbliższej godziny
    private fun computeInitialDelayMinutes(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()

        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (target.before(now)) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }

        val diffMs = target.timeInMillis - now.timeInMillis
        return TimeUnit.MILLISECONDS.toMinutes(diffMs).coerceAtLeast(0)
    }
}
