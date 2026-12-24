package com.example.typingpractice.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "typing_texts")
data class TypingText(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val language: String,
    val text: String,
    val difficulty: String,
    val bestWpm: Float = 0f,
    val bestAccuracy: Float = 0f
)
