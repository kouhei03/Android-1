/*
 * ファイル概要: アプリで使用するデータモデルを定義します。
 * 使用方法: Roomと画面・ViewModelの間でデータをやり取りします。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.kanjipractice.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kanji_cards")
data class KanjiCard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val character: String,
    val meaning: String,
    val onReading: String,
    val kunReading: String,
    val level: String,
    val strokeCount: Int,
    val mastery: Int = 0
)
