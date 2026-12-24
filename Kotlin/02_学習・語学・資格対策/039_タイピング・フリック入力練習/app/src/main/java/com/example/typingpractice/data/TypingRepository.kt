/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.typingpractice.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow

// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
class TypingRepository(private val dao: TypingTextDao) {
    val texts: Flow<List<TypingText>> = dao.getTexts()
    suspend fun seed() {
        if (dao.count() > 0) return
        listOf(
            TypingText(title = "朝の挨拶", language = "日本語", difficulty = "初級", text = "おはようございます。今日も一日頑張りましょう。"),
            TypingText(title = "Hello", language = "英語", difficulty = "初級", text = "Hello, nice to meet you."),
            TypingText(title = "生産性", language = "日本語", difficulty = "中級", text = "小さなタスクを一つずつ完了すると、大きな仕事も着実に進みます。"),
            TypingText(title = "Kotlin", language = "英語", difficulty = "上級", text = "Kotlin makes Android development concise and expressive.")
        ).forEach { dao.insert(it) }
    }
    suspend fun add(text: TypingText) = dao.insert(text)
    suspend fun update(text: TypingText) = dao.update(text)
    suspend fun delete(text: TypingText) = dao.delete(text)
}
