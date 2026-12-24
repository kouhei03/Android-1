/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.deadlinecountdown.data

import kotlinx.coroutines.flow.Flow

class DeadlineRepository(private val dao: DeadlineDao) {
    val deadlines: Flow<List<Deadline>> = dao.getDeadlines()

    suspend fun add(title: String, dueAtMillis: Long, colorIndex: Int) {
        dao.insert(
            Deadline(
                title = title.trim(),
                dueAtMillis = dueAtMillis,
                colorIndex = colorIndex
            )
        )
    }

    suspend fun update(deadline: Deadline) {
        dao.update(deadline)
    }

    suspend fun delete(deadline: Deadline) {
        dao.delete(deadline)
    }

    suspend fun nextUpcoming(now: Long): Deadline? = dao.getNextUpcoming(now)
}
