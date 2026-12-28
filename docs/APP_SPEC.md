# QuillIndex (`quill-index`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #79 of 150 (Wave 3 · Position #19/30)
- **Package ID:** `com.northfield.quillindex`
- **Google Play Title (`<= 30` chars):** `QuillIndex: Cursive & Census`
- **Cluster & Pillar:** `B5` — CameraX Optical Rulers, Spatial Layout, Diagram OCR & Assistive Vision (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **89/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `quill-index-y0k56`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `quill-index`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quill-index`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Enhance faded archival ink, transcribe historical cursive letters, and index census ledger columns.
- **Competitor Gap Verified:** Play Store handwriting transcribers turn 19th-century cursive and faded postcards into walls of '[illegible]' text, dump census sheets as unstructured paragraphs instead of columns, and lock users into costly subscriptions.
- **Primary ASO Keyword:** `historical cursive transcriber`
- **Secondary ASO Keywords:** `genealogy census ocr`, `old handwriting reader app`, `archival postcard transcriber`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Synchronized Split-Scroll Manuscript Workbench**
- **Design Archetype:** Archival Heritage Ledger
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F7F3E9` · Dark Surface: `#161412`
  - Primary Accent: `#881337` · Secondary Accent: `#1D4ED8`
- **Typography Pairing:** Newsreader (transcribed prose) + Inter (ledger UI) + JetBrains Mono (GEDCOM/CSV fields and line IDs) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Live Adaptive Ink-Bleed Contrast and Stain-Removal Filter Slider with Line-by-Line Bounding Anchor
- **Native Android Superpower:** Android Photo Picker Zero-Permission Archival Scan Import and Share-Target Markdown/CSV Export
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
On-device CLAHE adaptive histogram and ink-channel isolation filter pipeline enhancing faded iron-gall/pencil strokes, paired with manual/guided census-column grid slicer and searchable name/date/place index database.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline archival ink-contrast enhancer, bleed-through reducer, and glare-free page cropper with zero ads
- Interactive census-column grid slicer with side-by-side line-anchored transcription editor
- Local surname, date, and location keyword index across an active family document
- Plain-text, Markdown, and CSV census-row share export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`quillindex_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`quillindex_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`quillindex_pro_lifetime`): `$69.99`
- **Pro Features:**
- Gemini 2.5 Flash paleography and archival cursive transcriber decoding 18th-20th century letters, postcards, and tabular census ledgers into confidence-tagged JSON
- Multi-device genealogy archive backup and surname index sync via Firebase Auth and Cloud Firestore
- Side-by-side original-plate plus transcript PDF dossier and ZIP research bundle export
- Custom historical-abbreviations glossary, multi-document surname cross-index, and batch postcard ingest
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal Gemini 2.5 Flash paleography engine reading ink-enhanced historical cursive letters, postcard backs, and multi-column census ledgers, returning line-mapped transcripts with confidence scores and extracted names/dates/places.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/archival_documents`, `users/{uid}/census_rows`, `users/{uid}/surname_index`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `backend-resilience`
- `android-qa-testing`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-ink-filter-enhance-crop.yaml`
- `.maestro/02-census-grid-transcribe.yaml`
- `.maestro/03-pro-surname-dossier-pdf.yaml`
