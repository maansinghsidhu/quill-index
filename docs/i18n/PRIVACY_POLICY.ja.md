# プライバシーポリシー — QuillIndex

**発効日：** 2026年12月28日  
**開発者：** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**連絡先：** `support@northfieldsoftware.co.uk` · `+447821354276`

## 1. オフラインファーストのローカルストレージ
QuillIndexはデフォルトでオフラインで動作します。スキャン、CLAHEフィルター設定、文字起こし、姓の索引は、アプリのプライベートRoomデータベースおよびDataStore設定にローカルに保存されます。

## 2. オプションのクラウド機能（Proプラン）
- **Gemini 2.5 Flash 古文書解読（Firebase AI Logic）：** Proが有効な状態で「ページを文字起こし」を明示的にタップすると、拡張された手稿画像がGoogle Firebase AI Logicに安全に送信されます。
- **オプションのGoogleサインインとクラウドバックアップ：** 設定内のGoogle Credential Managerによるサインインは完全に任意です。有効にすると、ドキュメントと索引はCloud Firestore上のプライベートユーザーテナントパス (`users/{uid}/...`) に保存されます。

## 3. 権限とサードパーティ製広告トラッカーの排除
- **カメラ（`android.permission.CAMERA`）：** ワークベンチ内で手稿スキャンをキャプチャする場合のみ使用されます。
- **写真ピッカー：** Androidの権限不要なシステム写真ピッカーを使用します。
- QuillIndexには、**広告およびサードパーティ製の行動分析SDKは一切含まれていません**。

## 4. データ削除
`support@northfieldsoftware.co.uk` にご連絡いただくことで、いつでもサインアウト、サンプル資料の消去、クラウド同期レコードの完全削除を要求できます。