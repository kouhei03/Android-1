/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.historytimeline.data
// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow
// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
class HistoryTimelineRepository(private val dao:HistoryEventDao){
 val events:Flow<List<HistoryEvent>>=dao.getEvents()
 suspend fun seedIfEmpty(){if(dao.count()==0)dao.insertAll(listOf(
  HistoryEvent(title="大化の改新",year=645,era="飛鳥時代",description="中大兄皇子らが改革を行い、国の体制を整えた。"),
  HistoryEvent(title="平安京遷都",year=794,era="平安時代",description="桓武天皇が平安京へ都を移した。"),
  HistoryEvent(title="鎌倉幕府成立",year=1192,era="鎌倉時代",description="源頼朝が征夷大将軍となり、武家政権を開いた。"),
  HistoryEvent(title="応仁の乱",year=1467,era="室町時代",description="京都を中心に内乱が始まり、戦国時代へつながった。"),
  HistoryEvent(title="関ヶ原の戦い",year=1600,era="安土桃山",description="徳川家康と石田三成らが関ヶ原で戦った。"),
  HistoryEvent(title="明治維新",year=1868,era="明治時代",description="王政復古から近代国家の建設が始まった。"),
  HistoryEvent(title="東京オリンピック",year=1964,era="昭和",description="アジア初のオリンピックが東京で開催された。")
 ))}
 suspend fun insert(v:HistoryEvent)=dao.insert(v);suspend fun update(v:HistoryEvent)=dao.update(v);suspend fun delete(v:HistoryEvent)=dao.delete(v)
}
