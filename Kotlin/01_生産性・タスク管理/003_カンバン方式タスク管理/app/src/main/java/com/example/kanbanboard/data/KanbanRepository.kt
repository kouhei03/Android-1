/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.kanbanboard.data

import kotlinx.coroutines.flow.Flow

class KanbanRepository(private val dao: KanbanTaskDao) {
    val tasks: Flow<List<KanbanTask>> = dao.getTasks()

    suspend fun add(title: String, description: String, priority: Int, status: String) {
        dao.insert(
            KanbanTask(
                title = title.trim(),
                description = description.trim(),
                status = status,
                priority = priority
            )
        )
    }

    suspend fun update(task: KanbanTask) {
        dao.update(task.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun delete(task: KanbanTask) {
        dao.delete(task)
    }
}
