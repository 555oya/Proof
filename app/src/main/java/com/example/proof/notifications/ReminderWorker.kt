package com.example.proof.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.proof.MainActivity
import com.example.proof.R
import com.example.proof.data.ProofDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val habitId = inputData.getString(KEY_HABIT_ID) ?: return Result.failure()
        val habitName = inputData.getString(KEY_HABIT_NAME) ?: ""
        showNotification(habitId, habitName)

        withContext(Dispatchers.IO) {
            val habit = ProofDatabase.get(applicationContext).habitDao().getById(habitId)
            if (habit != null) {
                ReminderScheduler.scheduleNext(applicationContext, habit)
            }
        }
        return Result.success()
    }

    private fun showNotification(habitId: String, habitName: String) {
        val channelId = "habit_reminders"
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(
                channelId,
                applicationContext.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
        )

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            putExtra("habitId", habitId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, habitId.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentTitle(applicationContext.getString(R.string.notif_title))
            .setContentText(applicationContext.getString(R.string.notif_text, habitName))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(habitId.hashCode(), notification)
    }

    companion object {
        const val KEY_HABIT_ID = "habit_id"
        const val KEY_HABIT_NAME = "habit_name"
    }
}