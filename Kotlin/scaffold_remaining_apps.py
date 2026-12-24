#!/usr/bin/env python3
# ファイル概要: 未構築のKotlinアプリプロジェクトを一括生成します。
# 使用方法: python3 scaffold_remaining_apps.py を実行します。
# 起動方法: 対象ディレクトリへ移動してPythonスクリプトを実行します。
# ビルド方法: 生成後に各プロジェクトで ./gradlew assembleDebug を実行します。
"""Scaffold every Kotlin app directory that is missing Android sources."""
import os
import shutil
import stat
from pathlib import Path

# ブロック設定: 基準パス。スクリプト位置を起点に参照先と生成先を決定します。
BASE = Path(__file__).resolve().parent
# ブロック設定: テンプレート参照先。生成時にラッパーやGradle設定をコピーします。
REF = BASE / "01_生産性・タスク管理" / "001_シンプルなToDoリスト"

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
SETTINGS = """pluginManagement {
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
rootProject.name = "{root}"
include(":app")
"""

# ブロック設定: appモジュールテンプレート。SDK、Compose、Room、ライブラリ依存を定義します。
APP_BUILD = """plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}
android {
    namespace = "com.example.{pkg}"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.{pkg}"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures {
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
dependencies {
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
    debugImplementation("androidx.compose.ui:ui-tooling")
}
"""

