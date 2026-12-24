package com.example.studyroom.data
import kotlinx.coroutines.flow.Flow
class StudyRoomRepository(private val dao:StudyRoomDao){
 val sessions:Flow<List<StudyRoomSession>>=dao.getSessions()
 suspend fun insert(v:StudyRoomSession)=dao.insert(v);suspend fun delete(v:StudyRoomSession)=dao.delete(v)
}
