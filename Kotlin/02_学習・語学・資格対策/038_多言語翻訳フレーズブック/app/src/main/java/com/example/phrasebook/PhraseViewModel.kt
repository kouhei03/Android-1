/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.phrasebook

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.phrasebook.data.PhraseDatabase
import com.example.phrasebook.data.PhraseRepository
import com.example.phrasebook.data.TranslationPhrase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class PhraseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhraseRepository(PhraseDatabase.getInstance(application).phraseDao())
    private val _query = MutableStateFlow("")
    private val _pair = MutableStateFlow("すべて")
    private val _favoritesOnly = MutableStateFlow(false)
    val query: StateFlow<String> = _query.asStateFlow()
    val pair: StateFlow<String> = _pair.asStateFlow()
    val favoritesOnly: StateFlow<Boolean> = _favoritesOnly.asStateFlow()
    val phrases: StateFlow<List<TranslationPhrase>> = repository.phrases
        .combine(_query) { items, text -> if (text.isBlank()) items else items.filter { it.sourceText.contains(text, true) || it.targetText.contains(text, true) } }
        .combine(_pair) { items, selected -> if (selected == "すべて") items else items.filter { "${it.sourceLang}→${it.targetLang}" == selected } }
        .combine(_favoritesOnly) { items, favorite -> if (favorite) items.filter { it.isFavorite } else items }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allPhrases: StateFlow<List<TranslationPhrase>> = repository.phrases.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    init { viewModelScope.launch { repository.seed() } }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setQuery(value: String) { _query.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setPair(value: String) { _pair.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setFavoritesOnly(value: Boolean) { _favoritesOnly.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun add(source: String, target: String, sourceLang: String, targetLang: String) {
        if (source.trim().isEmpty() || target.trim().isEmpty()) return
        viewModelScope.launch { repository.add(TranslationPhrase(sourceText = source.trim(), targetText = target.trim(), sourceLang = sourceLang, targetLang = targetLang)) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun update(phrase: TranslationPhrase, source: String, target: String, sourceLang: String, targetLang: String) {
        if (source.trim().isEmpty() || target.trim().isEmpty()) return
        viewModelScope.launch { repository.update(phrase.copy(sourceText = source.trim(), targetText = target.trim(), sourceLang = sourceLang, targetLang = targetLang)) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun toggleFavorite(phrase: TranslationPhrase) = viewModelScope.launch { repository.update(phrase.copy(isFavorite = !phrase.isFavorite)) }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun delete(phrase: TranslationPhrase) = viewModelScope.launch { repository.delete(phrase) }
}
