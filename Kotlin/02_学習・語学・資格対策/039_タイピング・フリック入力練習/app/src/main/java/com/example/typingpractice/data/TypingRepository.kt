package com.example.typingpractice.data

import kotlinx.coroutines.flow.Flow

class TypingRepository(private val dao: TypingTextDao) {
    val texts: Flow<List<TypingText>> = dao.getTexts()
    suspend fun seed() {
        if (dao.count() > 0) return
        listOf(
            TypingText(title = "朝の挨拶", language = "日本語", difficulty = "初級", text = "おはようございます。今日も一日頑張りましょう。"),
            TypingText(title = "Hello", language = "英語", difficulty = "初級", text = "Hello, nice to meet you."),
            TypingText(title = "生産性", language = "日本語", difficulty = "中級", text = "小さなタスクを一つずつ完了すると、大きな仕事も着実に進みます。"),
            TypingText(title = "Kotlin", language = "英語", difficulty = "上級", text = "Kotlin makes Android development concise and expressive.")
        ).forEach { dao.insert(it) }
    }
    suspend fun add(text: TypingText) = dao.insert(text)
    suspend fun update(text: TypingText) = dao.update(text)
    suspend fun delete(text: TypingText) = dao.delete(text)
}
