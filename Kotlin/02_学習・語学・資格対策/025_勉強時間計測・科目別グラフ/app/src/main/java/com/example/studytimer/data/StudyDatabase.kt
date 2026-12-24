/*
 * ファイル概要: Roomデータベースの生成とインスタンス管理を定義します。
 * 使用方法: アプリ起動時にDatabaseインスタンスを取得して使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.studytimer.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [StudyCategory::class, StudyLog::class], version = 1, exportSchema = false)
abstract class StudyDatabase : RoomDatabase() {
    abstract fun studyDao(): StudyDao
    companion object {
        @Volatile private var instance: StudyDatabase? = null
        fun getInstance(context: Context): StudyDatabase = instance ?: synchronized(this) { instance ?: Room.databaseBuilder(context.applicationContext, StudyDatabase::class.java, "study_timer.db").build().also { instance = it } }
    }
}
