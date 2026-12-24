/*
 * ファイル概要: アプリで使用するデータモデルを定義します。
 * 使用方法: Roomと画面・ViewModelの間でデータをやり取りします。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.locationreminder.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "location_reminders")
data class LocationReminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val memo: String = "",
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Int = 300,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
