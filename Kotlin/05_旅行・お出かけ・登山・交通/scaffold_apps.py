#!/usr/bin/env python3
# ファイル概要: 指定カテゴリのAndroidアプリプロジェクトを一括生成します。
# 使用方法: python3 scaffold_apps.py を実行します。
# 起動方法: 対象ディレクトリへ移動してPythonスクリプトを実行します。
# ビルド方法: 生成後に各プロジェクトで ./gradlew assembleDebug を実行します。
"""Generate the 20 travel and transportation app projects."""
import os
import shutil
import stat

# ブロック設定: 基準パス。スクリプト位置を起点に参照先と生成先を決定します。
BASE = os.path.dirname(os.path.abspath(__file__))
# ブロック設定: テンプレート参照先。生成時にラッパーやGradle設定をコピーします。
REF = os.path.normpath(os.path.join(BASE, "..", "01_生産性・タスク管理", "001_シンプルなToDoリスト"))

# ブロック設定: アプリ定義一覧。ディレクトリ名、ルート名、パッケージ名、表示名を定義します。
APPS = [
    ("081_旅程・スケジュール共有アプリ", "TripSchedule", "tripschedule", "旅程スケジュール", ["INTERNET"]),
    ("082_持ち物チェックリスト（日数別テンプレ）", "PackingChecklist", "packingchecklist", "持ち物チェック", []),
    ("083_登山GPSマップ・オフライン地図", "MountainMap", "mountainmap", "登山マップ", ["LOCATION"]),
    ("084_電車・バスのリアルタイム時刻表", "TransitTimetable", "transittimetable", "時刻表", ["INTERNET"]),
    ("085_乗換案内・終電アラーム", "TransferAlarm", "transferalarm", "乗換案内", ["INTERNET"]),
    ("086_駐車場の駐車位置ピン保存", "ParkingPin", "parkingpin", "駐車位置", ["LOCATION"]),
    ("087_道の駅・観光スポットスタンプラリー", "TravelStamps", "travelstamps", "旅スポットスタンプ", ["LOCATION", "CAMERA"]),
    ("088_ホテル・航空券予約情報まとめ", "BookingOrganizer", "bookingorganizer", "予約情報", []),
    ("089_都道府県・世界訪問国マップ塗りつぶし", "VisitedMap", "visitedmap", "訪問マップ", []),
    ("090_カフェ・飲食店お気に入りリスト", "FoodFavorites", "foodfavorites", "飲食店リスト", ["LOCATION"]),
    ("091_天気予報・雨雲レーダー通知", "TravelWeather", "travelweather", "旅行天気", ["INTERNET", "LOCATION"]),
    ("092_現地通貨・チップ計算機", "CurrencyTip", "currencytip", "通貨・チップ", []),
    ("093_ドライブ記録・燃費計算ログ", "DriveLog", "drivelog", "ドライブ記録", ["LOCATION"]),
    ("094_コインロッカー空き・位置メモ", "LockerMemo", "lockermemo", "コインロッカー", ["LOCATION"]),
    ("095_温泉・サウナ記録（サ活メモ）", "OnsenRecord", "onsenrecord", "温泉・サウナ記録", ["LOCATION"]),
    ("096_公園・トイレ・授乳室マップ", "PublicFacilityMap", "publicfacilitymap", "公共施設マップ", ["LOCATION"]),
    ("097_キャンプ場設備・ギア管理", "CampGear", "campgear", "キャンプギア", ["CAMERA"]),
    ("098_渋滞・運行遅延プッシュ通知", "TrafficAlert", "trafficalert", "交通遅延", ["INTERNET", "LOCATION"]),
    ("099_レンタカー・カーシェア料金比較", "CarRentalCompare", "carrentalcompare", "レンタカー比較", ["INTERNET"]),
    ("100_旅行中の写真・費用まとめアルバム", "TravelAlbum", "travelalbum", "旅行アルバム", ["CAMERA"]),
]

# ブロック設定: 除外設定テンプレート。ビルド成果物とローカル設定をGit管理対象外にします。
GITIGNORE = ".gradle/\nbuild/\napp/build/\nlocal.properties\n*.iml\n.idea/\n"

# ブロック設定: ルートビルドテンプレート。AndroidとKotlinプラグインのバージョンを定義します。
ROOT_BUILD = '''plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.28" apply false
}
'''

# ブロック設定: 設定テンプレート。リポジトリ、モジュール名、appモジュールを定義します。
SETTINGS = '''pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "{root}"
include(":app")
'''

# ブロック設定: appモジュールテンプレート。SDK、Compose、Room、ライブラリ依存を定義します。
APP_BUILD = '''plugins {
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
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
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
'''

