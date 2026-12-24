/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.geographyquiz.data
// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
// ブロック設定: Room DAO宣言。データの読み書きメソッドを定義します。
@Dao interface GeoQuestionDao {
 @Query("SELECT * FROM geo_questions ORDER BY region ASC, country ASC") fun getQuestions():Flow<List<GeoQuestion>>
 @Query("SELECT COUNT(*) FROM geo_questions") suspend fun count():Int
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insertAll(items:List<GeoQuestion>)
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insert(item:GeoQuestion):Long
 @Update suspend fun update(item:GeoQuestion)
 @Delete suspend fun delete(item:GeoQuestion)
}
