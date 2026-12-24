/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.learningroadmap.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RoadmapDao {
    @Query("SELECT * FROM roadmaps ORDER BY id DESC")
    fun getRoadmaps(): Flow<List<Roadmap>>
    @Query("SELECT * FROM roadmap_steps WHERE roadmapId = :roadmapId ORDER BY sortOrder ASC")
    fun getSteps(roadmapId: Long): Flow<List<RoadmapStep>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertRoadmap(roadmap: Roadmap): Long
    @Update suspend fun updateRoadmap(roadmap: Roadmap)
    @Delete suspend fun deleteRoadmap(roadmap: Roadmap)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertStep(step: RoadmapStep): Long
    @Update suspend fun updateStep(step: RoadmapStep)
    @Delete suspend fun deleteStep(step: RoadmapStep)
    @Query("SELECT COUNT(*) FROM roadmaps") suspend fun roadmapCount(): Int
}
