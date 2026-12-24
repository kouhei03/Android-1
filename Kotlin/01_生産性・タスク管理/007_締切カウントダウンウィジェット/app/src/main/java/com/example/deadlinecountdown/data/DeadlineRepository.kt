package com.example.deadlinecountdown.data

import kotlinx.coroutines.flow.Flow

class DeadlineRepository(private val dao: DeadlineDao) {
    val deadlines: Flow<List<Deadline>> = dao.getDeadlines()

    suspend fun add(title: String, dueAtMillis: Long, colorIndex: Int) {
        dao.insert(
            Deadline(
                title = title.trim(),
                dueAtMillis = dueAtMillis,
                colorIndex = colorIndex
            )
        )
    }

    suspend fun update(deadline: Deadline) {
        dao.update(deadline)
    }

    suspend fun delete(deadline: Deadline) {
        dao.delete(deadline)
    }

    suspend fun nextUpcoming(now: Long): Deadline? = dao.getNextUpcoming(now)
}
