# 隱私權政策 — QuillIndex

**生效日期：** 2026年12月28日  
**開發者：** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**聯絡方式：** `support@northfieldsoftware.co.uk` · `+447821354276`

## 1. 離線優先本機儲存
QuillIndex 預設離線運作。檔案掃描檔、CLAHE 濾鏡設定、行對齊轉錄本、戶口普查列以及姓氏索引均安全儲存於您裝置內應用程式專屬的 Room 資料庫與 DataStore 偏好設定中。

## 2. 選用雲端功能 (Pro 方案)
- **Gemini 2.5 Flash 古文字轉錄 (Firebase AI Logic)：** 當您在 Pro 啟用狀態下明確點擊「轉錄頁面」時，增強的手稿圖片將安全傳輸至 Google Firebase AI Logic，僅用於傳回結構化的行對齊轉錄 JSON。
- **選用 Google 登入與雲端備份：** 透過設定中的 Google Credential Manager 登入完全是選用的。啟用後，您的文件、戶口普查列與姓氏索引將儲存於 Cloud Firestore (`quill-index`) 中您專屬的使用者路徑 (`users/{uid}/...`)。

## 3. 權限與零第三方廣告追蹤器
- **相機 (`android.permission.CAMERA`)：** 僅用於您選擇在工作臺內拍攝手稿掃描檔時。
- **相片選擇器：** 使用 Android 零權限的系統相片選擇器來匯入手稿圖片。
- QuillIndex 包含 **零廣告** 與 **零第三方行為分析 SDK**。

## 4. 資料刪除
您隨透過與 `support@northfieldsoftware.co.uk` 聯絡，隨時登出、清除本機範例文件或要求完整刪除雲端同步記錄。