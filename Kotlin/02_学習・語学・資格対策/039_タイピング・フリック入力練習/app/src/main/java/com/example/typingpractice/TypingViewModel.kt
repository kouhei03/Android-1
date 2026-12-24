/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.typingpractice

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.typingpractice.data.TypingDatabase
import com.example.typingpractice.data.TypingRepository
import com.example.typingpractice.data.TypingText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TypingHistory(val title: String, val wpm: Float, val accuracy: Float, val at: Long)

class TypingViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TypingRepository(TypingDatabase.getInstance(application).typingTextDao())
    private val _language = MutableStateFlow("すべて")
    private val _difficulty = MutableStateFlow("すべて")
    private val _history = MutableStateFlow<List<TypingHistory>>(emptyList())
    val language: StateFlow<String> = _language.asStateFlow()
    val difficulty: StateFlow<String> = _difficulty.asStateFlow()
    val history: StateFlow<List<TypingHistory>> = _history.asStateFlow()
    val texts: StateFlow<List<TypingText>> = repository.texts
        .combine(_language) { items, lang -> if (lang == "すべて") items else items.filter { it.language == lang } }
        .combine(_difficulty) { items, level -> if (level == "すべて") items else items.filter { it.difficulty == level } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allTexts: StateFlow<List<TypingText>> = repository.texts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    init { viewModelScope.launch { repository.seed() } }
    fun setLanguage(value: String) { _language.value = value }
    fun setDifficulty(value: String) { _difficulty.value = value }
    fun add(title: String, language: String, text: String, difficulty: String) {
        if (title.trim().isEmpty() || text.trim().isEmpty()) return
        viewModelScope.launch { repository.add(TypingText(title = title.trim(), language = language, text = text.trim(), difficulty = difficulty)) }
    }
    fun update(item: TypingText, title: String, language: String, text: String, difficulty: String) {
        if (title.trim().isEmpty() || text.trim().isEmpty()) return
        viewModelScope.launch { repository.update(item.copy(title = title.trim(), language = language, text = text.trim(), difficulty = difficulty)) }
    }
    fun delete(item: TypingText) = viewModelScope.launch { repository.delete(item) }
    fun finish(item: TypingText, wpm: Float, accuracy: Float) {
        val run = TypingHistory(item.title, wpm, accuracy, System.currentTimeMillis())
        _history.value = listOf(run) + _history.value
        viewModelScope.launch {
            repository.update(item.copy(bestWpm = maxOf(item.bestWpm, wpm), bestAccuracy = maxOf(item.bestAccuracy, accuracy)))
        }
    }
}
