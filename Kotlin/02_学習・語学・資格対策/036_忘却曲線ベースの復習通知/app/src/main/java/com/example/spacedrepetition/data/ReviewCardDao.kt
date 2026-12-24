package com.example.spacedrepetition.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewCardDao {
    @Query("SELECT * FROM review_cards ORDER BY nextReviewAt ASC")
    fun getCards(): Flow<List<ReviewCard>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: ReviewCard): Long

    @Update
    suspend fun update(card: ReviewCard)

    @Delete
    suspend fun delete(card: ReviewCard)

    @Query("SELECT COUNT(*) FROM review_cards")
    suspend fun count(): Int
}
