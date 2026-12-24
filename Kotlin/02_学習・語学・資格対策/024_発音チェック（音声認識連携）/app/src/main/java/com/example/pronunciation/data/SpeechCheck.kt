package com.example.pronunciation.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "speech_checks")
data class SpeechCheck(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val target: String,
    val transcript: String,
    val score: Int,
    val createdAt: Long = System.currentTimeMillis()
)
