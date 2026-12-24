/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.pomodorotimer.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow

// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
class PomodoroRepository(private val dao: PomodoroSessionDao) {
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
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
