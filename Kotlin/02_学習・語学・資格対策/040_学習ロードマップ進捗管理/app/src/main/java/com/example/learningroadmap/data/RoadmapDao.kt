/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.learningroadmap.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// ブロック設定: Room DAO宣言。データの読み書きメソッドを定義します。
@Dao
// ブロック設定: DAOインターフェース。永続化メソッドとFlow参照を定義します。
interface RoadmapDao {
    @Query("SELECT * FROM roadmaps ORDER BY id DESC")
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun getRoadmaps(): Flow<List<Roadmap>>
    @Query("SELECT * FROM roadmap_steps WHERE roadmapId = :roadmapId ORDER BY sortOrder ASC")
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun getSteps(roadmapId: Long): Flow<List<RoadmapStep>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertRoadmap(roadmap: Roadmap): Long
    @Update suspend fun updateRoadmap(roadmap: Roadmap)
    @Delete suspend fun deleteRoadmap(roadmap: Roadmap)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertStep(step: RoadmapStep): Long
    @Update suspend fun updateStep(step: RoadmapStep)
    @Delete suspend fun deleteStep(step: RoadmapStep)
    @Query("SELECT COUNT(*) FROM roadmaps") suspend fun roadmapCount(): Int
}
