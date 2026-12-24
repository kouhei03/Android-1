package com.example.programmingquiz.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "coding_questions")
data class CodingQuestion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val language: String,
    val title: String,
    val question: String,
    val optionsJson: String,
    val answerIndex: Int,
    val explanation: String
)
