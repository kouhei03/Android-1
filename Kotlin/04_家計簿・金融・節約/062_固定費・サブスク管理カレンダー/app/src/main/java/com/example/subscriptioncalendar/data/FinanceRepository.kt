/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.subscriptioncalendar.data

// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
class FinanceRepository(private val dao: FinanceDao) {
    val records = dao.records()

    suspend fun add(record: FinanceRecord) = dao.insert(record)

    suspend fun delete(record: FinanceRecord) = dao.delete(record)
}
