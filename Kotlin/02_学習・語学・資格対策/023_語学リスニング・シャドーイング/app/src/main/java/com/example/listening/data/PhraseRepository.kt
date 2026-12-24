package com.example.listening.data

import kotlinx.coroutines.flow.Flow

class PhraseRepository(private val dao: PhraseDao) {
    val phrases: Flow<List<Phrase>> = dao.getPhrases()
    suspend fun seedIfEmpty() {
        if (dao.count() == 0) {
            dao.insert(Phrase(text = "Could you speak a little more slowly?", notes = "もう少しゆっくり話していただけますか？"))
            dao.insert(Phrase(text = "I would like to make a reservation.", notes = "予約をしたいです。"))
            dao.insert(Phrase(text = "How do I get to the train station?", notes = "駅へはどう行けばいいですか？"))
        }
    }
    suspend fun recordPractice(phrase: Phrase, seconds: Int) { dao.update(phrase.copy(practiceCount = phrase.practiceCount + 1, elapsedSeconds = phrase.elapsedSeconds + seconds)) }
}
