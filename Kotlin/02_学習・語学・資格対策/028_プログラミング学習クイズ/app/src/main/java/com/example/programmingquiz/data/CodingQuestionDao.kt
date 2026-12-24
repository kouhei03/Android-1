/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.programmingquiz.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CodingQuestionDao {
    @Query("SELECT * FROM coding_questions ORDER BY language, id")
    fun getQuestions(): Flow<List<CodingQuestion>>
    @Query("SELECT COUNT(*) FROM coding_questions")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(question: CodingQuestion): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<CodingQuestion>)
    @Update
    suspend fun update(question: CodingQuestion)
    @Delete
    suspend fun delete(question: CodingQuestion)
}
