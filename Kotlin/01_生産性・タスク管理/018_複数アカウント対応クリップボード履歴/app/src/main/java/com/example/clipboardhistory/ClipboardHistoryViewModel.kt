/*
 * ファイル概要: 画面状態とRoomデータ操作を仲介します。
 * 使用方法: 画面操作に応じてアプリの記録を追加・削除します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.clipboardhistory

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.clipboardhistory.data.Account
import com.example.clipboardhistory.data.ClipEntry
import com.example.clipboardhistory.data.ClipboardHistoryDatabase
import com.example.clipboardhistory.data.ClipboardHistoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ブロック設定: 実験APIの許可。Composeで使用する実験的APIをこの宣言に限定します。
@OptIn(ExperimentalCoroutinesApi::class)
// ブロック設定: ViewModel。画面用の状態を保持し、Repositoryへデータ操作を依頼します。
class ClipboardHistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val database = ClipboardHistoryDatabase.getInstance(application)
    private val repository = ClipboardHistoryRepository(
        database.accountDao(),
        database.clipEntryDao()
    )

    private val clipboardManager =
        application.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    private val _selectedAccountId = MutableStateFlow<Long?>(null)

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val accounts: StateFlow<List<Account>> = repository.accounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val selectedAccount: StateFlow<Account?> = repository.accounts
        .combine(_selectedAccountId) { items, selectedId ->
            items.firstOrNull { it.id == selectedId } ?: items.firstOrNull()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val entries: StateFlow<List<ClipEntry>> = selectedAccount
        .combine(_query) { account, text -> account?.id to text.trim() }
        .flatMapLatest { (accountId, text) ->
            if (accountId == null) flowOf(emptyList()) else repository.entries(accountId, text)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            if (repository.accountCount() == 0) {
                repository.addAccount("個人", 0)
                repository.addAccount("仕事", 1)
            }
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun selectAccount(account: Account) {
        _selectedAccountId.value = account.id
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun setQuery(query: String) {
        _query.value = query
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun addAccount(name: String, colorIndex: Int) {
        if (name.trim().isEmpty()) return
        viewModelScope.launch {
            val id = repository.addAccount(name, colorIndex)
            _selectedAccountId.value = id
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun updateAccount(account: Account, name: String, colorIndex: Int) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return
        viewModelScope.launch {
            repository.updateAccount(account.copy(name = trimmedName, colorIndex = colorIndex))
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun deleteAccount(account: Account) {
        if (accounts.value.size <= 1) {
            _messages.tryEmit("最後のアカウントは削除できません")
            return
        }
        viewModelScope.launch {
            repository.deleteAccount(account)
            if (_selectedAccountId.value == account.id) {
                _selectedAccountId.value = null
            }
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun captureClipboard(silent: Boolean = false) {
        viewModelScope.launch {
            val text = readClipboardText()
            if (text.isNullOrBlank()) {
                if (!silent) _messages.tryEmit("クリップボードにテキストがありません")
                return@launch
            }
            val accountId = selectedAccount.value?.id ?: repository.firstAccount()?.id
            if (accountId == null) {
                if (!silent) _messages.tryEmit("アカウントがありません")
                return@launch
            }
            val latest = repository.latestEntry(accountId)
            if (latest != null && latest.text == text) {
                if (!silent) _messages.tryEmit("すでに保存済みです")
                return@launch
            }
            repository.addEntry(accountId, text)
            if (!silent) _messages.tryEmit("クリップボードの内容を保存しました")
        }
    }

    private fun readClipboardText(): String? {
        return try {
            val clip = clipboardManager.primaryClip ?: return null
            if (clip.itemCount == 0) return null
            clip.getItemAt(0).coerceToText(getApplication<Application>())?.toString()
        } catch (e: SecurityException) {
            null
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun copyToClipboard(text: String) {
        clipboardManager.setPrimaryClip(ClipData.newPlainText("clipboard_history", text))
        _messages.tryEmit("コピーしました")
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun addEntry(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val accountId = selectedAccount.value?.id ?: repository.firstAccount()?.id ?: return@launch
            repository.addEntry(accountId, trimmed)
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun togglePin(entry: ClipEntry) {
        viewModelScope.launch {
            repository.togglePin(entry)
        }
    }

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun deleteEntry(entry: ClipEntry) {
        viewModelScope.launch {
            repository.deleteEntry(entry)
        }
    }
}
