package com.example.studytimer.data

import kotlinx.coroutines.flow.Flow

class StudyRepository(private val dao: StudyDao) {
    val categories: Flow<List<StudyCategory>> = dao.getCategories()
    val logs: Flow<List<StudyLog>> = dao.getLogs()
    suspend fun seedIfEmpty() {
        if (dao.categoryCount() == 0) {
            dao.insertCategory(StudyCategory(name = "英語")); dao.insertCategory(StudyCategory(name = "数学")); dao.insertCategory(StudyCategory(name = "資格対策")); dao.insertCategory(StudyCategory(name = "読書"))
        }
    }
    suspend fun addCategory(name: String) { if (name.isNotBlank()) dao.insertCategory(StudyCategory(name = name.trim())) }
    suspend fun addLog(category: StudyCategory, durationSeconds: Int) { dao.insertLog(StudyLog(categoryId = category.id, categoryName = category.name, durationSeconds = durationSeconds, startedAt = System.currentTimeMillis() - durationSeconds * 1000L)) }
    suspend fun updateLog(log: StudyLog) { dao.updateLog(log) }
    suspend fun deleteLog(log: StudyLog) { dao.deleteLog(log) }
}
