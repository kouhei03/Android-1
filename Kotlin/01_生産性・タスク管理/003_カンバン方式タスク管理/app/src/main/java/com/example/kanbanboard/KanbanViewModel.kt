/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.kanbanboard

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kanbanboard.data.KanbanDatabase
import com.example.kanbanboard.data.KanbanRepository
import com.example.kanbanboard.data.KanbanTask
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ブロック設定: 列挙型。固定値と表示ラベルを型安全に管理します。
enum class KanbanStatus(val label: String, val key: String) {
    TODO("Todo", "TODO"),
    DOING("進行中", "DOING"),
    DONE("完了", "DONE");

    // ブロック設定: Companionオブジェクト。クラス共通定数と生成メソッドを提供します。
    companion object {
        // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
        fun fromKey(key: String): KanbanStatus = entries.firstOrNull { it.key == key } ?: TODO
    }
}

// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class KanbanViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = KanbanRepository(
        KanbanDatabase.getInstance(application).kanbanTaskDao()
    )

    val tasks: StateFlow<List<KanbanTask>> = repository.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun addTask(title: String, description: String, priority: Int, status: KanbanStatus) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch {
            repository.add(title, description, priority, status.key)
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun updateTask(task: KanbanTask, title: String, description: String, priority: Int) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        viewModelScope.launch {
            repository.update(
                task.copy(
                    title = trimmedTitle,
                    description = description.trim(),
                    priority = priority
                )
            )
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun moveTask(task: KanbanTask, direction: Int) {
        val statuses = KanbanStatus.entries
        val currentIndex = statuses.indexOf(KanbanStatus.fromKey(task.status))
        val newIndex = currentIndex + direction
        if (newIndex !in statuses.indices) return
        viewModelScope.launch {
            repository.update(task.copy(status = statuses[newIndex].key))
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun deleteTask(task: KanbanTask) {
        viewModelScope.launch {
            repository.delete(task)
        }
    }
}
