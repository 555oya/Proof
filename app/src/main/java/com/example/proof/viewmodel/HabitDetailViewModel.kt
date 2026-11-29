package com.example.proof.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proof.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

class HabitDetailViewModel(app: Application) : AndroidViewModel(app) {
    private val db = ProofDatabase.get(app)
    private val habitDao = db.habitDao()
    private val photoDao = db.photoDao()

    private val _habit = MutableStateFlow<Habit?>(null)
    val habit: StateFlow<Habit?> = _habit.asStateFlow()

    private var habitId: String = ""

    val photos: StateFlow<List<PhotoEntry>> = flow {
        if (habitId.isNotEmpty()) emitAll(photoDao.observeForHabit(habitId))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Количество фото за сегодня */
    val photosTodayCount: StateFlow<Int> = photos.map { list ->
        val todayStart = startOfToday()
        val todayEnd = todayStart + 24L * 60 * 60 * 1000
        list.count { it.takenAt in todayStart until todayEnd }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun load(id: String) {
        if (habitId == id) return
        habitId = id
        viewModelScope.launch {
            _habit.value = habitDao.getById(id)
        }
    }

    fun addPhoto(habitId: String, file: File, note: String) {
        viewModelScope.launch {
            photoDao.insert(
                PhotoEntry(
                    habitId = habitId,
                    filePath = file.absolutePath,
                    note = note
                )
            )
        }
    }

    fun deletePhoto(photo: PhotoEntry) {
        viewModelScope.launch {
            photoDao.delete(photo)
            runCatching { File(photo.filePath).delete() }
        }
    }

    private fun startOfToday(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}