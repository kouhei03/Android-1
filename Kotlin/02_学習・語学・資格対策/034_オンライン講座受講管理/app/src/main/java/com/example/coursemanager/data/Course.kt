package com.example.coursemanager.data
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName="courses")
data class Course(@PrimaryKey(autoGenerate=true) val id:Long=0,val title:String,val provider:String,val progress:Int=0,val deadlineMillis:Long=0L,val url:String="")
