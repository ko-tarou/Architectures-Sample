# Architecture-Sample
About Architecture Explanation

### Software Architecture
- MVC
- MVVM
- MVP
- MVI
- StateMachine
- Multi Activity
- Fragment
- CreanArchitecture
- Bloc
- Flux
  - redux
  - TCA

### Other
- TDD
- BDD

## MVC ブランチ

このブランチでは、MVC（Model-View-Controller）アーキテクチャパターンを使用してタスク管理アプリを実装しています。

### アーキテクチャ概要

#### Model
- **データモデル**: `model/` パッケージ
  - `User.kt`: ユーザー情報
  - `Project.kt`: プロジェクト情報
  - `Task.kt`: タスク情報
  - `ProjectWithTasks.kt`: プロジェクトとタスクの関連データ
  - `TaskStatistics.kt`: 統計情報

- **データアクセス層**: `data/` パッケージ
  - `local/`: Roomデータベース（ローカルストレージ）
    - `AppDatabase.kt`: データベース定義
    - `dao/`: データアクセスオブジェクト
  - `repository/`: リポジトリパターン
    - `AuthRepository.kt`: 認証関連のデータアクセス
    - `ProjectRepository.kt`: プロジェクト関連のデータアクセス
    - `TaskRepository.kt`: タスク関連のデータアクセス
    - `SyncRepository.kt`: データ同期処理

#### View
- **UIコンポーネント**: `view/` パッケージ
  - 純粋なUIコンポーネントのみを担当
  - 状態管理やロジックは一切含まない
  - 状態とコールバックをパラメータとして受け取る
  - Compose UIを使用した画面実装
  - Material Design 3に準拠
  - 例: `view/settings/SettingsView.kt`, `view/project/ProjectListView.kt`

#### Controller
- **ビジネスロジック**: `controller/` パッケージ
  - `auth/`: 認証関連
    - `AuthController.kt`: ログイン・登録処理
    - `OnboardingController.kt`: オンボーディング画面
  - `project/`: プロジェクト管理
    - `ProjectListController.kt`: プロジェクト一覧・作成・編集
  - `task/`: タスク管理
    - `TaskListController.kt`: タスク一覧・作成
    - `TaskDetailController.kt`: タスク詳細・編集
  - `statistics/`: 統計・分析
    - `StatisticsController.kt`: 統計画面
  - `settings/`: 設定
    - `SettingsController.kt`: 設定画面

### 実装機能

#### 認証機能
- ✅ ユーザー登録（メール・パスワード）
- ✅ ログイン（メール・パスワード）
- ✅ ログアウト
- ✅ パスワードリセット（実装済み、UI未実装）
- ✅ Googleアカウントログイン（実装済み、UI未実装）
- ✅ オンボーディング画面

#### プロジェクト管理
- ✅ プロジェクト一覧表示
- ✅ プロジェクト作成
- ✅ プロジェクト編集
- ✅ プロジェクト削除（確認ダイアログ付き）
- ✅ 進捗状況表示（プログレスバー）

#### タスク管理
- ✅ タスク一覧表示（未完了/完了切り替え）
- ✅ タスク作成
- ✅ タスク編集
- ✅ タスク削除
- ✅ タスク検索
- ✅ タスク並び替え（優先度順、期限順、作成日順）
- ✅ 優先度設定（高・中・低）
- ✅ 期限日設定

#### 統計・分析機能
- ✅ 週間完了タスク数
- ✅ 月間完了タスク数
- ✅ 期限超過タスク数
- ✅ 優先度別分布

#### 設定機能
- ✅ ユーザープロフィール表示
- ✅ テーマ切り替え（ライト・ダーク）
- ✅ 通知設定

#### オフライン機能
- ✅ ローカルデータベース（Room）によるオフライン対応
- ✅ オンライン復帰時の自動同期

#### 通知機能
- ✅ 期限通知（1日前、1時間前）

### 技術スタック

- **言語**: Kotlin
- **UI**: Jetpack Compose
- **データベース**: Room（ローカル）、Firestore（リモート）
- **認証**: Firebase Authentication
- **ナビゲーション**: Navigation Compose
- **非同期処理**: Kotlin Coroutines
- **依存性注入**: 手動（MVCパターンに合わせて）

### セットアップ

1. Firebaseプロジェクトを作成し、`google-services.json`を`app/`ディレクトリに配置
2. Firebase Authenticationでメール/パスワード認証を有効化
3. Firestoreデータベースを作成
4. プロジェクトをビルドして実行

### 注意事項

- Firebaseの設定が必要です（`google-services.json`）
- 一部の機能（Googleログイン、パスワードリセットUI）は実装済みですが、UIが未実装です
- 通知機能はAndroid 13以上で権限リクエストが必要です

### MVCパターンの特徴

この実装では、AndroidにおけるMVCパターンを以下のように解釈しています：

- **Model**: データモデルとRepository層（ビジネスロジックとデータアクセス）
- **View**: 純粋なUIコンポーネント（`view/`パッケージ）
  - 状態管理やロジックは一切含まない
  - 状態とコールバックをパラメータとして受け取る
  - 完全に再利用可能でテストしやすい
- **Controller**: ビジネスロジックと状態管理（`controller/`パッケージ）
  - ViewとModelの仲介
  - ユーザー入力の処理
  - 状態管理（`remember`, `mutableStateOf`など）
  - 画面遷移の制御

#### 責務分離の例

```kotlin
// View: view/settings/SettingsView.kt
@Composable
fun SettingsView(
    currentUser: User?,
    darkTheme: Boolean,
    onDarkThemeChanged: (Boolean) -> Unit,  // コールバック
    onLogoutClick: () -> Unit                // コールバック
) {
    // UIコンポーネントのみ
    Switch(checked = darkTheme, onCheckedChange = onDarkThemeChanged)
    Button(onClick = onLogoutClick) { Text("ログアウト") }
}

// Controller: controller/settings/SettingsController.kt
class SettingsController(private val authRepository: AuthRepository) {
    @Composable
    fun SettingsScreen(navController: NavController) {
        // 状態管理
        var darkTheme by remember { mutableStateOf(false) }
        val currentUser = authRepository.getCurrentUserFlow().collectAsState(...)
        
        // Viewに状態とコールバックを渡す
        SettingsView(
            currentUser = currentUser,
            darkTheme = darkTheme,
            onDarkThemeChanged = { darkTheme = it },
            onLogoutClick = {
                scope.launch {
                    authRepository.signOut()  // Model操作
                    navController.navigate(...)  // 画面遷移
                }
            }
        )
    }
}
```

この分離により、Viewは完全に独立しており、異なるControllerから再利用可能です。
