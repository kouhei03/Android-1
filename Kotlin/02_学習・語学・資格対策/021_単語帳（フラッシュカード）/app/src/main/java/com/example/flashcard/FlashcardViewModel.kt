/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.flashcard

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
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

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class FlashcardViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FlashcardRepository(FlashcardDatabase.getInstance(application).flashcardDao())
    val decks: StateFlow<List<com.example.flashcard.data.FlashcardDeck>> = repository.decks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _selectedDeckId = MutableStateFlow<Long?>(null)
    val selectedDeckId: StateFlow<Long?> = _selectedDeckId

    val cards: StateFlow<List<Flashcard>> = _selectedDeckId.flatMapLatest { id ->
        if (id == null) kotlinx.coroutines.flow.flowOf(emptyList()) else repository.cards(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init { viewModelScope.launch { repository.seedIfEmpty() } }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun selectDeck(id: Long) { _selectedDeckId.value = id }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun backToDecks() { _selectedDeckId.value = null }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun addDeck(title: String) { if (title.isNotBlank()) viewModelScope.launch { repository.addDeck(title) } }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun grade(card: Flashcard, grade: String) { viewModelScope.launch { repository.grade(card, grade) } }
}
