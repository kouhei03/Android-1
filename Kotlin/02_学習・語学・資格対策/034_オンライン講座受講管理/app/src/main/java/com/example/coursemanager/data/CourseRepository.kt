/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.coursemanager.data
import kotlinx.coroutines.flow.Flow
class CourseRepository(private val dao:CourseDao){
 val courses:Flow<List<Course>>=dao.getCourses()
 suspend fun insert(v:Course)=dao.insert(v);suspend fun update(v:Course)=dao.update(v);suspend fun delete(v:Course)=dao.delete(v)
}
