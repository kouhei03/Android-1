/*
 * ファイル概要: アプリで使用するデータモデルを定義します。
 * 使用方法: Roomと画面・ViewModelの間でデータをやり取りします。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.exampractice.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import androidx.room.Entity
import androidx.room.PrimaryKey

// ブロック設定: Roomエンティティ。テーブル名と永続化対象フィールドを定義します。
@Entity(tableName = "exam_questions")
// ブロック設定: データモデル。画面、ViewModel、Roomで共有するフィールドを定義します。
data class ExamQuestion(
    // ブロック設定: 主キー設定。レコードを一意に識別する自動採番IDです。
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val text: String,
    val options: String,
    val answerIndex: Int,
    val explanation: String
)

// ブロック設定: Roomエンティティ。テーブル名と永続化対象フィールドを定義します。
@Entity(tableName = "exam_sessions")
// ブロック設定: データモデル。画面、ViewModel、Roomで共有するフィールドを定義します。
data class ExamSession(
    // ブロック設定: 主キー設定。レコードを一意に識別する自動採番IDです。
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val correct: Int,
    val total: Int,
    val createdAt: Long = System.currentTimeMillis()
)
