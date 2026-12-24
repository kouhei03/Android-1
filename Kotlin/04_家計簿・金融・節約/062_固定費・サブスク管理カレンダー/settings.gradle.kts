/*
 * ファイル概要: Gradleプラグインとモジュール構成を定義します。
 * 使用方法: Android StudioまたはGradleラッパーからビルド設定を読み込みます。
 * 起動方法: Android Studioでアプリモジュールを選択し、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: プラグイン管理。AndroidとGradleプラグインの検索リポジトリを定義します。
pluginManagement {
    // ブロック設定: リポジトリ設定。Google、Maven Central等から依存物を取得します。
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

// ブロック設定: 依存解決。ライブラリを取得するリポジトリとモードを定義します。
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    // ブロック設定: リポジトリ設定。Google、Maven Central等から依存物を取得します。
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "SubscriptionCalendar"
include(":app")
