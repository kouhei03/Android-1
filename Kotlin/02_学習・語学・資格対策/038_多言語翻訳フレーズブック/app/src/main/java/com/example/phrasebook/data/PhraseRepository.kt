/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.phrasebook.data

import kotlinx.coroutines.flow.Flow

class PhraseRepository(private val dao: TranslationPhraseDao) {
    val phrases: Flow<List<TranslationPhrase>> = dao.getPhrases()
    suspend fun seed() {
        if (dao.count() > 0) return
        listOf(
            TranslationPhrase(sourceText = "こんにちは", targetText = "Hello", sourceLang = "日本語", targetLang = "英語"),
            TranslationPhrase(sourceText = "ありがとうございます", targetText = "Thank you", sourceLang = "日本語", targetLang = "英語"),
            TranslationPhrase(sourceText = "How much is it?", targetText = "いくらですか？", sourceLang = "英語", targetLang = "日本語"),
            TranslationPhrase(sourceText = "Bonjour", targetText = "こんにちは", sourceLang = "フランス語", targetLang = "日本語"),
            TranslationPhrase(sourceText = "Donde está la estación?", targetText = "駅はどこですか？", sourceLang = "スペイン語", targetLang = "日本語")
        ).forEach { dao.insert(it) }
    }
    suspend fun add(phrase: TranslationPhrase) = dao.insert(phrase)
    suspend fun update(phrase: TranslationPhrase) = dao.update(phrase)
    suspend fun delete(phrase: TranslationPhrase) = dao.delete(phrase)
}
