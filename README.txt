タイムスタンプ記録 Android 試作版 0.1.0
========================================

これはWindows版タイムスタンプ記録アプリの仕様をもとに、Android向けに
Kotlin / Jetpack Composeで作成した最初の試作プロジェクトです。
Python版をAPKへ直接変換したものではなく、Android用に画面と処理を作り直しています。

■ 現在入っている機能
・通常記録 / ラップモードの切り替え
・大きなSTART / STOPボタン
・ラップモードのLAPボタン、控えめなSTOP / RESET
・停止後の計測再開
・通常記録のメモ入力と保存
・ラップ時間 / 累計時間の記録
・最速 / 最遅 / 平均ラップの表示
・履歴一覧、履歴削除
・1倍 / 1.25倍 / 1.5倍 / 2倍の速度設定
・計測中の画面消灯抑止
・履歴をアプリ内ストレージに保存（アプリ再起動後も保持）

■ まだ未実装・未検証の項目
・TXTログのドラッグ＆ドロップ再開（Androidでは別方式が必要）
・バックアップ専用フォルダへのエクスポート / インポート
・履歴の個別メモ編集
・画面消灯後やアプリがバックグラウンドに移った場合の長時間計測
・通知 / Foreground Serviceによる継続計測
・端末実機での表示・操作テスト
・Windows版とのログ形式の互換性

※現在の保存先はアプリ専用の内部ストレージです。アプリをアンインストールすると
　通常は履歴も削除されます。重要な記録の保管にはまだ使用しないでください。

■ 開発環境
・Android Studio（最新版推奨）
・JDK 17
・Android SDK Platform 35
・Gradle 8.11.1（同梱のgradlew / gradlew.batが初回起動時に取得します）

■ APKの作成方法（Windows）
1. ZIPを展開します。
2. Android Studioを起動し、展開した TimestampRecorderAndroid フォルダを開きます。
3. Gradle JDKに JDK 17 を指定します。
4. Android SDK Platform 35 が未導入ならSDK Managerから追加します。
5. Gradle Syncが完了したら、メニューの Build > Build Bundle(s) / APK(s) > Build APK(s) を選びます。
6. APKは通常 app\build\outputs\apk\debug\app-debug.apk に作成されます。

コマンドラインの場合はプロジェクトフォルダで次を実行します。
  gradlew.bat assembleDebug

初回ビルド時はGradleおよびAndroid依存ライブラリのダウンロードが必要です。

■ アプリ情報
アプリ名：タイムスタンプ記録
Application ID：jp.example.timestamprecorder
最低対応：Android 8.0（API 26）
Target SDK：35
バージョン：0.1.0（試作）
