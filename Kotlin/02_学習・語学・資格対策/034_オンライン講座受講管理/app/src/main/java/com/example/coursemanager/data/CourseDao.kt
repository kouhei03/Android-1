package com.example.coursemanager.data
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
@Dao interface CourseDao{
 @Query("SELECT * FROM courses ORDER BY (progress >= 100) ASC, deadlineMillis ASC") fun getCourses():Flow<List<Course>>
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insert(item:Course):Long
 @Update suspend fun update(item:Course)
 @Delete suspend fun delete(item:Course)
}
