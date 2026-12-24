/*
 * ファイル概要: Roomデータベースの生成とインスタンス管理を定義します。
 * 使用方法: アプリ起動時にDatabaseインスタンスを取得して使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.programmingquiz.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [CodingQuestion::class], version = 1, exportSchema = false)
abstract class CodingQuizDatabase : RoomDatabase() {
    abstract fun codingQuestionDao(): CodingQuestionDao
    companion object {
        @Volatile private var instance: CodingQuizDatabase? = null
        fun getInstance(context: Context): CodingQuizDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, CodingQuizDatabase::class.java, "programming_quiz.db").build().also { instance = it }
            }
    }
}
