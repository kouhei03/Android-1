/*
 * ファイル概要: Roomデータベースの生成とインスタンス管理を定義します。
 * 使用方法: アプリ起動時にDatabaseインスタンスを取得して使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.studyroom.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
@Database(entities=[StudyRoomSession::class],version=1,exportSchema=false)
abstract class StudyRoomDatabase:RoomDatabase(){
 abstract fun studyRoomDao():StudyRoomDao
 companion object{@Volatile private var instance:StudyRoomDatabase?=null;fun getInstance(context:Context):StudyRoomDatabase=instance?:synchronized(this){instance?:Room.databaseBuilder(context.applicationContext,StudyRoomDatabase::class.java,"study_room.db").build().also{instance=it}}}
}
