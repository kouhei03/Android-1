/*
 * ファイル概要: アプリで使用するデータモデルを定義します。
 * 使用方法: Roomと画面・ViewModelの間でデータをやり取りします。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.spacedrepetition.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import androidx.room.Entity
import androidx.room.PrimaryKey

// ブロック設定: Roomエンティティ。テーブル名と永続化対象フィールドを定義します。
@Entity(tableName = "review_cards")
// ブロック設定: データモデル。画面、ViewModel、Roomで共有するフィールドを定義します。
data class ReviewCard(
    // ブロック設定: 主キー設定。レコードを一意に識別する自動採番IDです。
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val front: String,
    val back: String,
    val intervalDays: Int = 1,
    val ease: Float = 2.5f,
    val reviews: Int = 0,
    val nextReviewAt: Long = System.currentTimeMillis(),
    val lastReviewedAt: Long = 0L
)
