/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.phrasebook.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TranslationPhraseDao {
    @Query("SELECT * FROM translation_phrases ORDER BY isFavorite DESC, id DESC")
    fun getPhrases(): Flow<List<TranslationPhrase>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(phrase: TranslationPhrase): Long
    @Update suspend fun update(phrase: TranslationPhrase)
    @Delete suspend fun delete(phrase: TranslationPhrase)
    @Query("SELECT COUNT(*) FROM translation_phrases") suspend fun count(): Int
}
