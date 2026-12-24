/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
package com.example.listening

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.listening.data.Phrase
import kotlinx.coroutines.delay
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); tts = TextToSpeech(this, this); enableEdgeToEdge(); setContent { ListeningTheme { ListeningApp(onSpeak = { tts.speak(it, TextToSpeech.QUEUE_FLUSH, null, "phrase") }) } }
    }
    override fun onInit(status: Int) { if (status == TextToSpeech.SUCCESS) tts.language = Locale.US }
    override fun onDestroy() { if (::tts.isInitialized) tts.shutdown(); super.onDestroy() }
}

@Composable
fun ListeningTheme(content: @Composable () -> Unit) { MaterialTheme(colorScheme = androidx.compose.material3.lightColorScheme(primary = Color(0xFF00897B), background = Color(0xFFF5FBFA)), content = content) }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeningApp(vm: ListeningViewModel = viewModel(), onSpeak: (String) -> Unit) {
    val phrases by vm.phrases.collectAsStateWithLifecycle(); var selected by remember { mutableStateOf<Phrase?>(null) }
    BackHandler(enabled = selected != null) { selected = null }
    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("リスニング・シャドーイング", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)) }, containerColor = MaterialTheme.colorScheme.background) { pad ->
        if (selected == null) Column(Modifier.padding(pad).padding(16.dp).fillMaxSize()) { Text("練習フレーズ", style = MaterialTheme.typography.titleMedium); Spacer(Modifier.height(8.dp)); LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) { items(phrases, key = { it.id }) { phrase -> Card(Modifier.fillMaxWidth(), onClick = { selected = phrase }) { Column(Modifier.padding(16.dp)) { Text(phrase.text, style = MaterialTheme.typography.titleMedium); Text("練習 ${phrase.practiceCount}回・${phrase.elapsedSeconds}秒") } } } } } else Practice(phrase = selected!!, vm = vm, onSpeak = onSpeak, onClose = { selected = null })
    }
}

@Composable
private fun Practice(phrase: Phrase, vm: ListeningViewModel, onSpeak: (String) -> Unit, onClose: () -> Unit) {
    var running by remember(phrase.id) { mutableStateOf(false) }; var recording by remember(phrase.id) { mutableStateOf(false) }; var seconds by remember(phrase.id) { mutableIntStateOf(0) }
    LaunchedEffect(running) { while (running) { delay(1000); seconds++ } }
    val total = phrase.elapsedSeconds + seconds
    Column(Modifier.padding(16.dp).fillMaxSize()) {
        TextButton(onClick = onClose) { Text("← フレーズ一覧") }; Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Text(phrase.text, style = MaterialTheme.typography.headlineSmall); Spacer(Modifier.height(8.dp)); Text(phrase.notes) } }
        Spacer(Modifier.height(12.dp)); Text("シャドーイングタイマー: %02d:%02d".format(seconds / 60, seconds % 60), style = MaterialTheme.typography.titleLarge)
        LinearProgressIndicator(progress = (seconds.coerceAtMost(60) / 60f), modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Button(onClick = { running = !running }, modifier = Modifier.weight(1f)) { Text(if (running) "停止" else "タイマー開始") }; Button(onClick = { onSpeak(phrase.text) }, modifier = Modifier.weight(1f)) { Text("再生") } }
        Spacer(Modifier.height(8.dp)); Button(onClick = { recording = !recording }, modifier = Modifier.fillMaxWidth()) { Text(if (recording) "録音停止（プレースホルダー）" else "録音開始（プレースホルダー）") }
        Spacer(Modifier.height(8.dp)); Button(onClick = { if (seconds > 0) vm.recordPractice(phrase, seconds); running = false; seconds = 0 }, enabled = seconds > 0, modifier = Modifier.fillMaxWidth()) { Text("練習を記録") }
        Text("累計 $total 秒")
    }
}
