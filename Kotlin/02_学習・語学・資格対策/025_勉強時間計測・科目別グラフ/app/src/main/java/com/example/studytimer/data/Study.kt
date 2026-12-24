package com.example.studytimer.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_categories")
data class StudyCategory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(tableName = "study_logs")
data class StudyLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val categoryName: String,
    val durationSeconds: Int,
    val startedAt: Long,
    val createdAt: Long = System.currentTimeMillis()
)
