/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.englishreader.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReaderDocumentDao {
    @Query("SELECT * FROM reader_documents ORDER BY createdAt DESC")
    fun getDocuments(): Flow<List<ReaderDocument>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(document: ReaderDocument): Long

    @Update
    suspend fun update(document: ReaderDocument)

    @Delete
    suspend fun delete(document: ReaderDocument)
}
