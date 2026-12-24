/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.listening

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.listening.data.Phrase
import com.example.listening.data.PhraseDatabase
import com.example.listening.data.PhraseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ListeningViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhraseRepository(PhraseDatabase.getInstance(application).phraseDao())
    val phrases: StateFlow<List<Phrase>> = repository.phrases.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    init { viewModelScope.launch { repository.seedIfEmpty() } }
    fun recordPractice(phrase: Phrase, seconds: Int) { viewModelScope.launch { repository.recordPractice(phrase, seconds) } }
}
