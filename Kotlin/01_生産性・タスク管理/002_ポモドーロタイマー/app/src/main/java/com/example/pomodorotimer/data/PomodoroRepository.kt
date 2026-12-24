/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.pomodorotimer.data

import kotlinx.coroutines.flow.Flow

class PomodoroRepository(private val dao: PomodoroSessionDao) {
    fun sessionsSince(startOfDay: Long): Flow<List<PomodoroSession>> = dao.getSessionsSince(startOfDay)

    suspend fun add(taskName: String, phase: String, durationMinutes: Int) {
        dao.insert(
            PomodoroSession(
                taskName = taskName.trim(),
                phase = phase,
                durationMinutes = durationMinutes
            )
        )
    }

    suspend fun delete(session: PomodoroSession) {
        dao.delete(session)
    }
}
