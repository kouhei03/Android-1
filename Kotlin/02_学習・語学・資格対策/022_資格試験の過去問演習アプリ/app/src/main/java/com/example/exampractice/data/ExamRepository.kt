/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.exampractice.data

import kotlinx.coroutines.flow.Flow

class ExamRepository(private val dao: ExamDao) {
    val questions: Flow<List<ExamQuestion>> = dao.getQuestions()
    val sessions: Flow<List<ExamSession>> = dao.getSessions()
    suspend fun seedIfEmpty() {
        if (dao.questionCount() == 0) {
            dao.insertQuestion(ExamQuestion(category = "IT基礎", text = "CPUの主な役割はどれ？", options = "計算・制御|情報の入力|画面表示|通信", answerIndex = 0, explanation = "CPUは命令を解釈し、演算や制御を行います。"))
            dao.insertQuestion(ExamQuestion(category = "IT基礎", text = "RAMはどの種類の記憶装置？", options = "不揮発性|揮発性|光学|磁気テープのみ", answerIndex = 1, explanation = "RAMは電源を切ると内容が失われる揮発性メモリです。"))
            dao.insertQuestion(ExamQuestion(category = "英語", text = "choose the meaning of 'efficient'.", options = "効率的な|危険な|古い|静かな", answerIndex = 0, explanation = "efficientは「効率的な」です。"))
        }
    }
    suspend fun saveSession(category: String, correct: Int, total: Int) { dao.insertSession(ExamSession(category = category, correct = correct, total = total)) }
    suspend fun resetSessions() { dao.resetSessions() }
}
