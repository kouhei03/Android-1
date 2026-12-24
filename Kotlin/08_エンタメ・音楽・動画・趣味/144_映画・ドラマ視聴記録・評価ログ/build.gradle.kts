/*
 * ファイル概要: ルートまたはアプリモジュールのGradleビルド設定を定義します。
 * 使用方法: Android StudioまたはGradleラッパーからビルド設定を読み込みます。
 * 起動方法: Android Studioでアプリモジュールを選択し、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: Gradleプラグイン。Android、Kotlin、Compose、KSPを有効化します。
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.28" apply false
}
