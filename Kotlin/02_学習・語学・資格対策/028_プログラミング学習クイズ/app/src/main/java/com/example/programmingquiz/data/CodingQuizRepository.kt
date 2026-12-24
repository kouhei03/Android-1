/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.programmingquiz.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow

// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
class CodingQuizRepository(private val dao: CodingQuestionDao) {
    val questions: Flow<List<CodingQuestion>> = dao.getQuestions()
    suspend fun seedIfNeeded() {
        if (dao.count() == 0) dao.insertAll(listOf(
            CodingQuestion(language = "Kotlin", title = "不変変数", question = "再代入できない変数を宣言するキーワードは？", optionsJson = "val|var|const|let", answerIndex = 0, explanation = "val は読み取り専用参照を宣言します。"),
            CodingQuestion(language = "Kotlin", title = "文字列補間", question = "変数xを文字列に埋め込む正しい表記は？", optionsJson = "$x|{{x}}|%x|@x", answerIndex = 0, explanation = "$x は文字列テンプレートです。"),
            CodingQuestion(language = "Java", title = "エントリーポイント", question = "Javaのmainメソッドとして正しいものは？", optionsJson = "public static void main(String[] args)|void main()|static main(String)|public main()", answerIndex = 0, explanation = "JVMは public static void main(String[] args) を探します。"),
            CodingQuestion(language = "Python", title = "リスト操作", question = "リスト末尾に要素を追加するメソッドは？", optionsJson = "append|push|add|insertLast", answerIndex = 0, explanation = "append()で末尾に追加します。")
        ))
    }
    suspend fun insert(question: CodingQuestion) = dao.insert(question)
    suspend fun update(question: CodingQuestion) = dao.update(question)
    suspend fun delete(question: CodingQuestion) = dao.delete(question)
}
