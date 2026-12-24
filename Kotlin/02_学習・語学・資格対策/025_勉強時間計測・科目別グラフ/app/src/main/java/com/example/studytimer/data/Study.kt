/*
 * ファイル概要: アプリで使用するデータモデルを定義します。
 * 使用方法: Roomと画面・ViewModelの間でデータをやり取りします。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.studytimer.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_categories")
data class StudyCategory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(tableName = "study_logs")
data class StudyLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val categoryName: String,
    val durationSeconds: Int,
    val startedAt: Long,
    val createdAt: Long = System.currentTimeMillis()
)
