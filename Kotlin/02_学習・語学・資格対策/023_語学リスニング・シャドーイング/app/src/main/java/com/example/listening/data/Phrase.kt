package com.example.listening.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "phrases")
data class Phrase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val notes: String,
    val practiceCount: Int = 0,
    val elapsedSeconds: Int = 0
)
