// data/ProofDatabase.kt
package com.example.proof.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Habit::class, PhotoEntry::class], version = 1, exportSchema = false)
abstract class ProofDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun photoDao(): PhotoDao

    companion object {
        @Volatile private var INSTANCE: ProofDatabase? = null
        fun get(context: Context): ProofDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ProofDatabase::class.java,
                    "proof.db"
                ).build().also { INSTANCE = it }
            }
    }
}