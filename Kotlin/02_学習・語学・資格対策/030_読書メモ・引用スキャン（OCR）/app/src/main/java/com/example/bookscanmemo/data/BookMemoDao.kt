/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.bookscanmemo.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BookMemoDao {
    @Query("SELECT * FROM book_memos ORDER BY id DESC")
    fun getMemos(): Flow<List<BookMemo>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(memo: BookMemo): Long
    @Update
    suspend fun update(memo: BookMemo)
    @Delete
    suspend fun delete(memo: BookMemo)
}
