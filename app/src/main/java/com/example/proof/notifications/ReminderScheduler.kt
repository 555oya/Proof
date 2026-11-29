// notifications/ReminderScheduler.kt
package com.example.proof.notifications

import android.content.Context
import androidx.work.*
import com.example.proof.data.Habit
import com.example.proof.data.ReminderMode
import java.util.Calendar
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private fun tag(habitId: String) = "reminder_$habitId"

    /** Полностью сбрасывает и планирует ближайшее напоминание */
    fun reschedule(context: Context, habit: Habit) {
        WorkManager.getInstance(context).cancelAllWorkByTag(tag(habit.id))
        scheduleNext(context, habit)
    }

    /** Планирует одно ближайшее напоминание (OneTimeWorkRequest) */
    fun scheduleNext(context: Context, habit: Habit) {
        if (habit.reminderMode == ReminderMode.OFF) return

        val nextMillis = computeNextTrigger(habit) ?: return
        val delay = (nextMillis - System.currentTimeMillis()).coerceAtLeast(0)

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    ReminderWorker.KEY_HABIT_ID to habit.id,
                    ReminderWorker.KEY_HABIT_NAME to habit.name
                )
            )
            .addTag(tag(habit.id))
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(tag(habit.id), ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(context: Context, habitId: String) {
        WorkManager.getInstance(context).cancelAllWorkByTag(tag(habitId))
    }

    /** Пересоздать расписание для всех привычек (например, после BOOT_COMPLETED) */
    suspend fun rescheduleAll(context: Context, habits: List<Habit>) {
        habits.forEach { reschedule(context, it) }
    }

    /**
     * Вычисляет следующий момент срабатывания (epoch millis) строго после текущего времени.
     */
    private fun computeNextTrigger(habit: Habit): Long? {
        val now = Calendar.getInstance()

        return when (habit.reminderMode) {
            ReminderMode.OFF -> null

            ReminderMode.DAILY_TIMES -> {
                val times = habit.reminderTimes
                if (times.isEmpty()) return null

                var best: Long? = null
                for ((h, m) in times) {
                    val candidate = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, h)
                        set(Calendar.MINUTE, m)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    if (!candidate.after(now)) candidate.add(Calendar.DAY_OF_MONTH, 1)
                    val ms = candidate.timeInMillis
                    if (best == null || ms < best) best = ms
                }
                best
            }

            ReminderMode.INTERVAL -> {
                val from = habit.activeFromHour.coerceIn(0, 23)
                val to = habit.activeToHour.coerceIn(0, 23).let { if (it <= from) 23 else it }
                val step = habit.intervalHours.coerceAtLeast(1)

                // Перебираем слоты от текущего момента до конца следующего дня
                val cursor = Calendar.getInstance().apply {
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                // Начнём с ближайшего слота
                val startOfDay = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, from)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (cursor.before(startOfDay)) cursor.timeInMillis = startOfDay.timeInMillis

                // Ищем первый слот, кратный step от from, после now и внутри [from, to]
                var dayOffset = 0
                while (dayOffset <= 1) {
                    val dayBase = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_MONTH, dayOffset)
                        set(Calendar.HOUR_OF_DAY, from)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    var h = from
                    while (h <= to) {
                        val candidate = (dayBase.clone() as Calendar).apply {
                            set(Calendar.HOUR_OF_DAY, h)
                        }
                        if (candidate.timeInMillis > now.timeInMillis) {
                            return candidate.timeInMillis
                        }
                        h += step
                    }
                    dayOffset++
                }
                null
            }
        }
    }
}