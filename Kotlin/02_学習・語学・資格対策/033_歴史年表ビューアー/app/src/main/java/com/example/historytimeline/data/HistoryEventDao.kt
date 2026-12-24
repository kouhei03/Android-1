package com.example.historytimeline.data
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
@Dao interface HistoryEventDao{
 @Query("SELECT * FROM history_events ORDER BY year ASC") fun getEvents():Flow<List<HistoryEvent>>
 @Query("SELECT COUNT(*) FROM history_events") suspend fun count():Int
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insertAll(items:List<HistoryEvent>)
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insert(item:HistoryEvent):Long
 @Update suspend fun update(item:HistoryEvent)
 @Delete suspend fun delete(item:HistoryEvent)
}
