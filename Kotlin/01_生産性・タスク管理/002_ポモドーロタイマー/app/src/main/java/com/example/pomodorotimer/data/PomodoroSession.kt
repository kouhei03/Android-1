package com.example.pomodorotimer.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pomodoro_sessions")
data class PomodoroSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val taskName: String,
    val phase: String,
    val durationMinutes: Int,
    val completedAt: Long = System.currentTimeMillis()
)
