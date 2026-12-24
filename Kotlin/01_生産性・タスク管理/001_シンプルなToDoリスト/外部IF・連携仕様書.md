# シンプルなToDoリスト 外部IF・連携仕様書

## 1. 現行仕様

現行アプリは外部API、バックエンド、ネットワーク通信、プッシュ通知、
ディープリンク、App Links、Android Intent連携を使用しません。

通信に必要な認証、タイムアウト、リトライ、エラーコード、ペイロード仕様は該当ありません。

## 2. 内部連携

データ連携はCompose、ViewModel、Repository、Room間のKotlin Flowと
suspend関数によるローカル処理です。

| 開始元 | 終点 | データ形式 | 目的 |
|---|---|---|---|
| Compose | ViewModel | メソッド呼び出し | ユーザー操作をデータ操作へ変換 |
| ViewModel | Repository | suspend関数 | DAO操作を依頼 |
| Repository | Room DAO | Entity / suspend関数 | 永続化操作 |
| Room DAO | ViewModel | `Flow<List<Todo>>` | データ変更を画面へ通知 |

## 3. 将来の外部連携を追加する場合

外部APIや同期機能を追加する場合は、次を別途確定します。

- ベースURL、認証方式、トークン更新
- タイムアウト、リトライ方針
- エンドポイント、リクエスト／レスポンスJSON
- エラーコードとアプリ側の表示・回復処理
- ディープリンク、FCMペイロード、インテント連携
