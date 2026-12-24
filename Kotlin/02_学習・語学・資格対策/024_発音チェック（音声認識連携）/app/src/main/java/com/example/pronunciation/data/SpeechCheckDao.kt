package com.example.pronunciation.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SpeechCheckDao {
    @Query("SELECT * FROM speech_checks ORDER BY createdAt DESC") fun getChecks(): Flow<List<SpeechCheck>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(check: SpeechCheck)
}
