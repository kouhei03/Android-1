package com.example.coursemanager.data
import kotlinx.coroutines.flow.Flow
class CourseRepository(private val dao:CourseDao){
 val courses:Flow<List<Course>>=dao.getCourses()
 suspend fun insert(v:Course)=dao.insert(v);suspend fun update(v:Course)=dao.update(v);suspend fun delete(v:Course)=dao.delete(v)
}
