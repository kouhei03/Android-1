/*
 * ファイル概要: アプリで使用するデータモデルを定義します。
 * 使用方法: Roomと画面・ViewModelの間でデータをやり取りします。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.programmingquiz.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "coding_questions")
data class CodingQuestion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val language: String,
    val title: String,
    val question: String,
    val optionsJson: String,
    val answerIndex: Int,
    val explanation: String
)
