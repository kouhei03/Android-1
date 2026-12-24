package com.example.pomodorotimer.data

import kotlinx.coroutines.flow.Flow

class PomodoroRepository(private val dao: PomodoroSessionDao) {
    fun sessionsSince(startOfDay: Long): Flow<List<PomodoroSession>> = dao.getSessionsSince(startOfDay)

    suspend fun add(taskName: String, phase: String, durationMinutes: Int) {
        dao.insert(
            PomodoroSession(
                taskName = taskName.trim(),
                phase = phase,
                durationMinutes = durationMinutes
            )
        )
    }

    suspend fun delete(session: PomodoroSession) {
        dao.delete(session)
    }
}
