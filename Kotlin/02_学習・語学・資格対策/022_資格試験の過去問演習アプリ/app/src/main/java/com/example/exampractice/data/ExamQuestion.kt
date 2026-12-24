package com.example.exampractice.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exam_questions")
data class ExamQuestion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val text: String,
    val options: String,
    val answerIndex: Int,
    val explanation: String
)

@Entity(tableName = "exam_sessions")
data class ExamSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val correct: Int,
    val total: Int,
    val createdAt: Long = System.currentTimeMillis()
)
