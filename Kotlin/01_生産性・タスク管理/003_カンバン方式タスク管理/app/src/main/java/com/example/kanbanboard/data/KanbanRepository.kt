package com.example.kanbanboard.data

import kotlinx.coroutines.flow.Flow

class KanbanRepository(private val dao: KanbanTaskDao) {
    val tasks: Flow<List<KanbanTask>> = dao.getTasks()

    suspend fun add(title: String, description: String, priority: Int, status: String) {
        dao.insert(
            KanbanTask(
                title = title.trim(),
                description = description.trim(),
                status = status,
                priority = priority
            )
        )
    }

    suspend fun update(task: KanbanTask) {
        dao.update(task.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun delete(task: KanbanTask) {
        dao.delete(task)
    }
}
