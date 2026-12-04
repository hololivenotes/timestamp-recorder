# タイムスタンプ記録 Android版

Windows版タイムスタンプ記録アプリをAndroid向けに再構成する試作プロジェクトです。

- 開発言語: Kotlin
- UI: Jetpack Compose
- Android Gradle Plugin: 8.9.2
- Kotlin: 2.0.21
- JDK: 17
- compileSdk / targetSdk: 35
- minSdk: 26 (Android 8.0)
- 現在のバージョン: 0.1.0 (試作)

## 開発環境

- Android Studio
- JDK 17
- Android SDK Platform 35

## ローカルでのビルド (Windows)

1. このリポジトリをクローンするか、ZIPでダウンロードします。
2. Android Studioでリポジトリのルートフォルダを開きます。
3. Gradle JDKを17に設定し、Android SDK Platform 35をインストールします。
4. Gradle Sync完了後、`Build > Build Bundle(s) / APK(s) > Build APK(s)` を実行します。
5. APKは `app/build/outputs/apk/debug/app-debug.apk` に出力されます。

コマンドラインの場合は、プロジェクトルートで `gradlew.bat assembleDebug` を実行します。

## GitHub Actions

`main`へのpush、Pull Request、またはActions画面からの手動実行でDebug APKをビルドします。成功するとActionsの実行詳細にあるArtifactsから `timestamp-recorder-debug-apk` をダウンロードできます。

## 開発状況・注意

この版は初期試作です。README.txtに現在の実装範囲と未実装項目を記載しています。実機での長時間計測、バックグラウンド継続、バックアップ機能などは今後の検証・実装対象です。重要な記録の唯一の保存先としてはまだ使用しないでください。

## 開発ルール

- 変更は小さな単位でコミットする。
- 大きな機能追加・修正はブランチとPull Requestで確認してからmainへ反映する。
- APIキー、パスワード、署名鍵、個人データをリポジトリへ登録しない。
