/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.listening.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow

// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
class PhraseRepository(private val dao: PhraseDao) {
    val phrases: Flow<List<Phrase>> = dao.getPhrases()
    suspend fun seedIfEmpty() {
        if (dao.count() == 0) {
            dao.insert(Phrase(text = "Could you speak a little more slowly?", notes = "もう少しゆっくり話していただけますか？"))
            dao.insert(Phrase(text = "I would like to make a reservation.", notes = "予約をしたいです。"))
            dao.insert(Phrase(text = "How do I get to the train station?", notes = "駅へはどう行けばいいですか？"))
        }
    }
    suspend fun recordPractice(phrase: Phrase, seconds: Int) { dao.update(phrase.copy(practiceCount = phrase.practiceCount + 1, elapsedSeconds = phrase.elapsedSeconds + seconds)) }
}
