# Privacy Policy — QuillIndex

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Contact:** `support@northfieldsoftware.co.uk` · `+447821354276`

## 1. Offline-First Local Storage
QuillIndex operates offline by default. Archival scans, CLAHE filter settings, line-anchored transcriptions, census rows, and surname indices are stored locally on your device inside the app's private Room database and DataStore preferences.

## 2. Optional Cloud Features (Pro Tier)
- **Gemini 2.5 Flash Paleography (Firebase AI Logic):** When you explicitly tap **Transcribe Plate** with Pro active, the enhanced manuscript image is transmitted securely to Google Firebase AI Logic solely to return structured line-mapped transcription JSON.
- **Optional Google Sign-In & Cloud Backup:** Signing in with Google Credential Manager inside Settings is strictly optional. When enabled, your documents, census rows, and surname index are stored under your private user-scoped tenant path (`users/{uid}/...`) in Cloud Firestore (`quill-index`).

## 3. Permissions & Zero Third-Party Ad Trackers
- **Camera (`android.permission.CAMERA`):** Used only when you choose to capture a manuscript scan inside the workbench.
- **Photo Picker:** Uses Android's zero-permission system Photo Picker for archival image imports.
- QuillIndex contains **zero advertisements** and **zero third-party behavioral analytics SDKs**.

## 4. Data Deletion
You may sign out, clear local sample folios, or request complete deletion of cloud-synced records at any time by contacting `support@northfieldsoftware.co.uk`.
