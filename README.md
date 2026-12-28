# QuillIndex — Cursive Paleography & Census Ledger Workbench

**QuillIndex** (`com.northfield.quillindex`) is a bespoke Android genealogy and archival manuscript studio built for **100% offline ink enhancement**, **line-anchored cursive transcription**, and **structured census column indexing**.

## Key Capabilities
- **On-Device CLAHE Ink-Bleed & Stain Removal Engine**: Separates faded iron-gall and graphite strokes from yellowed foxing stains and reverse-side bleed-through with a live split-compare `Canvas`.
- **Synchronized Split-Scroll Workbench**: Tap any bounding line anchor on the archival plate to focus and edit the corresponding transcript row, or slice lines directly into tabular census columns.
- **Zero-Permission Photo Picker & Share-Target**: Import scans via Android Photo Picker or share archival images directly into QuillIndex, and export Markdown, plain text, or formula-safe CSV.
- **QuillIndex Pro**: Multimodal **Gemini 2.5 Flash** paleography decoding, side-by-side plate + transcript **PDF dossiers**, **ZIP research bundles**, cross-document surname indexing, and optional **multi-tenant Cloud Firestore backup**.

## Build & Verification
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Privacy & Support
- Privacy Policy: [PRIVACY_POLICY.md](PRIVACY_POLICY.md)
- Developer: Northfield Software LTD (`support@northfieldsoftware.co.uk`)
