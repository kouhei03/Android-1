package com.example.studyroom.data
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
@Dao interface StudyRoomDao{
 @Query("SELECT * FROM study_room_sessions ORDER BY startedAt DESC") fun getSessions():Flow<List<StudyRoomSession>>
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insert(item:StudyRoomSession):Long
 @Delete suspend fun delete(item:StudyRoomSession)
}
