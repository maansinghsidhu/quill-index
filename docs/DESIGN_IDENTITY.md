# Design Identity — QuillIndex (`com.northfield.quillindex`)

## 1. Visual Archetype
**Archival Heritage Ledger** — Inspired by 19th-century manuscript reading rooms, acid-free rag paper folios, iron-gall calligraphy ink, and Prussian/cobalt archive indexing stamps. Every screen balances warm tactile paper surfaces with disciplined editorial typography and precision interactive tooling.

## 2. Color System & WCAG Contrast Verification
Material You dynamic color is available as an optional toggle in Settings (default **OFF** so QuillIndex's signature Archival Heritage Ledger palette defines first launch and screenshots).

### Light Palette (Archival Vellum)
| Token | Hex | Contrast / Pairing |
|---|---|---|
| `background` / `surface` | `#F7F3E9` | Base archival vellum |
| `surfaceContainerLowest` | `#FFFDF8` | Elevated folio sheet |
| `surfaceContainerLow` | `#F1ECE0` | Workbench control strip |
| `surfaceContainer` | `#EAE3D3` | Ledger row band |
| `surfaceContainerHigh` | `#E2DAC7` | Active cell / header chip |
| `onBackground` / `onSurface` | `#1E1916` | **14.9:1** on `#F7F3E9` (AAA) |
| `onSurfaceVariant` | `#534A42` | **7.7:1** on `#F7F3E9` (AAA) |
| `primary` | `#881337` | **8.1:1** on `#F7F3E9` (Iron-Gall Burgundy) |
| `onPrimary` | `#FFFFFF` | **8.8:1** on `#881337` |
| `primaryContainer` | `#F8DCE3` | Soft carmine tint |
| `onPrimaryContainer` | `#5C0A24` | **10.3:1** on `#F8DCE3` |
| `secondary` | `#1D4ED8` | **6.0:1** on `#F7F3E9` (Archival Cobalt) |
| `onSecondary` | `#FFFFFF` | **6.7:1** on `#1D4ED8` |
| `secondaryContainer` | `#DCE6FC` | Indexing wash |
| `onSecondaryContainer` | `#13318A` | **9.1:1** on `#DCE6FC` |
| `tertiary` | `#6D4C1D` | **7.3:1** on `#F7F3E9` (Aged Brass) |
| `onTertiary` | `#FFFFFF` | **7.9:1** on `#6D4C1D` |
| `tertiaryContainer` | `#F3E5CE` | Parchment brass wash |
| `onTertiaryContainer` | `#3E2A0B` | **10.5:1** on `#F3E5CE` |
| `error` | `#B42318` | **5.4:1** on `#F7F3E9` |
| `onError` | `#FFFFFF` | **5.9:1** on `#B42318` |
| `outline` | `#7A6E62` | Hairline dividers |
| `outlineVariant` | `#D2C8B6` | Ledger rule lines |

### Dark Palette (Walnut Archive)
| Token | Hex | Contrast / Pairing |
|---|---|---|
| `background` / `surface` | `#161412` | Walnut darkroom desk |
| `surfaceContainerLowest` | `#110F0D` | Recessed plate tray |
| `surfaceContainerLow` | `#1F1B18` | Control surface |
| `surfaceContainer` | `#27221E` | Ledger row band |
| `surfaceContainerHigh` | `#312B26` | Active folio strip |
| `onBackground` / `onSurface` | `#F3EDE2` | **15.1:1** on `#161412` (AAA) |
| `onSurfaceVariant` | `#C9BEB0` | **9.2:1** on `#161412` (AAA) |
| `primary` | `#F48CA8` | **7.5:1** on `#161412` (Luminous Carmine) |
| `onPrimary` | `#49041B` | **8.2:1** on `#F48CA8` |
| `primaryContainer` | `#6B102E` | Deep burgundy container |
| `onPrimaryContainer` | `#FFDCE5` | **10.5:1** on `#6B102E` |
| `secondary` | `#93B4FD` | **8.2:1** on `#161412` (Archival Sky) |
| `onSecondary` | `#0A256E` | **9.1:1** on `#93B4FD` |
| `secondaryContainer` | `#1A3A8F` | Deep cobalt container |
| `onSecondaryContainer` | `#E0EAFF` | **10.8:1** on `#1A3A8F` |
| `tertiary` | `#DFB87C` | **9.4:1** on `#161412` (Warm Gilt) |
| `onTertiary` | `#362409` | **8.7:1** on `#DFB87C` |
| `tertiaryContainer` | `#523914` | Aged brass dark |
| `onTertiaryContainer` | `#F7E8CF` | **10.6:1** on `#523914` |
| `error` | `#F89098` | **7.5:1** on `#161412` |
| `onError` | `#4F070E` | **7.5:1** on `#F89098` |
| `outline` | `#9A8F82` | Crisp rule lines |
| `outlineVariant` | `#443C35` | Ledger grid borders |

## 3. Typography & Tabular Numerals
- **Display & Transcribed Prose (`Newsreader` / `FontFamily.Serif`)**: Used for manuscript titles, transcribed cursive prose lines, and editorial empty-state headings.
- **Ledger UI & Controls (`Inter` / `FontFamily.SansSerif`)**: High-legibility labels, filter pills, surname chips, and settings rows.
- **Ledger IDs, Confidence %, CSV/GEDCOM Fields (`JetBrains Mono` / `FontFamily.Monospace`)**: Always styled with `fontFeatureSettings = "tnum"` for aligned columns across census rows, line indices (`L01`–`L12`), contrast percentages, and subscription prices.
- **Font-Scale Resilience (`150%`)**: All cards, chips, top bars, and buttons avoid rigid single-line truncation or fixed heights, using `heightIn(min = 48.dp)` and responsive wrapping (`FlowRow` / `verticalScroll`).

## 4. Bespoke UX Navigation Paradigm
**Synchronized Split-Scroll Manuscript Workbench**:
- **Single-frame workbench** with top mode pills (`Workbench`, `Index`, `Settings`) and active manuscript switcher.
- **Upper Interactive Plate**: Custom `Canvas` (`InkBleedFilterCanvas`) displaying the archival manuscript plate with a draggable split-curtain comparator (Original vs. CLAHE + Stain-Removed), interactive **Line-by-Line Bounding Anchors**, toggleable **Census-Column Grid Slicer** dividers, and **Glare-Free Crop** guides.
- **Lower Synchronized Editor**: Tapping any line on the plate highlights & scrolls to that line in the transcript/census editor; tapping a row in the editor moves the bounding anchor on the plate with subtle `TextHandleMove` haptic feedback.

## 5. Native Android Superpowers
1. **Android Photo Picker Zero-Permission Import** (`ActivityResultContracts.PickVisualMedia`) + **Incoming Image Share-Target** (`ACTION_SEND`).
2. **Share-Target Markdown, CSV, and Side-by-Side PDF Dossier Export** via `FileProvider`.
3. **Jetpack Glance Home Screen Widget (`QuillIndexWidget`)**: Live folio summary, indexed surname count, and one-tap jump into the active manuscript.
4. **App Shortcuts (`shortcuts.xml`)**: Direct launch into Scan Import or Surname Index.
