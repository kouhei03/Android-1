/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.typingpractice.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TypingTextDao {
    @Query("SELECT * FROM typing_texts ORDER BY difficulty ASC, id ASC")
    fun getTexts(): Flow<List<TypingText>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(text: TypingText): Long
    @Update suspend fun update(text: TypingText)
    @Delete suspend fun delete(text: TypingText)
    @Query("SELECT COUNT(*) FROM typing_texts") suspend fun count(): Int
}
