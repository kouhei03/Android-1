/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.pronunciation

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    private lateinit var speechLauncher: ActivityResultLauncher<Intent>
    private lateinit var permissionLauncher: ActivityResultLauncher<String>
    private val transcriptState = mutableStateOf("")

    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speechLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val text = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!text.isNullOrBlank()) transcriptState.value = text
        }
        permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> if (granted) launchRecognizer() }
        enableEdgeToEdge(); setContent { PronunciationTheme { PronunciationApp(transcriptState = transcriptState, onSpeak = { requestSpeech() }) } }
    }

    private fun requestSpeech() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) launchRecognizer() else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
    private fun launchRecognizer() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply { putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US.toLanguageTag()) }
        speechLauncher.launch(intent)
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun PronunciationTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme = androidx.compose.material3.lightColorScheme(primary = Color(0xFFD32F2F), background = Color(0xFFFFF8F7)), content = content) }

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun PronunciationApp(vm: PronunciationViewModel = viewModel(), transcriptState: androidx.compose.runtime.MutableState<String>, onSpeak: () -> Unit) {
    val checks by vm.checks.collectAsStateWithLifecycle(); var target by remember { mutableStateOf("Please repeat this sentence") }; val transcript by transcriptState
    val score = if (target.isNotBlank() && transcript.isNotBlank()) vm.compare(target, transcript) else 0
    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("発音チェック", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)) }, containerColor = MaterialTheme.colorScheme.background) { pad ->
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        Column(Modifier.padding(pad).padding(16.dp).fillMaxSize()) {
            // ブロック詳細: Columnは子要素を縦方向に配置します。
            OutlinedTextField(target, { target = it }, label = { Text("練習するテキスト") }, modifier = Modifier.fillMaxWidth())
                // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
            Spacer(Modifier.height(8.dp)); Text("認識結果: ${if (transcript.isBlank()) "未取得" else transcript}"); Spacer(Modifier.height(8.dp)); Text("発音スコア: $score 点"); LinearProgressIndicator(progress = score / 100f, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
            Button(onClick = onSpeak, modifier = Modifier.fillMaxWidth()) { Text("話して認識") }; Spacer(Modifier.height(8.dp)); Button(onClick = { vm.save(target, transcript, score); transcriptState.value = "" }, enabled = target.isNotBlank() && transcript.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("結果を保存") }
                // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
            Spacer(Modifier.height(12.dp)); Text("履歴", style = MaterialTheme.typography.titleMedium); LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) { items(checks, key = { it.id }) { item -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { Text(item.target, style = MaterialTheme.typography.titleSmall); Text("認識: ${item.transcript}"); Text("スコア ${item.score}点") } } } }
        }
    }
}
