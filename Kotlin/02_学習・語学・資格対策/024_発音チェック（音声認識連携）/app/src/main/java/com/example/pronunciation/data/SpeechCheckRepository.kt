/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.pronunciation.data

import kotlinx.coroutines.flow.Flow

class SpeechCheckRepository(private val dao: SpeechCheckDao) {
    val checks: Flow<List<SpeechCheck>> = dao.getChecks()
    suspend fun save(target: String, transcript: String, score: Int) { dao.insert(SpeechCheck(target = target.trim(), transcript = transcript.trim(), score = score)) }
}
