package com.example.spacedrepetition.data

import kotlinx.coroutines.flow.Flow

class ReviewRepository(private val dao: ReviewCardDao) {
    val cards: Flow<List<ReviewCard>> = dao.getCards()

    suspend fun seed() {
        if (dao.count() > 0) return
        val now = System.currentTimeMillis()
        listOf(
            ReviewCard(front = "日本語", back = "Japanese", nextReviewAt = now),
            ReviewCard(front = "分散学習", back = "間隔を空けて繰り返す学習", nextReviewAt = now),
            ReviewCard(front = "Photosynthesis", back = "光合成", nextReviewAt = now)
        ).forEach { dao.insert(it) }
    }
    suspend fun add(front: String, back: String) = dao.insert(ReviewCard(front = front.trim(), back = back.trim()))
    suspend fun update(card: ReviewCard) = dao.update(card)
    suspend fun delete(card: ReviewCard) = dao.delete(card)
}
