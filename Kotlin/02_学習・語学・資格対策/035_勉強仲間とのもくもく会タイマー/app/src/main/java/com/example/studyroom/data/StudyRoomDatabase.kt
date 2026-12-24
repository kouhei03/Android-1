package com.example.studyroom.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
@Database(entities=[StudyRoomSession::class],version=1,exportSchema=false)
abstract class StudyRoomDatabase:RoomDatabase(){
 abstract fun studyRoomDao():StudyRoomDao
 companion object{@Volatile private var instance:StudyRoomDatabase?=null;fun getInstance(context:Context):StudyRoomDatabase=instance?:synchronized(this){instance?:Room.databaseBuilder(context.applicationContext,StudyRoomDatabase::class.java,"study_room.db").build().also{instance=it}}}
}
