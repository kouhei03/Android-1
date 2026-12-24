/*
 * ファイル概要: アプリで使用するデータモデルを定義します。
 * 使用方法: Roomと画面・ViewModelの間でデータをやり取りします。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.stickynotes

object NoteColors {
    val argb: List<Int> = listOf(
        0xFFFFF9C4.toInt(),
        0xFFFFCCBC.toInt(),
        0xFFC8E6C9.toInt(),
        0xFFBBDEFB.toInt(),
        0xFFE1BEE7.toInt(),
        0xFFF8BBD0.toInt()
    )

    val names: List<String> = listOf("黄", "橙", "緑", "青", "紫", "桃")

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun of(index: Int): Int = argb[index.coerceIn(0, argb.size - 1)]
}
