#!/usr/bin/env python3
# ファイル概要: 指定カテゴリのAndroidアプリプロジェクトを一括生成します。
# 使用方法: python3 scaffold_apps.py を実行します。
# 起動方法: 対象ディレクトリへ移動してPythonスクリプトを実行します。
# ビルド方法: 生成後に各プロジェクトで ./gradlew assembleDebug を実行します。
"""Generate boilerplate for apps 002-020 based on 001_シンプルなToDoリスト."""
import os
import shutil
import stat

# ブロック設定: 基準パス。スクリプト位置を起点に参照先と生成先を決定します。
BASE = os.path.dirname(os.path.abspath(__file__))
# ブロック設定: テンプレート参照先。生成時にラッパーやGradle設定をコピーします。
REF = os.path.join(BASE, "001_シンプルなToDoリスト")

# (dir, rootProjectName, packageSuffix, appName, extraDeps, permissions, manifestExtra)
# ブロック設定: アプリ定義一覧。ディレクトリ名、ルート名、パッケージ名、表示名を定義します。
APPS = [
    ("002_ポモドーロタイマー", "PomodoroTimer", "pomodorotimer", "ポモドーロタイマー", [], [], ""),
    ("003_カンバン方式タスク管理", "KanbanBoard", "kanbanboard", "カンバンボード", [], [], ""),
    ("004_習慣トラッカー（連続記録）", "HabitTracker", "habittracker", "習慣トラッカー", [], [], ""),
    ("005_会議メモ・議事録作成アプリ", "MeetingNotes", "meetingnotes", "議事録メモ", [], [], ""),
    ("006_音声入力タスク登録アプリ", "VoiceTask", "voicetask", "音声タスク", [], ["android.permission.RECORD_AUDIO"],
     "    <queries>\n        <intent>\n            <action android:name=\"android.speech.action.RECOGNIZE_SPEECH\" />\n        </intent>\n    </queries>\n"),
    ("007_締切カウントダウンウィジェット", "DeadlineCountdown", "deadlinecountdown", "締切カウントダウン", [], [], ""),
    ("008_デイリープランナー・時間割", "DailyPlanner", "dailyplanner", "デイリープランナー", [], [], ""),
    ("009_買い物チェックリスト共有", "ShoppingList", "shoppinglist", "買い物リスト", [], [], ""),
    ("010_プロジェクト進捗バー管理", "ProjectProgress", "projectprogress", "プロジェクト進捗", [], [], ""),
    ("011_マインドマップ作成ツール", "MindMap", "mindmap", "マインドマップ", [], [], ""),
    ("012_付箋メモ・デスクトップウィジェット", "StickyNotes", "stickynotes", "付箋メモ", [], [], ""),
    ("013_集中モード・アプリ利用制限", "FocusMode", "focusmode", "集中モード", [], [],
     "    <queries>\n        <intent>\n            <action android:name=\"android.intent.action.MAIN\" />\n            <category android:name=\"android.intent.category.LAUNCHER\" />\n        </intent>\n    </queries>\n"),
    ("014_日報・週報テンプレート作成", "DailyReport", "dailyreport", "日報・週報", [], [], ""),
    ("015_アイデアストック・タグ検索", "IdeaStock", "ideastock", "アイデアストック", [], [], ""),
    ("016_目標達成（OKR）管理アプリ", "OkrManager", "okrmanager", "OKR管理", [], [], ""),
    ("017_リマインダー（位置情報トリガー）", "LocationReminder", "locationreminder", "位置リマインダー",
     ['implementation("com.google.android.gms:play-services-location:21.3.0")'],
     ["android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"], ""),
    ("018_複数アカウント対応クリップボード履歴", "ClipboardHistory", "clipboardhistory", "クリップボード履歴", [], [], ""),
    ("019_QRコードメモ保存アプリ", "QrMemo", "qrmemo", "QRメモ",
     ['implementation("com.google.zxing:core:3.5.3")',
      'implementation("com.journeyapps:zxing-android-embedded:4.3.0")'],
     ["android.permission.CAMERA"], ""),
    ("020_時間計測・作業ログ分析ツール", "TimeTracker", "timetracker", "作業ログ", [], [], ""),
]

