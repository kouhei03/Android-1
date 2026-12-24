package com.example.geographyquiz.data
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
@Dao interface GeoQuestionDao {
 @Query("SELECT * FROM geo_questions ORDER BY region ASC, country ASC") fun getQuestions():Flow<List<GeoQuestion>>
 @Query("SELECT COUNT(*) FROM geo_questions") suspend fun count():Int
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insertAll(items:List<GeoQuestion>)
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insert(item:GeoQuestion):Long
 @Update suspend fun update(item:GeoQuestion)
 @Delete suspend fun delete(item:GeoQuestion)
}
