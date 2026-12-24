#!/usr/bin/env python3
# ファイル概要: 指定カテゴリのAndroidアプリプロジェクトを一括生成します。
# 使用方法: python3 scaffold_apps.py を実行します。
# 起動方法: 対象ディレクトリへ移動してPythonスクリプトを実行します。
# ビルド方法: 生成後に各プロジェクトで ./gradlew assembleDebug を実行します。
"""Generate the 20 finance and savings app projects."""
import os
import shutil
import stat

# ブロック設定: 基準パス。スクリプト位置を起点に参照先と生成先を決定します。
BASE = os.path.dirname(os.path.abspath(__file__))
# ブロック設定: テンプレート参照先。生成時にラッパーやGradle設定をコピーします。
REF = os.path.join(
    BASE,
    "..",
    "01_生産性・タスク管理",
    "001_シンプルなToDoリスト",
)

# ブロック設定: アプリ定義一覧。ディレクトリ名、ルート名、パッケージ名、表示名を定義します。
APPS = [
    ("061_レシートOCR自動入力家計簿", "ReceiptLedger", "receiptledger", "レシート家計簿", ["CAMERA"]),
    ("062_固定費・サブスク管理カレンダー", "SubscriptionCalendar", "subscriptioncalendar", "サブスク管理", []),
    ("063_銀行取引・入出金メモ管理", "BankLedger", "bankledger", "銀行取引メモ", []),
    ("064_クレジットカード利用枠トラッカー", "CreditLimitTracker", "creditlimittracker", "利用枠トラッカー", []),
    ("065_割り勘計算・立替精算アプリ", "SplitPayment", "splitpayment", "割り勘・精算", []),
    ("066_ポイントカード・バーコードまとめ", "PointCards", "pointcards", "ポイントカード", ["CAMERA"]),
    ("067_株式・投資信託ポートフォリオ管理", "InvestmentPortfolio", "investmentportfolio", "投資ポートフォリオ", ["INTERNET"]),
    ("068_為替レート変換・アラート通知", "ExchangeRate", "exchangerate", "為替レート", ["INTERNET"]),
    ("069_暗号資産価格ウォッチリスト", "CryptoWatch", "cryptowatch", "暗号資産ウォッチ", ["INTERNET"]),
    ("070_目標金額までの貯金トラッカー", "SavingsGoal", "savingsgoal", "貯金目標", []),
    ("071_ふるさと納税上限額シミュレーター", "FurusatoTax", "furusatotax", "ふるさと納税", []),
    ("072_ローン返済・利息計算機", "LoanCalculator", "loancalculator", "ローン計算", []),
    ("073_税金・確定申告用経費レシート分類", "TaxExpense", "taxexpense", "経費レシート", ["CAMERA"]),
    ("074_QRコード決済・履歴ビューアー", "QrPaymentHistory", "qrpaymenthistory", "QR決済履歴", ["CAMERA"]),
    ("075_光熱費・水道代月次比較グラフ", "UtilityCost", "utilitycost", "光熱費比較", []),
    ("076_複数通貨対応の海外旅行用財布", "TravelWallet", "travelwallet", "旅行用財布", []),
    ("077_現金出納帳（個人事業主向け）", "CashJournal", "cashjournal", "現金出納帳", []),
    ("078_フリマ出品・売上・利益計算", "ResaleProfit", "resaleprofit", "フリマ利益", ["CAMERA"]),
    ("079_クーポン・有効期限管理リマインダー", "CouponManager", "couponmanager", "クーポン管理", []),
    ("080_年間収支レポートPDF生成", "AnnualFinanceReport", "annualfinancereport", "年間収支レポート", []),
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

GRADLE_PROPS = """org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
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
{permissions}{extra}    <application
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


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def main():
    for dirname, root, pkg, app_name, features in APPS:
        target = os.path.join(BASE, dirname)
        os.makedirs(target, exist_ok=True)
        keep = os.path.join(target, ".keep")
        if os.path.exists(keep):
            os.remove(keep)

        write(os.path.join(target, ".gitignore"), GITIGNORE)
        write(os.path.join(target, "build.gradle.kts"), ROOT_BUILD)
        write(os.path.join(target, "settings.gradle.kts"), SETTINGS.replace("{root}", root))
        write(os.path.join(target, "gradle.properties"), GRADLE_PROPS)
        write(os.path.join(target, "app", "build.gradle.kts"), APP_BUILD.replace("{pkg}", pkg))

        permissions = ""
        extra = ""
        if "CAMERA" in features:
            permissions += '    <uses-permission android:name="android.permission.CAMERA" />\n'
        if "INTERNET" in features:
            permissions += '    <uses-permission android:name="android.permission.INTERNET" />\n'

        write(
            os.path.join(target, "app", "src", "main", "AndroidManifest.xml"),
            MANIFEST.format(permissions=permissions, extra=extra),
        )
        write(
            os.path.join(target, "app", "src", "main", "res", "values", "strings.xml"),
            '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
            f'    <string name="app_name">{app_name}</string>\n'
            "</resources>\n",
        )

        java_base = os.path.join(target, "app", "src", "main", "java", "com", "example", pkg)
        os.makedirs(os.path.join(java_base, "data"), exist_ok=True)
        write(os.path.join(java_base, "MainActivity.kt"), main_activity(pkg, app_name))
        write(os.path.join(java_base, "FinanceViewModel.kt"), view_model(pkg))
        write(os.path.join(java_base, "data", "FinanceRecord.kt"), entity(pkg))
        write(os.path.join(java_base, "data", "FinanceDao.kt"), dao(pkg))
        write(os.path.join(java_base, "data", "FinanceDatabase.kt"), database(pkg))
        write(os.path.join(java_base, "data", "FinanceRepository.kt"), repository(pkg))

        wrapper_dst = os.path.join(target, "gradle", "wrapper")
        os.makedirs(wrapper_dst, exist_ok=True)
        for filename in ("gradle-wrapper.jar", "gradle-wrapper.properties"):
            shutil.copy2(
                os.path.join(REF, "gradle", "wrapper", filename),
                os.path.join(wrapper_dst, filename),
            )
        for filename in ("gradlew", "gradlew.bat"):
            dst = os.path.join(target, filename)
            shutil.copy2(os.path.join(REF, filename), dst)
        os.chmod(
            os.path.join(target, "gradlew"),
            os.stat(os.path.join(target, "gradlew")).st_mode
            | stat.S_IXUSR
            | stat.S_IXGRP
            | stat.S_IXOTH,
        )
        print(f"scaffolded {dirname} -> com.example.{pkg}")


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def main_activity(pkg, app_name):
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.{pkg}.data.FinanceRecord
import java.text.NumberFormat
import java.util.Locale

# ブロック設定: クラス定義ブロック。関連する状態と処理をひとつの型としてまとめます。
class MainActivity : ComponentActivity {{
    override fun onCreate(savedInstanceState: Bundle?) {{
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {{
            FinanceTheme {{
                FinanceApp()
            }}
        }}
    }}
}}

@Composable
fun FinanceTheme(content: @Composable () -> Unit) {{
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = Color(0xFF1976D2),
            secondary = Color(0xFF00695C),
            tertiary = Color(0xFF7B1FA2),
            background = Color(0xFFF5F8FB),
            surface = Color(0xFFFFFFFF)
        ),
        content = content
    )
}}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceApp(viewModel: FinanceViewModel = viewModel()) {{
    val records by viewModel.records.collectAsStateWithLifecycle()
    var title by remember {{ mutableStateOf("") }}
    var amount by remember {{ mutableStateOf("") }}

    Scaffold(
        topBar = {{
            CenterAlignedTopAppBar(
                title = {{ Text("{app_name}", fontWeight = FontWeight.Bold) }},
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }},
        containerColor = MaterialTheme.colorScheme.background
    ) {{ innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {{
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {{
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {{
                    Column(modifier = Modifier.weight(1f)) {{
                        Text("記録件数", style = MaterialTheme.typography.labelLarge)
                        Text("${{records.size}} 件", style = MaterialTheme.typography.titleMedium)
                    }}
                }}
            }}

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = title,
                onValueChange = {{ title = it }},
                label = {{ Text("項目名") }},
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {{
                OutlinedTextField(
                    value = amount,
                    onValueChange = {{ amount = it.filter {{ ch -> ch.isDigit() || ch == '.' }} }},
                    label = {{ Text("金額") }},
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
                Button(
                    onClick = {{
                        val value = amount.toDoubleOrNull()
                        if (title.trim().isNotEmpty() && value != null) {{
                            viewModel.add(title.trim(), value)
                            title = ""
                            amount = ""
                        }}
                    }},
                    enabled = title.trim().isNotEmpty() && amount.toDoubleOrNull() != null,
                    modifier = Modifier.height(56.dp)
                ) {{
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text("追加")
                }}
            }}

            Spacer(modifier = Modifier.height(12.dp))
            if (records.isEmpty()) {{
                Text(
                    text = "記録を追加しましょう",
                    modifier = Modifier.padding(top = 32.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }} else {{
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {{
                    items(records, key = {{ it.id }}) {{ record ->
                        RecordRow(record, {{ viewModel.delete(record) }})
                    }}
                }}
            }}
        }}
    }}
}}

@Composable
private fun RecordRow(record: FinanceRecord, onDelete: () -> Unit) {{
    val yenFormat = remember {{ NumberFormat.getCurrencyInstance(Locale.JAPAN) }}
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {{
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {{
            Column(modifier = Modifier.weight(1f).padding(vertical = 12.dp)) {{
                Text(record.title, style = MaterialTheme.typography.titleMedium)
                Text(yenFormat.format(record.amount), style = MaterialTheme.typography.bodyMedium)
            }}
            IconButton(onClick = onDelete) {{
                Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = "削除",
                    tint = MaterialTheme.colorScheme.error
                )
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
import com.example.{pkg}.data.FinanceDatabase
import com.example.{pkg}.data.FinanceRecord
import com.example.{pkg}.data.FinanceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

# ブロック設定: クラス定義ブロック。関連する状態と処理をひとつの型としてまとめます。
class FinanceViewModel(application: Application) : AndroidViewModel(application) {{
    private val repository = FinanceRepository(
        FinanceDatabase.getInstance(application).financeDao()
    )

    val records: StateFlow<List<FinanceRecord>> = repository.records
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(title: String, amount: Double) {{
        viewModelScope.launch {{
            repository.add(FinanceRecord(title = title, amount = amount))
        }}
    }}

    fun delete(record: FinanceRecord) {{
        viewModelScope.launch {{
            repository.delete(record)
        }}
    }}
}}
'''


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def entity(pkg):
    return f'''package com.example.{pkg}.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "finance_records")
data class FinanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val createdAt: Long = System.currentTimeMillis()
)
'''


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def dao(pkg):
    return f'''package com.example.{pkg}.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {{
    @Query("SELECT * FROM finance_records ORDER BY createdAt DESC")
    fun records(): Flow<List<FinanceRecord>>

    @Insert
    suspend fun insert(record: FinanceRecord)

    @Delete
    suspend fun delete(record: FinanceRecord)
}}
'''


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def database(pkg):
    return f'''package com.example.{pkg}.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FinanceRecord::class], version = 1)
abstract class FinanceDatabase : RoomDatabase() {{
    abstract fun financeDao(): FinanceDao

    companion object {{
        @Volatile
        private var INSTANCE: FinanceDatabase? = null

        fun getInstance(context: Context): FinanceDatabase =
            INSTANCE ?: synchronized(this) {{
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FinanceDatabase::class.java,
                    "finance_database"
                ).build().also {{ INSTANCE = it }}
            }}
    }}
}}
'''


# ブロック設定: 定義ブロック。再利用可能な処理と引数、返り値を実装します。
def repository(pkg):
    return f'''package com.example.{pkg}.data

# ブロック設定: クラス定義ブロック。関連する状態と処理をひとつの型としてまとめます。
class FinanceRepository(private val dao: FinanceDao) {{
    val records = dao.records()

    suspend fun add(record: FinanceRecord) = dao.insert(record)

    suspend fun delete(record: FinanceRecord) = dao.delete(record)
}}
'''


if __name__ == "__main__":
    main()
