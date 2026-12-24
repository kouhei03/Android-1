package com.example.kanbanboard.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kanban_tasks")
data class KanbanTask(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val status: String = "TODO",
    val priority: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
