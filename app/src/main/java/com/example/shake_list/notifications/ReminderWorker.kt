package com.example.shake_list.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.shake_list.MainActivity
import com.example.shake_list.R
import com.example.shake_list.data.repository.TaskRepository
import com.example.shake_list.preferences.ShakePreferences

// Worker uruchamiany z WorkManagera: sprawdza warunek czy dziś wykonano zadanie i moze wysłać powiadmienie
class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        // Id kanału powiadomień (Android 8+)
        const val CHANNEL_ID = "shake_list_reminders"
        const val NOTIFICATION_ID = 1001
    }

    override suspend fun doWork(): Result {
        val prefs = ShakePreferences(applicationContext)

        // Jeśli użytkownik wyłączył przypomnienia nic sie nie dzieje
        if (!prefs.getNotificationsEnabled()) return Result.success()

        // Warunek: powiadom tylko wtedy, gdy dziś nie wykonano żadnego zadania
        val repo = TaskRepository(applicationContext)
        val doneToday = repo.wasAnythingDoneToday()
        if (doneToday) return Result.success()

        showNotification()
        return Result.success()
    }

    // Buduje i wyświetla powiadomienie, które po kliknięciu otwiera aplikację
    private fun showNotification() {
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createChannelIfNeeded(nm)

        val openAppIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = applicationContext.getString(R.string.notif_title)
        val text = applicationContext.getString(R.string.notif_text)

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        nm.notify(NOTIFICATION_ID, notification)
    }

    // Tworzy kanał powiadomień wymagany na Android 8+
    private fun createChannelIfNeeded(nm: NotificationManager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val name = applicationContext.getString(R.string.notif_channel_name)
        val desc = applicationContext.getString(R.string.notif_channel_desc)

        val channel = NotificationChannel(
            CHANNEL_ID,
            name,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = desc }

        nm.createNotificationChannel(channel)
    }
}