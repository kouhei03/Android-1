/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.clipboardhistory.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import kotlinx.coroutines.flow.Flow

class ClipboardHistoryRepository(
    private val accountDao: AccountDao,
    private val clipEntryDao: ClipEntryDao
) {
    val accounts: Flow<List<Account>> = accountDao.getAccounts()

    // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
    fun entries(accountId: Long, query: String): Flow<List<ClipEntry>> =
        clipEntryDao.getEntries(accountId, query)

    suspend fun accountCount(): Int = accountDao.count()

    suspend fun firstAccount(): Account? = accountDao.getFirst()

    suspend fun addAccount(name: String, colorIndex: Int): Long =
        accountDao.insert(Account(name = name.trim(), colorIndex = colorIndex))

    suspend fun updateAccount(account: Account) {
        accountDao.update(account)
    }

    suspend fun deleteAccount(account: Account) {
        accountDao.delete(account)
    }

    suspend fun latestEntry(accountId: Long): ClipEntry? = clipEntryDao.getLatest(accountId)

    suspend fun addEntry(accountId: Long, text: String) {
        clipEntryDao.insert(ClipEntry(accountId = accountId, text = text))
    }

    suspend fun togglePin(entry: ClipEntry) {
        clipEntryDao.update(entry.copy(isPinned = !entry.isPinned))
    }

    suspend fun deleteEntry(entry: ClipEntry) {
        clipEntryDao.delete(entry)
    }
}
