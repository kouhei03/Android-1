/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.simpletodo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.simpletodo.data.Todo
import com.example.simpletodo.data.TodoDatabase
import com.example.simpletodo.data.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TodoFilter(val label: String) {
    ALL("すべて"),
    ACTIVE("未完了"),
    COMPLETED("完了")
}

class TodoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TodoRepository(
        TodoDatabase.getInstance(application).todoDao()
    )

    private val _filter = MutableStateFlow(TodoFilter.ALL)
    val filter: StateFlow<TodoFilter> = _filter.asStateFlow()

    val todos: StateFlow<List<Todo>> = repository.todos
        .combine(_filter) { items, selectedFilter ->
            when (selectedFilter) {
                TodoFilter.ALL -> items
                TodoFilter.ACTIVE -> items.filterNot(Todo::isCompleted)
                TodoFilter.COMPLETED -> items.filter(Todo::isCompleted)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allTodos: StateFlow<List<Todo>> = repository.todos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setFilter(filter: TodoFilter) {
        _filter.value = filter
    }

    fun addTodo(title: String) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch {
            repository.add(title)
        }
    }

    fun toggleTodo(todo: Todo) {
        viewModelScope.launch {
            repository.toggle(todo)
        }
    }

    fun updateTodo(todo: Todo, title: String) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        viewModelScope.launch {
            repository.update(todo.copy(title = trimmedTitle))
        }
    }

    fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            repository.delete(todo)
        }
    }
}
