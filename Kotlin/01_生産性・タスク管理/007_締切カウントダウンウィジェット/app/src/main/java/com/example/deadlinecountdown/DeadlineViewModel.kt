/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.deadlinecountdown

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.deadlinecountdown.data.Deadline
import com.example.deadlinecountdown.data.DeadlineDatabase
import com.example.deadlinecountdown.data.DeadlineRepository
import com.example.deadlinecountdown.widget.DeadlineWidgetUpdater
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DeadlineViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DeadlineRepository(
        DeadlineDatabase.getInstance(application).deadlineDao()
    )

    val deadlines: StateFlow<List<Deadline>> = repository.deadlines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addDeadline(title: String, dueAtMillis: Long, colorIndex: Int) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch {
            repository.add(title, dueAtMillis, colorIndex)
            refreshWidget()
        }
    }

    fun updateDeadline(deadline: Deadline, title: String, dueAtMillis: Long, colorIndex: Int) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return
        viewModelScope.launch {
            repository.update(
                deadline.copy(
                    title = trimmedTitle,
                    dueAtMillis = dueAtMillis,
                    colorIndex = colorIndex
                )
            )
            refreshWidget()
        }
    }

    fun deleteDeadline(deadline: Deadline) {
        viewModelScope.launch {
            repository.delete(deadline)
            refreshWidget()
        }
    }

    private fun refreshWidget() {
        DeadlineWidgetUpdater.update(getApplication<Application>())
    }
}
