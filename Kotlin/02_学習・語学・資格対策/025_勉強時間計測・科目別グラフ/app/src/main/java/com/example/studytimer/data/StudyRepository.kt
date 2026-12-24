/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.studytimer.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow

// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
class StudyRepository(private val dao: StudyDao) {
    val categories: Flow<List<StudyCategory>> = dao.getCategories()
    val logs: Flow<List<StudyLog>> = dao.getLogs()
    suspend fun seedIfEmpty() {
        if (dao.categoryCount() == 0) {
            dao.insertCategory(StudyCategory(name = "英語")); dao.insertCategory(StudyCategory(name = "数学")); dao.insertCategory(StudyCategory(name = "資格対策")); dao.insertCategory(StudyCategory(name = "読書"))
        }
    }
    suspend fun addCategory(name: String) { if (name.isNotBlank()) dao.insertCategory(StudyCategory(name = name.trim())) }
    suspend fun addLog(category: StudyCategory, durationSeconds: Int) { dao.insertLog(StudyLog(categoryId = category.id, categoryName = category.name, durationSeconds = durationSeconds, startedAt = System.currentTimeMillis() - durationSeconds * 1000L)) }
    suspend fun updateLog(log: StudyLog) { dao.updateLog(log) }
    suspend fun deleteLog(log: StudyLog) { dao.deleteLog(log) }
}
