/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.simpletodo

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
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

// ブロック設定: 列挙型。固定値と表示ラベルを型安全に管理します。
enum class TodoFilter(val label: String) {
    ALL("すべて"),
    ACTIVE("未完了"),
    COMPLETED("完了")
}

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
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

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setFilter(filter: TodoFilter) {
        _filter.value = filter
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun addTodo(title: String) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch {
            repository.add(title)
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun toggleTodo(todo: Todo) {
        viewModelScope.launch {
            repository.toggle(todo)
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun updateTodo(todo: Todo, title: String) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        viewModelScope.launch {
            repository.update(todo.copy(title = trimmedTitle))
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            repository.delete(todo)
        }
    }
}
