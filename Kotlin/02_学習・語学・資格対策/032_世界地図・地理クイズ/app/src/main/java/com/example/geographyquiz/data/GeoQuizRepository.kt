/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.geographyquiz.data
// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow
// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
class GeoQuizRepository(private val dao:GeoQuestionDao){
 val questions:Flow<List<GeoQuestion>>=dao.getQuestions()
 suspend fun seedIfEmpty(){if(dao.count()==0)dao.insertAll(listOf(
  GeoQuestion(country="日本",capital="東京",region="アジア",code="JP",questionType="首都",correctAnswer="東京"),
  GeoQuestion(country="フランス",capital="パリ",region="ヨーロッパ",code="FR",questionType="首都",correctAnswer="パリ"),
  GeoQuestion(country="ブラジル",capital="ブラジリア",region="南米",code="BR",questionType="首都",correctAnswer="ブラジリア"),
  GeoQuestion(country="エジプト",capital="カイロ",region="アフリカ",code="EG",questionType="首都",correctAnswer="カイロ"),
  GeoQuestion(country="カナダ",capital="オタワ",region="北米",code="CA",questionType="首都",correctAnswer="オタワ"),
  GeoQuestion(country="オーストラリア",capital="キャンベラ",region="オセアニア",code="AU",questionType="首都",correctAnswer="キャンベラ"),
  GeoQuestion(country="インド",capital="ニューデリー",region="アジア",code="IN",questionType="首都",correctAnswer="ニューデリー"),
  GeoQuestion(country="ケニア",capital="ナイロビ",region="アフリカ",code="KE",questionType="首都",correctAnswer="ナイロビ")
 ))}
 suspend fun insert(v:GeoQuestion)=dao.insert(v)
 suspend fun update(v:GeoQuestion)=dao.update(v)
 suspend fun delete(v:GeoQuestion)=dao.delete(v)
}
