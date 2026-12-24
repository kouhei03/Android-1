/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.exampractice.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamDao {
    @Query("SELECT * FROM exam_questions ORDER BY category, id")
    fun getQuestions(): Flow<List<ExamQuestion>>
    @Query("SELECT * FROM exam_sessions ORDER BY createdAt DESC")
    fun getSessions(): Flow<List<ExamSession>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: ExamQuestion)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ExamSession): Long
    @Query("SELECT COUNT(*) FROM exam_questions")
    suspend fun questionCount(): Int
    @Query("DELETE FROM exam_sessions")
    suspend fun resetSessions()
}
