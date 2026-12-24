/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.pdfannotation.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow

// ブロック設定: Repository。DAOへのアクセスを集約し、ViewModelへ公開します。
class PdfRepository(private val dao: PdfNoteDao) {
    val notes: Flow<List<PdfNote>> = dao.getNotes()
    suspend fun add(note: PdfNote) = dao.insert(note)
    suspend fun update(note: PdfNote) = dao.update(note)
    suspend fun delete(note: PdfNote) = dao.delete(note)
}
