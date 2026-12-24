package com.example.deadlinecountdown.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "deadlines")
data class Deadline(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val dueAtMillis: Long,
    val colorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
