// data/PhotoEntry.kt
package com.example.proof.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "photos",
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId")]
)
data class PhotoEntry(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val filePath: String,
    val note: String = "",
    val takenAt: Long = System.currentTimeMillis()
)