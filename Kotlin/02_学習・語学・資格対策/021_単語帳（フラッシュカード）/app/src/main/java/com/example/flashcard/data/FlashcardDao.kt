/*
 * ファイル概要: RoomデータベースへのCRUD操作を定義します。
 * 使用方法: Repository経由でデータの取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.flashcard.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// ブロック設定: Room DAO宣言。データの読み書きメソッドを定義します。
@Dao
// ブロック設定: DAOインターフェース。永続化メソッドとFlow参照を定義します。
interface FlashcardDao {
    @Query("SELECT * FROM flashcard_decks ORDER BY createdAt DESC")
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun getDecks(): Flow<List<FlashcardDeck>>

    @Query("SELECT * FROM flashcards WHERE deckId = :deckId ORDER BY id")
    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun getCards(deckId: Long): Flow<List<Flashcard>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeck(deck: FlashcardDeck): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: Flashcard)

    @Update
    suspend fun updateCard(card: Flashcard)

    @Query("DELETE FROM flashcards WHERE deckId = :deckId")
    suspend fun deleteCards(deckId: Long)

    @Query("SELECT COUNT(*) FROM flashcards")
    suspend fun cardCount(): Int
}
