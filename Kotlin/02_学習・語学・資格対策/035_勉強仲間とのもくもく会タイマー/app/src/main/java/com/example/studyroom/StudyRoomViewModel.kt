/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.studyroom
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyroom.data.StudyRoomDatabase
import com.example.studyroom.data.StudyRoomRepository
import com.example.studyroom.data.StudyRoomSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
class StudyRoomViewModel(application:Application):AndroidViewModel(application){
 private val repo=StudyRoomRepository(StudyRoomDatabase.getInstance(application).studyRoomDao())
 val sessions:StateFlow<List<StudyRoomSession>>=repo.sessions.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5_000),emptyList())
 private val titleFlow=MutableStateFlow("集中セッション");val title:StateFlow<String> =titleFlow.asStateFlow()
 private val modeFlow=MutableStateFlow("ラウンド");val mode:StateFlow<String> =modeFlow.asStateFlow()
 private val participantsFlow=MutableStateFlow(1);val participants:StateFlow<Int> =participantsFlow.asStateFlow()
 private val remainingFlow=MutableStateFlow(25*60);val remaining:StateFlow<Int> =remainingFlow.asStateFlow()
 private val durationFlow=MutableStateFlow(25*60);val duration:StateFlow<Int> =durationFlow.asStateFlow()
 private val runningFlow=MutableStateFlow(false);val running:StateFlow<Boolean> =runningFlow.asStateFlow()
 private var timerJob:Job?=null
 fun setTitle(v:String){titleFlow.value=v};fun setMode(v:String){modeFlow.value=v};fun setParticipants(v:Int){participantsFlow.value=v.coerceIn(1,20)}
 fun setMinutes(v:Int){if(!runningFlow.value){val seconds=v.coerceIn(1,180)*60;durationFlow.value=seconds;remainingFlow.value=seconds}}
 fun delete(v:StudyRoomSession){viewModelScope.launch{repo.delete(v)}}
 fun start(){if(runningFlow.value)return;runningFlow.value=true;timerJob=viewModelScope.launch{while(runningFlow.value&&remainingFlow.value>0){delay(1000);remainingFlow.value=remainingFlow.value-1;if(remainingFlow.value==0){finish(true)}}}}
 fun pause(){runningFlow.value=false;timerJob?.cancel()}
 fun end(){finish(false)}
 private fun finish(completed:Boolean){pause();val elapsed=((durationFlow.value-remainingFlow.value)/60).coerceAtLeast(1);viewModelScope.launch{repo.insert(StudyRoomSession(title=titleFlow.value,minutes=elapsed,participants=participantsFlow.value,startedAt=System.currentTimeMillis(),isCompleted=completed));remainingFlow.value=durationFlow.value}}
 override fun onCleared(){timerJob?.cancel();super.onCleared()}
}
