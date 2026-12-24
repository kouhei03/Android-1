/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.learningroadmap.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow

// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
class RoadmapRepository(private val dao: RoadmapDao) {
    val roadmaps: Flow<List<Roadmap>> = dao.getRoadmaps()
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun steps(roadmapId: Long): Flow<List<RoadmapStep>> = dao.getSteps(roadmapId)
    suspend fun seed() {
        if (dao.roadmapCount() > 0) return
        val roadmapId = dao.insertRoadmap(Roadmap(title = "英語資格のロードマップ", period = "3か月"))
        dao.insertStep(RoadmapStep(roadmapId = roadmapId, title = "基礎文法", description = "品詞と時制を復習", progress = 100, isDone = true, sortOrder = 1))
        dao.insertStep(RoadmapStep(roadmapId = roadmapId, title = "単語学習", description = "毎日30語", progress = 40, sortOrder = 2))
        dao.insertStep(RoadmapStep(roadmapId = roadmapId, title = "過去問演習", description = "週末に模試", progress = 0, sortOrder = 3))
    }
    suspend fun addRoadmap(title: String, period: String) = dao.insertRoadmap(Roadmap(title = title.trim(), period = period.trim()))
    suspend fun deleteRoadmap(roadmap: Roadmap) = dao.deleteRoadmap(roadmap)
    suspend fun addStep(step: RoadmapStep) = dao.insertStep(step)
    suspend fun updateStep(step: RoadmapStep) = dao.updateStep(step)
    suspend fun deleteStep(step: RoadmapStep) = dao.deleteStep(step)
}
