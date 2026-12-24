/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.publicfacilitymap

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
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
import com.example.publicfacilitymap.data.TravelRecord

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TravelTheme { TravelApp() } }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun TravelTheme(content: @Composable () -> Unit) {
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
}

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun TravelApp(viewModel: TravelViewModel = viewModel()) {
    val records by viewModel.records.collectAsStateWithLifecycle()
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    Scaffold(
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        topBar = {
            // ブロック詳細: TopAppBarにはアプリ名または画面タイトルを表示します。
            CenterAlignedTopAppBar(title = { Text("公共施設マップ", fontWeight = FontWeight.Bold) })
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { inner ->
        Column(
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            modifier = Modifier.fillMaxSize().padding(inner).padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                value = title,
                onValueChange = { title = it },
                label = { Text("名称") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("メモ") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
                Button(
                    // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                    onClick = {
                        if (title.trim().isNotEmpty()) {
                            viewModel.add(title.trim(), note.trim())
                            title = ""
                            note = ""
                        }
                    },
                    enabled = title.trim().isNotEmpty(),
                    modifier = Modifier.height(56.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text("追加")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (records.isEmpty()) {
                // ブロック詳細: 空状態では案内文を表示し、記録追加を促します。
                Text("記録を追加しましょう", modifier = Modifier.padding(top = 32.dp))
            } else {
                LazyColumn(
                    // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(records, key = { it.id }) { record ->
                        // ブロック詳細: 各レコードを一意IDで識別し、行Composableへ渡します。
                        RecordRow(record) { viewModel.delete(record) }
                    }
                }
            }
        }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun RecordRow(record: TravelRecord, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
        // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
        Row(
            // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(vertical = 12.dp)) {
                // ブロック詳細: Columnは子要素を縦方向に配置します。
                Text(record.title, fontWeight = FontWeight.SemiBold)
                if (record.note.isNotBlank()) Text(record.note)
                    // ブロック詳細: メモが空でない場合のみ補足情報を表示します。
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = "削除")
            }
        }
    }
}
