// data/Habit.kt
package com.example.proof.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class ReminderMode { DAILY_TIMES, INTERVAL, OFF }

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val reminderMode: ReminderMode = ReminderMode.DAILY_TIMES,
    // "09:00,13:30,20:00" — только для DAILY_TIMES
    val reminderTimesRaw: String = "09:00",
    val intervalHours: Int = 2,
    val activeFromHour: Int = 8,
    val activeToHour: Int = 22,
    val createdAt: Long = System.currentTimeMillis()
) {
    val reminderTimes: List<Pair<Int, Int>>
        get() = reminderTimesRaw.split(",")
            .mapNotNull { part ->
                val p = part.trim().split(":")
                val h = p.getOrNull(0)?.toIntOrNull()
                val m = p.getOrNull(1)?.toIntOrNull()
                if (h != null && m != null && h in 0..23 && m in 0..59) h to m else null
            }
}