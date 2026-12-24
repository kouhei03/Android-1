/*
 * ファイル概要: ルートまたはアプリモジュールのGradleビルド設定を定義します。
 * 使用方法: Android StudioまたはGradleラッパーからビルド設定を読み込みます。
 * 起動方法: Android Studioでアプリモジュールを選択し、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: Gradleプラグイン。Android、Kotlin、Compose、KSPを有効化します。
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

// ブロック設定: Androidモジュール設定。SDK、パッケージ名、ビルド機能を構成します。
android {
    namespace = "com.example.locationreminder"
    compileSdk = 35

    // ブロック設定: デフォルト構成。applicationIdとバージョン、対象APIレベルを設定します。
    defaultConfig {
        applicationId = "com.example.locationreminder"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    // ブロック設定: ビルド機能。Composeのコード生成を有効化します。
    buildFeatures {
        compose = true
    }

    // ブロック設定: Java互換設定。ソースとバイトコードのJava 17互換を指定します。
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // ブロック設定: Kotlinターゲット。生成JVMバイトコードのバージョンを指定します。
    kotlinOptions {
        jvmTarget = "17"
    }
}

// ブロック設定: ライブラリ依存関係。Compose、Lifecycle、Roomをモジュールへ追加します。
dependencies {
    // ブロック詳細: 対応ライブラリをこのモジュールへ登録し、ビルド時にクラスパスへ追加します。
    implementation(platform("androidx.compose:compose-bom:2024.11.00"))
    // ブロック詳細: 対応ライブラリをこのモジュールへ登録し、ビルド時にクラスパスへ追加します。
    implementation("androidx.activity:activity-compose:1.9.3")
    // ブロック詳細: 対応ライブラリをこのモジュールへ登録し、ビルド時にクラスパスへ追加します。
    implementation("androidx.compose.material3:material3")
    // ブロック詳細: 対応ライブラリをこのモジュールへ登録し、ビルド時にクラスパスへ追加します。
    implementation("androidx.compose.material:material-icons-extended")
    // ブロック詳細: 対応ライブラリをこのモジュールへ登録し、ビルド時にクラスパスへ追加します。
    implementation("androidx.compose.ui:ui")
    // ブロック詳細: 対応ライブラリをこのモジュールへ登録し、ビルド時にクラスパスへ追加します。
    implementation("androidx.compose.ui:ui-tooling-preview")
    // ブロック詳細: 対応ライブラリをこのモジュールへ登録し、ビルド時にクラスパスへ追加します。
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    // ブロック詳細: 対応ライブラリをこのモジュールへ登録し、ビルド時にクラスパスへ追加します。
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    // ブロック詳細: 対応ライブラリをこのモジュールへ登録し、ビルド時にクラスパスへ追加します。
    implementation("androidx.room:room-runtime:2.6.1")
    // ブロック詳細: 対応ライブラリをこのモジュールへ登録し、ビルド時にクラスパスへ追加します。
    implementation("androidx.room:room-ktx:2.6.1")
    // ブロック詳細: 対応ライブラリをこのモジュールへ登録し、ビルド時にクラスパスへ追加します。
    ksp("androidx.room:room-compiler:2.6.1")

    // ブロック詳細: 対応ライブラリをこのモジュールへ登録し、ビルド時にクラスパスへ追加します。
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // ブロック詳細: 対応ライブラリをこのモジュールへ登録し、ビルド時にクラスパスへ追加します。
    debugImplementation("androidx.compose.ui:ui-tooling")
}
