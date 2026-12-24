/*
 * ファイル概要: アプリで使用するデータモデルを定義します。
 * 使用方法: Roomと画面・ViewModelの間でデータをやり取りします。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.kanbanboard.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kanban_tasks")
data class KanbanTask(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val status: String = "TODO",
    val priority: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
