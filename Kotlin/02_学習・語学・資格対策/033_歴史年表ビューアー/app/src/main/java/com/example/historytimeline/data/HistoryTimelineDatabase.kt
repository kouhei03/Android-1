package com.example.historytimeline.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
@Database(entities=[HistoryEvent::class],version=1,exportSchema=false)
abstract class HistoryTimelineDatabase:RoomDatabase(){
 abstract fun historyEventDao():HistoryEventDao
 companion object{@Volatile private var instance:HistoryTimelineDatabase?=null;fun getInstance(context:Context):HistoryTimelineDatabase=instance?:synchronized(this){instance?:Room.databaseBuilder(context.applicationContext,HistoryTimelineDatabase::class.java,"history_timeline.db").build().also{instance=it}}}
}
