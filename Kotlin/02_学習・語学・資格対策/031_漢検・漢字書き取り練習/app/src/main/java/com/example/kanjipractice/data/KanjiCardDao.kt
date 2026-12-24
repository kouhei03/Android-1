/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.kanjipractice.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KanjiCardDao {
    @Query("SELECT * FROM kanji_cards ORDER BY level ASC, character ASC")
    fun getCards(): Flow<List<KanjiCard>>
    @Query("SELECT COUNT(*) FROM kanji_cards")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: KanjiCard): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<KanjiCard>)
    @Update
    suspend fun update(card: KanjiCard)
    @Delete
    suspend fun delete(card: KanjiCard)
}
