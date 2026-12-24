/*
 * ファイル概要: 画面のエントリーポイントとCompose UIを定義します。
 * 使用方法: 項目名とメモを入力して追加し、一覧を確認できます。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.flashcard

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.os.Bundle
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import com.example.flashcard.data.FlashcardDeck

// ブロック設定: Activityエントリーポイント。アプリ起動時にCompose画面を配置します。
class MainActivity : ComponentActivity() {
    // ブロック設定: 初期化処理。Activity生成時にEdge-to-edge表示とComposeを開始します。
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { FlashcardTheme { FlashcardApp() } }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun FlashcardTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = androidx.compose.material3.lightColorScheme(primary = Color(0xFF6750A4), background = Color(0xFFF8F7FB)), content = content)
}

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalMaterial3Api::class)
// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
// ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
fun FlashcardApp(vm: FlashcardViewModel = viewModel()) {
    val decks by vm.decks.collectAsStateWithLifecycle()
    val deckId by vm.selectedDeckId.collectAsStateWithLifecycle()
    val cards by vm.cards.collectAsStateWithLifecycle()
    BackHandler(enabled = deckId != null) { vm.backToDecks() }
    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("単語帳", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)) }, containerColor = MaterialTheme.colorScheme.background) { pad ->
        // ブロック詳細: Scaffoldは画面全体の構造とTopAppBarを管理します。
        if (deckId == null) DeckList(decks, vm, Modifier.padding(pad).padding(16.dp)) else CardStudy(cards, vm, Modifier.padding(pad).padding(16.dp))
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun DeckList(decks: List<FlashcardDeck>, vm: FlashcardViewModel, modifier: Modifier) {
    var title by remember { mutableStateOf("") }
    Column(modifier = modifier.fillMaxSize()) {
        // ブロック詳細: Columnは子要素を縦方向に配置します。
        OutlinedTextField(title, { title = it }, label = { Text("デッキ名") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            // ブロック詳細: 入力値を状態変数へ反映し、ユーザー入力を受け取ります。
        Spacer(Modifier.height(8.dp)); Button({ vm.addDeck(title); title = "" }, enabled = title.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("デッキを追加") }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) { items(decks, key = { it.id }) { deck ->
            // ブロック詳細: 記録一覧を縦スクロールで効率的に表示します。
            Card(Modifier.fillMaxWidth(), onClick = { vm.selectDeck(deck.id) }) { Column(Modifier.padding(16.dp)) { Text(deck.title, style = MaterialTheme.typography.titleMedium); Text("学習を開始") } }
                // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
        } }
    }
}

// ブロック設定: Compose UI宣言。状態変化時に画面を再描画する関数です。
@Composable
private fun CardStudy(cards: List<com.example.flashcard.data.Flashcard>, vm: FlashcardViewModel, modifier: Modifier) {
    var index by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    val safeIndex = if (cards.isEmpty()) 0 else index.coerceIn(0, cards.lastIndex)
    Column(modifier = modifier.fillMaxSize()) {
        // ブロック詳細: Columnは子要素を縦方向に配置します。
        TextButton(onClick = { vm.backToDecks() }) { Text("← デッキ一覧") }
        if (cards.isEmpty()) Text("カードがありません") else {
            val card = cards[safeIndex]
            val learned = cards.count { it.grade != "未学習" }
            Text("進捗 $learned / ${cards.size}"); LinearProgressIndicator(progress = learned.toFloat() / cards.size, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
            Card(Modifier.fillMaxWidth().height(260.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), onClick = { flipped = !flipped }) {
                // ブロック詳細: Cardは一件分の記録を視覚的に分離して表示します。
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) { Text(if (flipped) card.answer else card.question, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold); Spacer(Modifier.height(12.dp)); Text(if (flipped) "タップで問題へ" else "タップで答えを見る") }
                    // ブロック詳細: Columnは子要素を縦方向に配置します。
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // ブロック詳細: Rowは入力欄や操作ボタンを横方向に配置します。
                Button({ vm.grade(card, "Again"); flipped = false; index = (safeIndex + 1) % cards.size }, Modifier.weight(1f)) { Text("Again") }
                    // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                Button({ vm.grade(card, "Good"); flipped = false; index = (safeIndex + 1) % cards.size }, Modifier.weight(1f)) { Text("Good") }
                    // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
                Button({ vm.grade(card, "Easy"); flipped = false; index = (safeIndex + 1) % cards.size }, Modifier.weight(1f)) { Text("Easy") }
                    // ブロック詳細: ボタン押下時に検証を行い、ViewModelへ保存処理を依頼します。
            }
        }
    }
}
