/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.stickynotes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stickynotes.data.StickyNote
import com.example.stickynotes.data.StickyNoteDatabase
import com.example.stickynotes.data.StickyNoteRepository
import com.example.stickynotes.widget.StickyNoteWidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StickyNoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StickyNoteRepository(
        StickyNoteDatabase.getInstance(application).stickyNoteDao()
    )

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val notes: StateFlow<List<StickyNote>> = repository.notes
        .combine(_query) { items, query ->
            val keyword = query.trim()
            if (keyword.isEmpty()) {
                items
            } else {
                items.filter { it.content.contains(keyword, ignoreCase = true) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setQuery(query: String) {
        _query.value = query
    }

    fun addNote(content: String, colorIndex: Int, isPinned: Boolean) {
        if (content.trim().isEmpty()) return
        viewModelScope.launch {
            repository.add(content, colorIndex, isPinned)
            refreshWidget()
        }
    }

    fun updateNote(note: StickyNote, content: String, colorIndex: Int, isPinned: Boolean) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.update(
                note.copy(content = trimmed, colorIndex = colorIndex, isPinned = isPinned)
            )
            refreshWidget()
        }
    }

    fun togglePin(note: StickyNote) {
        viewModelScope.launch {
            repository.togglePin(note)
            refreshWidget()
        }
    }

    fun deleteNote(note: StickyNote) {
        viewModelScope.launch {
            repository.delete(note)
            refreshWidget()
        }
    }

    private fun refreshWidget() {
        StickyNoteWidgetUpdater.update(getApplication())
    }
}
