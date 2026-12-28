# QuillIndex — Cursive Paleography &amp; Census Ledger Workbench (Japanese)

**QuillIndex** (`com.northfield.quillindex`) は、**100%オフラインのインク拡張**、**行アンカー付き草書文字起こし**、および**構造化された国勢調査列の索引付け**のために構築された専用のAndroid家譜およびアーカイブ手稿スタジオです。

## 主な機能
- **デバイス上のCLAHEインク滲み・シミ除去エンジン**：フェードした没食子インクや鉛筆のストロークを黄ばんだシミや裏写りから分離するインタラクティブな `Canvas`。
- **同期された分割スクロールワークベンチ**：原版の横に拡張版プレートを並べて比較し、行ごとに編集。
- **権限不要の写真ピッカーと共有ターゲット**：スキャンをインポートし、ホーム画面用Jetpack Glanceウィジェットを同梱。
- **QuillIndex Pro**：**Gemini 2.5 Flash** 古文書解読、見開き**PDF資料**、**ZIPリサーチバンドル**、クロス文書の姓索引、オプションの**Cloud Firestoreバックアップ**。

## ビルドと検証
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## プライバシーとサポート
- プライバシーポリシー：[PRIVACY_POLICY.ja.md](PRIVACY_POLICY.ja.md)
- 開発者：Northfield Software LTD (`support@northfieldsoftware.co.uk`)