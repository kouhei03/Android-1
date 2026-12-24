/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.programmingquiz.data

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
interface CodingQuestionDao {
    @Query("SELECT * FROM coding_questions ORDER BY language, id")
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun getQuestions(): Flow<List<CodingQuestion>>
    @Query("SELECT COUNT(*) FROM coding_questions")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(question: CodingQuestion): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<CodingQuestion>)
    @Update
    suspend fun update(question: CodingQuestion)
    @Delete
    suspend fun delete(question: CodingQuestion)
}
