/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.clipboardhistory.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClipEntryDao {
    @Query(
        "SELECT * FROM clip_entries " +
            "WHERE accountId = :accountId AND text LIKE '%' || :query || '%' " +
            "ORDER BY isPinned DESC, createdAt DESC"
    )
    fun getEntries(accountId: Long, query: String): Flow<List<ClipEntry>>

    @Query("SELECT * FROM clip_entries WHERE accountId = :accountId ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatest(accountId: Long): ClipEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: ClipEntry): Long

    @Update
    suspend fun update(entry: ClipEntry)

    @Delete
    suspend fun delete(entry: ClipEntry)
}
