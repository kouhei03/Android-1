/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.kanbanboard.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow

// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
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
