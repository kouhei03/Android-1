package com.example.historytimeline.data
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName="history_events")
data class HistoryEvent(@PrimaryKey(autoGenerate=true) val id:Long=0,val title:String,val year:Int,val era:String,val description:String,val isFavorite:Boolean=false)
