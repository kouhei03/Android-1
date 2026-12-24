package com.example.flashcard.data

import kotlinx.coroutines.flow.Flow

class FlashcardRepository(private val dao: FlashcardDao) {
    val decks: Flow<List<FlashcardDeck>> = dao.getDecks()
    fun cards(deckId: Long): Flow<List<Flashcard>> = dao.getCards(deckId)

    suspend fun addDeck(title: String) {
        val deckId = dao.insertDeck(FlashcardDeck(title = title.trim()))
        dao.insertCard(Flashcard(deckId = deckId, question = "apple", answer = "りんご"))
        dao.insertCard(Flashcard(deckId = deckId, question = "study", answer = "勉強する"))
    }
    suspend fun grade(card: Flashcard, grade: String) { dao.updateCard(card.copy(grade = grade, reviewedAt = System.currentTimeMillis())) }
    suspend fun seedIfEmpty() {
        if (dao.cardCount() == 0) {
            val id = dao.insertDeck(FlashcardDeck(title = "英単語 基礎"))
            dao.insertCard(Flashcard(deckId = id, question = "schedule", answer = "予定"))
            dao.insertCard(Flashcard(deckId = id, question = "improve", answer = "改善する"))
            val id2 = dao.insertDeck(FlashcardDeck(title = "旅行フレーズ"))
            dao.insertCard(Flashcard(deckId = id2, question = "Where is the station?", answer = "駅はどこですか？"))
        }
    }
}
