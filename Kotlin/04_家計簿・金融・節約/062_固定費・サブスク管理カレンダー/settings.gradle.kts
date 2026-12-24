/*
 * ファイル概要: Gradleプラグインとモジュール構成を定義します。
 * 使用方法: Android StudioまたはGradleラッパーからビルド設定を読み込みます。
 * 起動方法: Android Studioでアプリモジュールを選択し、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "SubscriptionCalendar"
include(":app")
