/*
 * ファイル概要: アプリで使用するデータモデルを定義します。
 * 使用方法: Roomと画面・ViewModelの間でデータをやり取りします。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.typingpractice.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "typing_texts")
data class TypingText(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val language: String,
    val text: String,
    val difficulty: String,
    val bestWpm: Float = 0f,
    val bestAccuracy: Float = 0f
)
