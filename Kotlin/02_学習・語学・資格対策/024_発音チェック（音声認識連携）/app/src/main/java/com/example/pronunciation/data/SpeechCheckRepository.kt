package com.example.pronunciation.data

import kotlinx.coroutines.flow.Flow

class SpeechCheckRepository(private val dao: SpeechCheckDao) {
    val checks: Flow<List<SpeechCheck>> = dao.getChecks()
    suspend fun save(target: String, transcript: String, score: Int) { dao.insert(SpeechCheck(target = target.trim(), transcript = transcript.trim(), score = score)) }
}
