package com.example.dailyphrase.data

import kotlinx.coroutines.flow.Flow

class PhraseRepository(private val dao: PhraseDao) {
    val phrases: Flow<List<Phrase>> = dao.getPhrases()
    suspend fun seedIfNeeded() {
        if (dao.count() == 0) {
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.JAPAN).format(java.util.Date())
            dao.insertAll(listOf(
                Phrase(text = "One step at a time.", reading = "ワン ステップ アット ア タイム", translation = "一歩ずつ進めばいい。", shownDate = today),
                Phrase(text = "Small habits make big changes.", reading = "スモール ハビッツ メイク ビッグ チェンジズ", translation = "小さな習慣が大きな変化を生む。", shownDate = today),
                Phrase(text = "Keep moving forward.", reading = "キープ ムービング フォワード", translation = "前に進み続けよう。", shownDate = today),
                Phrase(text = "Practice makes progress.", reading = "プラクティス メイクス プログレス", translation = "練習は成長を生む。", shownDate = today)
            ))
        }
    }
    suspend fun toggleFavorite(phrase: Phrase) = dao.update(phrase.copy(isFavorite = !phrase.isFavorite))
}
