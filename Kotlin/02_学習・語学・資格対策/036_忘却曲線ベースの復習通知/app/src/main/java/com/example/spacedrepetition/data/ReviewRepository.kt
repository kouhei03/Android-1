/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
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
