/*
 * ファイル概要: Roomデータベースの生成とインスタンス管理を定義します。
 * 使用方法: アプリ起動時にDatabaseインスタンスを取得して使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.coursemanager.data
// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
// ブロック設定: Roomデータベース宣言。エンティティとDAOを登録します。
@Database(entities=[Course::class],version=1,exportSchema=false)
// ブロック設定: データベース実装。シングルトン生成とDAO参照を提供します。
abstract class CourseDatabase:RoomDatabase(){
 abstract fun courseDao():CourseDao
 // ブロック設定: Companionオブジェクト。クラス共通定数と生成メソッドを提供します。
 companion object{@Volatile private var instance:CourseDatabase?=null;fun getInstance(context:Context):CourseDatabase=instance?:synchronized(this){instance?:Room.databaseBuilder(context.applicationContext,CourseDatabase::class.java,"course_manager.db").build().also{instance=it}}}
}