# ブロック設定: 除外設定テンプレート。ビルド成果物とローカル設定をGit管理対象外にします。
GITIGNORE = """.gradle/
build/
app/build/
local.properties
*.iml
.idea/
"""

# ブロック設定: ルートビルドテンプレート。AndroidとKotlinプラグインのバージョンを定義します。
ROOT_BUILD = """plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.28" apply false
}
"""

# ブロック設定: 設定テンプレート。リポジトリ、モジュール名、appモジュールを定義します。
SETTINGS = """pluginManagement {{
    repositories {{
        google()
        mavenCentral()
        gradlePluginPortal()
    }}
}}

dependencyResolutionManagement {{
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {{
        google()
        mavenCentral()
    }}
}}

rootProject.name = "{root}"
include(":app")
"""

GRADLE_PROPS = """org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
"""

# ブロック設定: appモジュールテンプレート。SDK、Compose、Room、ライブラリ依存を定義します。
APP_BUILD = """plugins {{
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}}

android {{
    namespace = "com.example.{pkg}"
    compileSdk = 35

    defaultConfig {{
        applicationId = "com.example.{pkg}"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }}

    buildFeatures {{
        compose = true
    }}

    compileOptions {{
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }}

    kotlinOptions {{
        jvmTarget = "17"
    }}
}}

dependencies {{
    implementation(platform("androidx.compose:compose-bom:2024.11.00"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
{extra}
    debugImplementation("androidx.compose.ui:ui-tooling")
}}
"""

# ブロック設定: Manifestテンプレート。権限、アプリ情報、起動Activityを定義します。
MANIFEST = """<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
{permissions}{manifest_extra}    <application
        android:allowBackup="true"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
"""

STRINGS = """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">{name}</string>
</resources>
"""


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def main():
    for dirname, root, pkg, name, extra, perms, manifest_extra in APPS:
        target = os.path.join(BASE, dirname)
        os.makedirs(target, exist_ok=True)
        keep = os.path.join(target, ".keep")
        if os.path.exists(keep):
            os.remove(keep)

        write(os.path.join(target, ".gitignore"), GITIGNORE)
        write(os.path.join(target, "build.gradle.kts"), ROOT_BUILD)
        write(os.path.join(target, "settings.gradle.kts"), SETTINGS.format(root=root))
        write(os.path.join(target, "gradle.properties"), GRADLE_PROPS)

        extra_block = ""
        if extra:
            extra_block = "\n" + "".join(f"    {dep}\n" for dep in extra)
        write(os.path.join(target, "app", "build.gradle.kts"),
              APP_BUILD.format(pkg=pkg, extra=extra_block))

        perm_block = "".join(f'    <uses-permission android:name="{p}" />\n' for p in perms)
        write(os.path.join(target, "app", "src", "main", "AndroidManifest.xml"),
              MANIFEST.format(permissions=perm_block, manifest_extra=manifest_extra))
        write(os.path.join(target, "app", "src", "main", "res", "values", "strings.xml"),
              STRINGS.format(name=name))

        os.makedirs(os.path.join(target, "app", "src", "main", "java", "com", "example", pkg, "data"),
                    exist_ok=True)

        wrapper_dst = os.path.join(target, "gradle", "wrapper")
        os.makedirs(wrapper_dst, exist_ok=True)
        for fname in ("gradle-wrapper.jar", "gradle-wrapper.properties"):
            shutil.copy2(os.path.join(REF, "gradle", "wrapper", fname), os.path.join(wrapper_dst, fname))
        for fname in ("gradlew", "gradlew.bat"):
            dst = os.path.join(target, fname)
            shutil.copy2(os.path.join(REF, fname), dst)
        os.chmod(os.path.join(target, "gradlew"),
                 os.stat(os.path.join(target, "gradlew")).st_mode | stat.S_IXUSR | stat.S_IXGRP | stat.S_IXOTH)
        print(f"scaffolded {dirname} -> com.example.{pkg}")


if __name__ == "__main__":
    main()
