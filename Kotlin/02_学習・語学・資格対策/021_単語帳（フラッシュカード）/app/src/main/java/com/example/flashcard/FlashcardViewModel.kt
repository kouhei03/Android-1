/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.flashcard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcard.data.Flashcard
import com.example.flashcard.data.FlashcardDatabase
import com.example.flashcard.data.FlashcardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FlashcardViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FlashcardRepository(FlashcardDatabase.getInstance(application).flashcardDao())
    val decks: StateFlow<List<com.example.flashcard.data.FlashcardDeck>> = repository.decks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _selectedDeckId = MutableStateFlow<Long?>(null)
    val selectedDeckId: StateFlow<Long?> = _selectedDeckId

    val cards: StateFlow<List<Flashcard>> = _selectedDeckId.flatMapLatest { id ->
        if (id == null) kotlinx.coroutines.flow.flowOf(emptyList()) else repository.cards(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init { viewModelScope.launch { repository.seedIfEmpty() } }
    fun selectDeck(id: Long) { _selectedDeckId.value = id }
    fun backToDecks() { _selectedDeckId.value = null }
    fun addDeck(title: String) { if (title.isNotBlank()) viewModelScope.launch { repository.addDeck(title) } }
    fun grade(card: Flashcard, grade: String) { viewModelScope.launch { repository.grade(card, grade) } }
}
