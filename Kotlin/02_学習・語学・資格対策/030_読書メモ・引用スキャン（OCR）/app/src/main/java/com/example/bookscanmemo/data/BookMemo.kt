/*
 * ファイル概要: アプリで使用するデータモデルを定義します。
 * 使用方法: Roomと画面・ViewModelの間でデータをやり取りします。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.bookscanmemo.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "book_memos")
data class BookMemo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String,
    val quote: String,
    val memo: String,
    val page: Int = 0,
    val isFavorite: Boolean = false
)
