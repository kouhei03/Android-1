package com.example.geographyquiz.data
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName="geo_questions")
data class GeoQuestion(
 @PrimaryKey(autoGenerate=true) val id:Long=0,
 val country:String,
 val capital:String,
 val region:String,
 val code:String,
 val questionType:String="首都",
 val correctAnswer:String
)
