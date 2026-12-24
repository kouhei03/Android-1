/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.kanjipractice

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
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

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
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
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setQuery(value: String) { _query.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setLevel(value: String) { _level.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun add(card: KanjiCard) { viewModelScope.launch { repository.insert(card) } }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun update(card: KanjiCard) { viewModelScope.launch { repository.update(card) } }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun delete(card: KanjiCard) { viewModelScope.launch { repository.delete(card) } }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setMastery(card: KanjiCard, mastery: Int) { update(card.copy(mastery = mastery.coerceIn(0, 5))) }
}
