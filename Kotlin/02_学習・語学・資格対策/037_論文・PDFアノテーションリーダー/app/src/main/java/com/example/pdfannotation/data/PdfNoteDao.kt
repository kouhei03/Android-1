/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.pdfannotation.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PdfNoteDao {
    @Query("SELECT * FROM pdf_notes ORDER BY updatedAt DESC")
    fun getNotes(): Flow<List<PdfNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: PdfNote): Long
    @Update suspend fun update(note: PdfNote)
    @Delete suspend fun delete(note: PdfNote)
}
