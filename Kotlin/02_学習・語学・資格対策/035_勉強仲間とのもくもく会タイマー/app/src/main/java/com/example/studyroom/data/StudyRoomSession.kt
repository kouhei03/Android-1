package com.example.studyroom.data
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName="study_room_sessions")
data class StudyRoomSession(@PrimaryKey(autoGenerate=true) val id:Long=0,val title:String,val minutes:Int,val participants:Int,val startedAt:Long,val isCompleted:Boolean=false)
