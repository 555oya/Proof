package com.example.proof.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proof.data.*
import com.example.proof.notifications.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HabitListViewModel(app: Application) : AndroidViewModel(app) {
    private val db = ProofDatabase.get(app)
    private val habitDao = db.habitDao()
    private val userPrefs = UserPreferences(app)

    val habits = habitDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isPro = userPrefs.isPro
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun createHabit(
        name: String,
        mode: ReminderMode,
        times: List<Pair<Int, Int>>,
        intervalHours: Int,
        activeFrom: Int,
        activeTo: Int
    ) {
        viewModelScope.launch {
            val habit = Habit(
                name = name,
                reminderMode = mode,
                reminderTimesRaw = times.joinToString(",") { "%02d:%02d".format(it.first, it.second) },
                intervalHours = intervalHours,
                activeFromHour = activeFrom,
                activeToHour = activeTo
            )
            habitDao.upsert(habit)
            ReminderScheduler.reschedule(getApplication(), habit)
        }
    }

    fun updateHabit(habit: Habit) {
        viewModelScope.launch {
            habitDao.upsert(habit)
            ReminderScheduler.reschedule(getApplication(), habit)
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            ReminderScheduler.cancel(getApplication(), habit.id)
            habitDao.delete(habit)
        }
    }
}