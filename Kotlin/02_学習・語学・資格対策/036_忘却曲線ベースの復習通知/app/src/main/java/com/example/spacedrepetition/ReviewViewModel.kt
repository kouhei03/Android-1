/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.spacedrepetition

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spacedrepetition.data.ReviewCard
import com.example.spacedrepetition.data.ReviewDatabase
import com.example.spacedrepetition.data.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ブロック設定: 列挙型。固定値と表示ラベルを型安全に管理します。
enum class ReviewFilter(val label: String) { ALL("すべて"), DUE("復習予定"), SEARCH("検索") }

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class ReviewViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ReviewRepository(ReviewDatabase.getInstance(application).reviewCardDao())
    private val _filter = MutableStateFlow(ReviewFilter.ALL)
    private val _query = MutableStateFlow("")
    val filter: StateFlow<ReviewFilter> = _filter.asStateFlow()
    val query: StateFlow<String> = _query.asStateFlow()

    val cards: StateFlow<List<ReviewCard>> = repository.cards
        .combine(_filter) { items, selected ->
            items.filter { card ->
                if (selected == ReviewFilter.DUE) card.nextReviewAt <= System.currentTimeMillis() else true
            }
        }.combine(_query) { items, text ->
            if (text.isBlank()) items else items.filter {
                it.front.contains(text, true) || it.back.contains(text, true)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allCards: StateFlow<List<ReviewCard>> =
        repository.cards.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init { viewModelScope.launch { repository.seed() } }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setFilter(value: ReviewFilter) { _filter.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setQuery(value: String) { _query.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun add(front: String, back: String) {
        if (front.trim().isEmpty() || back.trim().isEmpty()) return
        viewModelScope.launch { repository.add(front, back) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun update(card: ReviewCard, front: String, back: String) {
        if (front.trim().isEmpty() || back.trim().isEmpty()) return
        viewModelScope.launch { repository.update(card.copy(front = front.trim(), back = back.trim())) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun delete(card: ReviewCard) = viewModelScope.launch { repository.delete(card) }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun schedule(card: ReviewCard, grade: String) {
        val now = System.currentTimeMillis()
        val day = 24L * 60L * 60L * 1000L
        val result = when (grade) {
            "again" -> card.copy(intervalDays = 1, ease = (card.ease - 0.2f).coerceAtLeast(1.3f), nextReviewAt = now + 10L * 60L * 1000L)
            "good" -> card.copy(intervalDays = if (card.reviews == 0) 3 else (card.intervalDays * 2), ease = card.ease, nextReviewAt = now + (if (card.reviews == 0) 3 else card.intervalDays * 2).toLong() * day)
            else -> card.copy(intervalDays = (card.intervalDays * card.ease).toInt().coerceAtLeast(4), ease = (card.ease + 0.15f).coerceAtMost(3.0f), nextReviewAt = now + (card.intervalDays * card.ease).toInt().coerceAtLeast(4).toLong() * day)
        }
        viewModelScope.launch { repository.update(result.copy(reviews = card.reviews + 1, lastReviewedAt = now)) }
    }
}
