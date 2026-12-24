/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.studytimer.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// ブロック設定: Room DAO宣言。データの読み書きメソッドを定義します。
@Dao
// ブロック設定: DAOインターフェース。永続化メソッドとFlow参照を定義します。
interface StudyDao {
    @Query("SELECT * FROM study_categories ORDER BY id") fun getCategories(): Flow<List<StudyCategory>>
    @Query("SELECT * FROM study_logs ORDER BY startedAt DESC") fun getLogs(): Flow<List<StudyLog>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertCategory(category: StudyCategory): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertLog(log: StudyLog)
    @Update suspend fun updateLog(log: StudyLog)
    @Delete suspend fun deleteLog(log: StudyLog)
    @Query("SELECT COUNT(*) FROM study_categories") suspend fun categoryCount(): Int
}
