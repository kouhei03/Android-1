package com.example.geographyquiz.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
@Database(entities=[GeoQuestion::class],version=1,exportSchema=false)
abstract class GeoQuizDatabase:RoomDatabase(){
 abstract fun geoQuestionDao():GeoQuestionDao
 companion object{
  @Volatile private var instance:GeoQuizDatabase?=null
  fun getInstance(context:Context):GeoQuizDatabase=instance?:synchronized(this){instance?:Room.databaseBuilder(context.applicationContext,GeoQuizDatabase::class.java,"geo_quiz.db").build().also{instance=it}}
 }
}
