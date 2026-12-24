/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.kanjipractice

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kanjipractice.data.KanjiCard
import com.example.kanjipractice.data.KanjiPracticeDatabase
import com.example.kanjipractice.data.KanjiPracticeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KanjiPracticeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = KanjiPracticeRepository(KanjiPracticeDatabase.getInstance(application).kanjiCardDao())
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()
    private val _level = MutableStateFlow("すべて")
    val level: StateFlow<String> = _level.asStateFlow()
    val cards: StateFlow<List<KanjiCard>> = repository.cards
        .combine(_query) { items, q -> items to q }
        .combine(_level) { pair, level -> pair.first.filter { card ->
            (level == "すべて" || card.level == level) &&
            (pair.second.isBlank() || card.character.contains(pair.second) || card.meaning.contains(pair.second))
        } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allCards: StateFlow<List<KanjiCard>> = repository.cards.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    init { viewModelScope.launch { repository.seedIfEmpty() } }
    fun setQuery(value: String) { _query.value = value }
    fun setLevel(value: String) { _level.value = value }
    fun add(card: KanjiCard) { viewModelScope.launch { repository.insert(card) } }
    fun update(card: KanjiCard) { viewModelScope.launch { repository.update(card) } }
    fun delete(card: KanjiCard) { viewModelScope.launch { repository.delete(card) } }
    fun setMastery(card: KanjiCard, mastery: Int) { update(card.copy(mastery = mastery.coerceIn(0, 5))) }
}