# ブロック設定: Manifestテンプレート。権限、アプリ情報、起動Activityを定義します。
MANIFEST = '''<?xml version="1.0" encoding="utf-8"?>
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
'''


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def main():
    for dirname, root, pkg, name, features in APPS:
        target = os.path.join(BASE, dirname)
        os.makedirs(target, exist_ok=True)
        keep = os.path.join(target, ".keep")
        if os.path.exists(keep):
            os.remove(keep)

        write(os.path.join(target, ".gitignore"), GITIGNORE)
        write(os.path.join(target, "build.gradle.kts"), ROOT_BUILD)
        write(os.path.join(target, "settings.gradle.kts"), SETTINGS.replace("{root}", root))
        write(os.path.join(target, "gradle.properties"), "org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8\nandroid.useAndroidX=true\nkotlin.code.style=official\n")
        write(os.path.join(target, "app", "build.gradle.kts"), APP_BUILD.replace("{pkg}", pkg))

        permissions = ""
        if "CAMERA" in features:
            permissions += '    <uses-permission android:name="android.permission.CAMERA" />\n'
        if "LOCATION" in features:
            permissions += '    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />\n'
            permissions += '    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />\n'
        if "INTERNET" in features:
            permissions += '    <uses-permission android:name="android.permission.INTERNET" />\n'

        write(os.path.join(target, "app", "src", "main", "AndroidManifest.xml"), MANIFEST.replace("{permissions}", permissions))
        write(os.path.join(target, "app", "src", "main", "res", "values", "strings.xml"),
              '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
              f'    <string name="app_name">{name}</string>\n'
              '</resources>\n')

        java = os.path.join(target, "app", "src", "main", "java", "com", "example", pkg)
        os.makedirs(os.path.join(java, "data"), exist_ok=True)
        write(os.path.join(java, "MainActivity.kt"), main_activity(pkg, name))
        write(os.path.join(java, "TravelViewModel.kt"), view_model(pkg))
        write(os.path.join(java, "data", "TravelRecord.kt"), entity(pkg))
        write(os.path.join(java, "data", "TravelDao.kt"), dao(pkg))
        write(os.path.join(java, "data", "TravelDatabase.kt"), database(pkg))
        write(os.path.join(java, "data", "TravelRepository.kt"), repository(pkg))

        wrapper = os.path.join(target, "gradle", "wrapper")
        os.makedirs(wrapper, exist_ok=True)
        for file in ("gradle-wrapper.jar", "gradle-wrapper.properties"):
            shutil.copy2(os.path.join(REF, "gradle", "wrapper", file), os.path.join(wrapper, file))
        for file in ("gradlew", "gradlew.bat"):
            dst = os.path.join(target, file)
            shutil.copy2(os.path.join(REF, file), dst)
        os.chmod(os.path.join(target, "gradlew"), os.stat(os.path.join(target, "gradlew")).st_mode | stat.S_IXUSR | stat.S_IXGRP | stat.S_IXOTH)
        print(f"scaffolded {dirname} -> com.example.{pkg}")


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def main_activity(pkg, name):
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
import com.example.{pkg}.data.TravelRecord

# ブロック設定: クラス定義ブロック。関連する状態と処理をひとつの型としてまとめます。
class MainActivity : ComponentActivity {{
    override fun onCreate(savedInstanceState: Bundle?) {{
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {{ TravelTheme {{ TravelApp() }} }}
    }}
}}

@Composable
fun TravelTheme(content: @Composable () -> Unit) {{
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = Color(0xFF1976D2),
            secondary = Color(0xFF00897B),
            tertiary = Color(0xFFFF8F00),
            background = Color(0xFFF5F9FC),
            surface = Color(0xFFFFFFFF)
        ),
        content = content
    )
}}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelApp(viewModel: TravelViewModel = viewModel()) {{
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
                label = {{ Text("名称") }},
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
private fun RecordRow(record: TravelRecord, onDelete: () -> Unit) {{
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
def view_model(pkg):
    return f'''package com.example.{pkg}

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.{pkg}.data.TravelDatabase
import com.example.{pkg}.data.TravelRecord
import com.example.{pkg}.data.TravelRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

# ブロック設定: クラス定義ブロック。関連する状態と処理をひとつの型としてまとめます。
class TravelViewModel(application: Application) : AndroidViewModel(application) {{
    private val repository = TravelRepository(TravelDatabase.getInstance(application).travelDao())
    val records: StateFlow<List<TravelRecord>> = repository.records
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(title: String, note: String) {{
        viewModelScope.launch {{ repository.add(TravelRecord(title = title, note = note)) }}
    }}
    fun delete(record: TravelRecord) {{
        viewModelScope.launch {{ repository.delete(record) }}
    }}
}}
'''


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def entity(pkg):
    return '''package com.example.%s.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "travel_records")
data class TravelRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
''' % pkg


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def dao(pkg):
    return '''package com.example.%s.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TravelDao {
    @Query("SELECT * FROM travel_records ORDER BY createdAt DESC")
    fun records(): Flow<List<TravelRecord>>
    @Insert
    suspend fun insert(record: TravelRecord)
    @Delete
    suspend fun delete(record: TravelRecord)
}
''' % pkg


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def database(pkg):
    return '''package com.example.%s.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [TravelRecord::class], version = 1)
abstract class TravelDatabase : RoomDatabase() {
    abstract fun travelDao(): TravelDao
    companion object {
        @Volatile private var INSTANCE: TravelDatabase? = null
        fun getInstance(context: Context): TravelDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TravelDatabase::class.java,
                    "travel_database"
                ).build().also { INSTANCE = it }
            }
    }
}
''' % pkg


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def repository(pkg):
    return '''package com.example.%s.data

# ブロック設定: クラス定義ブロック。関連する状態と処理をひとつの型としてまとめます。
class TravelRepository(private val dao: TravelDao) {
    val records = dao.records()
    suspend fun add(record: TravelRecord) = dao.insert(record)
    suspend fun delete(record: TravelRecord) = dao.delete(record)
}
''' % pkg


if __name__ == "__main__":
    main()
