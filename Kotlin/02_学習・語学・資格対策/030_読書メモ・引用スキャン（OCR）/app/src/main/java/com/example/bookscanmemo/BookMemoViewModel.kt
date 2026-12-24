/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.bookscanmemo

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookscanmemo.data.BookMemo
import com.example.bookscanmemo.data.BookMemoDatabase
import com.example.bookscanmemo.data.BookMemoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class BookMemoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BookMemoRepository(BookMemoDatabase.getInstance(application).bookMemoDao())
    private val query = MutableStateFlow("")
    private val favoritesOnly = MutableStateFlow(false)
    val memos: StateFlow<List<BookMemo>> = repository.memos.combine(query) { items, text ->
        if (text.isBlank()) items else items.filter {
            it.title.contains(text, true) || it.author.contains(text, true) || it.quote.contains(text, true) || it.memo.contains(text, true)
        }
    }.combine(favoritesOnly) { items, onlyFavorites ->
        if (onlyFavorites) items.filter { it.isFavorite } else items
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setQuery(value: String) { query.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setFavoritesOnly(value: Boolean) { favoritesOnly.value = value }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun add(title: String, author: String, quote: String, memo: String, page: Int) {
        viewModelScope.launch { repository.insert(BookMemo(title = title, author = author, quote = quote, memo = memo, page = page)) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun update(item: BookMemo, title: String, author: String, quote: String, memo: String, page: Int) {
        viewModelScope.launch { repository.update(item.copy(title = title, author = author, quote = quote, memo = memo, page = page)) }
    }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun toggleFavorite(item: BookMemo) { viewModelScope.launch { repository.update(item.copy(isFavorite = !item.isFavorite)) } }
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun delete(item: BookMemo) { viewModelScope.launch { repository.delete(item) } }
}
