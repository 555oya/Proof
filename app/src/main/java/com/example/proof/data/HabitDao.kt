// data/HabitDao.kt
package com.example.proof.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Habit>>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getById(id: String): Habit?

    @Query("SELECT COUNT(*) FROM habits")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(habit: Habit)

    @Delete
    suspend fun delete(habit: Habit)

    @Query("SELECT * FROM habits")
    suspend fun getAllOnce(): List<Habit>
}