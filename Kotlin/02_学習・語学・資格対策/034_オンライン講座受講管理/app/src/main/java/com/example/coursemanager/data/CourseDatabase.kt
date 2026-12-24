package com.example.coursemanager.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
@Database(entities=[Course::class],version=1,exportSchema=false)
abstract class CourseDatabase:RoomDatabase(){
 abstract fun courseDao():CourseDao
 companion object{@Volatile private var instance:CourseDatabase?=null;fun getInstance(context:Context):CourseDatabase=instance?:synchronized(this){instance?:Room.databaseBuilder(context.applicationContext,CourseDatabase::class.java,"course_manager.db").build().also{instance=it}}}
}
