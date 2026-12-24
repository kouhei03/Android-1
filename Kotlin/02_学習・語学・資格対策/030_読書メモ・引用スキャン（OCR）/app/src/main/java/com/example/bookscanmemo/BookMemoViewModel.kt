/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.bookscanmemo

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
    fun setQuery(value: String) { query.value = value }
    fun setFavoritesOnly(value: Boolean) { favoritesOnly.value = value }
    fun add(title: String, author: String, quote: String, memo: String, page: Int) {
        viewModelScope.launch { repository.insert(BookMemo(title = title, author = author, quote = quote, memo = memo, page = page)) }
    }
    fun update(item: BookMemo, title: String, author: String, quote: String, memo: String, page: Int) {
        viewModelScope.launch { repository.update(item.copy(title = title, author = author, quote = quote, memo = memo, page = page)) }
    }
    fun toggleFavorite(item: BookMemo) { viewModelScope.launch { repository.update(item.copy(isFavorite = !item.isFavorite)) } }
    fun delete(item: BookMemo) { viewModelScope.launch { repository.delete(item) } }
}