# ブロック設定: Manifestテンプレート。権限、アプリ情報、起動Activityを定義します。
MANIFEST = """<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
{permissions}    <application
        android:allowBackup="true"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
"""


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def write(path: Path, content: str):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content, encoding="utf-8")


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def app_name(dirname: str) -> str:
    return dirname.split("_", 1)[1] if "_" in dirname else dirname


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def number(dirname: str) -> str:
    prefix = dirname.split("_", 1)[0]
    return prefix if prefix.isdigit() else "000"


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def main_activity(pkg: str, name: str) -> str:
    return f'''package com.example.{pkg}

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.{pkg}.data.AppRecord

# ブロック設定: クラス定義ブロック。関連する状態と処理をひとつの型としてまとめます。
class MainActivity : ComponentActivity {{
    override fun onCreate(savedInstanceState: Bundle?) {{
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {{ AppTheme {{ AppScreen() }} }}
    }}
}}

@Composable
fun AppTheme(content: @Composable () -> Unit) {{
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = Color(0xFF6750A4),
            secondary = Color(0xFF625B71),
            tertiary = Color(0xFF7D5260),
            background = Color(0xFFF8F7FB),
            surface = Color(0xFFFFFFFF)
        ),
        content = content
    )
}}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScreen(viewModel: AppViewModel = viewModel()) {{
    val records by viewModel.records.collectAsStateWithLifecycle()
    var title by remember {{ mutableStateOf("") }}
    var note by remember {{ mutableStateOf("") }}

    Scaffold(
        topBar = {{
            CenterAlignedTopAppBar(title = {{ Text("{name}", fontWeight = FontWeight.Bold) }})
        }},
        containerColor = MaterialTheme.colorScheme.background
    ) {{ inner ->
        Column(
            modifier = Modifier.fillMaxSize().padding(inner).padding(horizontal = 16.dp)
        ) {{
            OutlinedTextField(
                value = title,
                onValueChange = {{ title = it }},
                label = {{ Text("項目") }},
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {{
                OutlinedTextField(
                    value = note,
                    onValueChange = {{ note = it }},
                    label = {{ Text("メモ") }},
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
                Button(
                    onClick = {{
                        if (title.trim().isNotEmpty()) {{
                            viewModel.add(title.trim(), note.trim())
                            title = ""
                            note = ""
                        }}
                    }},
                    enabled = title.trim().isNotEmpty(),
                    modifier = Modifier.height(56.dp)
                ) {{
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text("追加")
                }}
            }}
            Spacer(modifier = Modifier.height(12.dp))
            if (records.isEmpty()) {{
                Text("記録を追加しましょう", modifier = Modifier.padding(top = 32.dp))
            }} else {{
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {{
                    items(records, key = {{ it.id }}) {{ record ->
                        RecordRow(record) {{ viewModel.delete(record) }}
                    }}
                }}
            }}
        }}
    }}
}}

@Composable
private fun RecordRow(record: AppRecord, onDelete: () -> Unit) {{
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {{
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {{
            Column(modifier = Modifier.weight(1f).padding(vertical = 12.dp)) {{
                Text(record.title, fontWeight = FontWeight.SemiBold)
                if (record.note.isNotBlank()) Text(record.note)
            }}
            IconButton(onClick = onDelete) {{
                Icon(Icons.Filled.DeleteOutline, contentDescription = "削除")
            }}
        }}
    }}
}}
'''


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def view_model(pkg: str) -> str:
    return f'''package com.example.{pkg}

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.{pkg}.data.AppDatabase
import com.example.{pkg}.data.AppRecord
import com.example.{pkg}.data.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

# ブロック設定: クラス定義ブロック。関連する状態と処理をひとつの型としてまとめます。
class AppViewModel(application: Application) : AndroidViewModel(application) {{
    private val repository = AppRepository(AppDatabase.getInstance(application).appDao())
    val records: StateFlow<List<AppRecord>> = repository.records
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(title: String, note: String) {{
        viewModelScope.launch {{ repository.add(AppRecord(title = title, note = note)) }}
    }}
    fun delete(record: AppRecord) {{
        viewModelScope.launch {{ repository.delete(record) }}
    }}
}}
'''


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def entity(pkg: str) -> str:
    return f'''package com.example.{pkg}.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_records")
data class AppRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
'''


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def dao(pkg: str) -> str:
    return f'''package com.example.{pkg}.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {{
    @Query("SELECT * FROM app_records ORDER BY createdAt DESC")
    fun records(): Flow<List<AppRecord>>
    @Insert
    suspend fun insert(record: AppRecord)
    @Delete
    suspend fun delete(record: AppRecord)
}}
'''


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def database(pkg: str) -> str:
    return f'''package com.example.{pkg}.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [AppRecord::class], version = 1)
abstract class AppDatabase : RoomDatabase() {{
    abstract fun appDao(): AppDao
    companion object {{
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {{
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                ).build().also {{ INSTANCE = it }}
            }}
    }}
}}
'''


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def repository(pkg: str) -> str:
    return f'''package com.example.{pkg}.data

# ブロック設定: クラス定義ブロック。関連する状態と処理をひとつの型としてまとめます。
class AppRepository(private val dao: AppDao) {{
    val records = dao.records()
    suspend fun add(record: AppRecord) = dao.insert(record)
    suspend fun delete(record: AppRecord) = dao.delete(record)
}}
'''


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def permissions(name: str) -> str:
    result = ""
    if any(word in name for word in ("カメラ", "写真", "QR", "バーコード", "スキャン")):
        result += '    <uses-permission android:name="android.permission.CAMERA" />\n'
    if any(word in name for word in ("位置", "GPS", "地図", "駐車", "交通", "移動", "車載")):
        result += '    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />\n'
        result += '    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />\n'
    if any(word in name for word in ("通知", "ニュース", "リアルタイム", "クラウド", "API", "インターネット")):
        result += '    <uses-permission android:name="android.permission.INTERNET" />\n'
    if "音声" in name:
        result += '    <uses-permission android:name="android.permission.RECORD_AUDIO" />\n'
    return result


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def scaffold(project: Path) -> bool:
    sources = list(project.glob("app/src/main/java/**/MainActivity.kt"))
    if sources:
        return False

    dirname = project.name
    n = number(dirname)
    pkg = f"app{n}"
    name = app_name(dirname)

    write(project / ".gitignore", GITIGNORE)
    write(project / "build.gradle.kts", ROOT_BUILD)
    write(project / "settings.gradle.kts", SETTINGS.replace("{root}", f"App{n}"))
    write(project / "gradle.properties", "org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8\nandroid.useAndroidX=true\nkotlin.code.style=official\n")
    write(project / "app" / "build.gradle.kts", APP_BUILD.replace("{pkg}", pkg))
    write(project / "app" / "src" / "main" / "AndroidManifest.xml",
          MANIFEST.replace("{permissions}", permissions(name)))
    write(project / "app" / "src" / "main" / "res" / "values" / "strings.xml",
          '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
          f'    <string name="app_name">{name}</string>\n'
          '</resources>\n')

    java = project / "app" / "src" / "main" / "java" / "com" / "example" / pkg
    data = java / "data"
    data.mkdir(parents=True, exist_ok=True)
    write(java / "MainActivity.kt", main_activity(pkg, name))
    write(java / "AppViewModel.kt", view_model(pkg))
    write(data / "AppRecord.kt", entity(pkg))
    write(data / "AppDao.kt", dao(pkg))
    write(data / "AppDatabase.kt", database(pkg))
    write(data / "AppRepository.kt", repository(pkg))

    for keep in (project / ".keep",):
        if keep.exists():
            keep.unlink()

    wrapper = project / "gradle" / "wrapper"
    wrapper.mkdir(parents=True, exist_ok=True)
    for file in ("gradle-wrapper.jar", "gradle-wrapper.properties"):
        shutil.copy2(REF / "gradle" / "wrapper" / file, wrapper / file)
    for file in ("gradlew", "gradlew.bat"):
        dst = project / file
        shutil.copy2(REF / file, dst)
    gradlew = project / "gradlew"
    gradlew.chmod(gradlew.stat().st_mode | stat.S_IXUSR | stat.S_IXGRP | stat.S_IXOTH)
    return True


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def main():
    created = 0
    skipped = 0
    for category in sorted(BASE.iterdir()):
        if not category.is_dir():
            continue
        for project in sorted(category.iterdir()):
            if project.is_dir() and project.name[:3].isdigit():
                if scaffold(project):
                    created += 1
                    print(f"scaffolded {category.name}/{project.name}")
                else:
                    skipped += 1
    print(f"created={created} skipped_existing={skipped}")


if __name__ == "__main__":
    main()
