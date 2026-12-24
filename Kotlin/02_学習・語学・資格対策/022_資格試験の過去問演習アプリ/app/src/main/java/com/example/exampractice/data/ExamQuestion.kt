/*
 * ファイル概要: アプリで使用するデータモデルを定義します。
 * 使用方法: Roomと画面・ViewModelの間でデータをやり取りします。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.exampractice.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exam_questions")
data class ExamQuestion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val text: String,
    val options: String,
    val answerIndex: Int,
    val explanation: String
)

@Entity(tableName = "exam_sessions")
data class ExamSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val correct: Int,
    val total: Int,
    val createdAt: Long = System.currentTimeMillis()
)
