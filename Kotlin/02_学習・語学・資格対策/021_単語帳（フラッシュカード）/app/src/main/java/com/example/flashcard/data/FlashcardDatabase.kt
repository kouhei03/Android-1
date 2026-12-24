/*
 * ファイル概要: Roomデータベースの生成とインスタンス管理を定義します。
 * 使用方法: アプリ起動時にDatabaseインスタンスを取得して使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.flashcard.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FlashcardDeck::class, Flashcard::class], version = 1, exportSchema = false)
abstract class FlashcardDatabase : RoomDatabase() {
    abstract fun flashcardDao(): FlashcardDao
    companion object {
        @Volatile private var instance: FlashcardDatabase? = null
        fun getInstance(context: Context): FlashcardDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, FlashcardDatabase::class.java, "flashcard.db").build().also { instance = it }
        }
    }
}
