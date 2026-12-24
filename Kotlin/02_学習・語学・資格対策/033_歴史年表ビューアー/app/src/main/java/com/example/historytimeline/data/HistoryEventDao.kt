/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.historytimeline.data
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
@Dao interface HistoryEventDao{
 @Query("SELECT * FROM history_events ORDER BY year ASC") fun getEvents():Flow<List<HistoryEvent>>
 @Query("SELECT COUNT(*) FROM history_events") suspend fun count():Int
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insertAll(items:List<HistoryEvent>)
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insert(item:HistoryEvent):Long
 @Update suspend fun update(item:HistoryEvent)
 @Delete suspend fun delete(item:HistoryEvent)
}
