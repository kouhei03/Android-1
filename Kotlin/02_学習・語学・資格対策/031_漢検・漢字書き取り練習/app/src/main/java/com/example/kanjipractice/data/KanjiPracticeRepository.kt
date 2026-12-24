/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.kanjipractice.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow

// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
class KanjiPracticeRepository(private val dao: KanjiCardDao) {
    val cards: Flow<List<KanjiCard>> = dao.getCards()
    suspend fun seedIfEmpty() {
        if (dao.count() == 0) dao.insertAll(
            listOf(
                KanjiCard(character="日", meaning="太陽・日", onReading="ニチ・ジツ", kunReading="ひ・か", level="N5", strokeCount=4),
                KanjiCard(character="学", meaning="学ぶ", onReading="ガク", kunReading="まなぶ", level="N5", strokeCount=8),
                KanjiCard(character="校", meaning="学校", onReading="コウ", kunReading="", level="N5", strokeCount=10),
                KanjiCard(character="山", meaning="山", onReading="サン", kunReading="やま", level="N5", strokeCount=3),
                KanjiCard(character="川", meaning="川・河", onReading="セン", kunReading="かわ", level="N5", strokeCount=3),
                KanjiCard(character="駅", meaning="駅", onReading="エキ", kunReading="", level="N5", strokeCount=14),
                KanjiCard(character="花", meaning="花", onReading="カ", kunReading="はな", level="N5", strokeCount=7),
                KanjiCard(character="強", meaning="強い", onReading="キョウ", kunReading="つよい", level="N4", strokeCount=11),
                KanjiCard(character="習", meaning="習う", onReading="シュウ", kunReading="ならう", level="N4", strokeCount=11),
                KanjiCard(character="験", meaning="試験", onReading="ケン", kunReading="", level="N4", strokeCount=18)
            )
        )
    }
    suspend fun insert(card: KanjiCard) = dao.insert(card)
    suspend fun update(card: KanjiCard) = dao.update(card)
    suspend fun delete(card: KanjiCard) = dao.delete(card)
}
