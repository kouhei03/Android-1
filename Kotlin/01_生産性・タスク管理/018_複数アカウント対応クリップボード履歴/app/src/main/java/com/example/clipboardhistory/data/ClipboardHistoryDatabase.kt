/*
 * ファイル概要: Roomデータベースの生成とインスタンス管理を定義します。
 * 使用方法: アプリ起動時にDatabaseインスタンスを取得して使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
// ブロック設定: パッケージ宣言。Kotlin型とAndroidリソースが属する名前空間を定義します。
package com.example.clipboardhistory.data

// ブロック設定: インポート群。Android、Compose、Room、Lifecycleの依存型をこのファイルへ取り込みます。
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// ブロック設定: Roomデータベース宣言。エンティティとDAOを登録します。
@Database(entities = [Account::class, ClipEntry::class], version = 1, exportSchema = false)
// ブロック設定: データベース実装。シングルトン生成とDAO参照を提供します。
abstract class ClipboardHistoryDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun clipEntryDao(): ClipEntryDao

    // ブロック設定: Companionオブジェクト。クラス共通定数と生成メソッドを提供します。
    companion object {
        @Volatile
        private var instance: ClipboardHistoryDatabase? = null

        // ブロック設定: 関数ブロック。入力を処理して結果または副作用を返します。
        fun getInstance(context: Context): ClipboardHistoryDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ClipboardHistoryDatabase::class.java,
                    "clipboard_history.db"
                ).build().also { instance = it }
            }
    }
}
