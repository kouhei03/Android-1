/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.subscriptioncalendar.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    @Query("SELECT * FROM finance_records ORDER BY createdAt DESC")
    fun records(): Flow<List<FinanceRecord>>

    @Insert
    suspend fun insert(record: FinanceRecord)

    @Delete
    suspend fun delete(record: FinanceRecord)
}
