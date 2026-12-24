/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.kanbanboard.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KanbanTaskDao {
    @Query("SELECT * FROM kanban_tasks ORDER BY priority DESC, updatedAt DESC")
    fun getTasks(): Flow<List<KanbanTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: KanbanTask): Long

    @Update
    suspend fun update(task: KanbanTask)

    @Delete
    suspend fun delete(task: KanbanTask)
}
