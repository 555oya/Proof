// data/PhotoDao.kt
package com.example.proof.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {
    @Query("SELECT * FROM photos WHERE habitId = :habitId ORDER BY takenAt DESC")
    fun observeForHabit(habitId: String): Flow<List<PhotoEntry>>

    @Query("SELECT * FROM photos WHERE habitId = :habitId AND takenAt >= :from AND takenAt < :to LIMIT 1")
    suspend fun findInRange(habitId: String, from: Long, to: Long): PhotoEntry?

    @Insert
    suspend fun insert(photo: PhotoEntry)

    @Delete
    suspend fun delete(photo: PhotoEntry)
}