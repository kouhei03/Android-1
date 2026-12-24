/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.studyroom.data
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
@Dao interface StudyRoomDao{
 @Query("SELECT * FROM study_room_sessions ORDER BY startedAt DESC") fun getSessions():Flow<List<StudyRoomSession>>
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insert(item:StudyRoomSession):Long
 @Delete suspend fun delete(item:StudyRoomSession)
}
