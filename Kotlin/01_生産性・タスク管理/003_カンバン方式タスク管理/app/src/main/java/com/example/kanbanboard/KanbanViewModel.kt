/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.kanbanboard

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

enum class KanbanStatus(val label: String, val key: String) {
    TODO("Todo", "TODO"),
    DOING("進行中", "DOING"),
    DONE("完了", "DONE");

    companion object {
        fun fromKey(key: String): KanbanStatus = entries.firstOrNull { it.key == key } ?: TODO
    }
}

class KanbanViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = KanbanRepository(
        KanbanDatabase.getInstance(application).kanbanTaskDao()
    )

    val tasks: StateFlow<List<KanbanTask>> = repository.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addTask(title: String, description: String, priority: Int, status: KanbanStatus) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch {
            repository.add(title, description, priority, status.key)
        }
    }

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

    fun moveTask(task: KanbanTask, direction: Int) {
        val statuses = KanbanStatus.entries
        val currentIndex = statuses.indexOf(KanbanStatus.fromKey(task.status))
        val newIndex = currentIndex + direction
        if (newIndex !in statuses.indices) return
        viewModelScope.launch {
            repository.update(task.copy(status = statuses[newIndex].key))
        }
    }

    fun deleteTask(task: KanbanTask) {
        viewModelScope.launch {
            repository.delete(task)
        }
    }
}
