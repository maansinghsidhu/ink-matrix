# InkMatrix — Design Identity (`docs/DESIGN_IDENTITY.md`)

## 1. Brand Archetype & Mood
- **Archetype:** **Print-Shop Pantone Swatchbook** (tactile screen-printing ink cards, press registration crosshairs, heat-press density bars, and crisp tabular size-run tally sheets).
- **Anti-Slop Differentiator:** Zero generic bottom-navigation SaaS shell. InkMatrix opens directly into a tactile **Size-Run Matrix Grid & Tiered Price Break Strip** command surface—built for print-shop estimators, embroidery operators, and merch buyers standing at the press or counter.

## 2. Verified Light & Dark Color System (`>= 4.5:1` WCAG AA Contrast)
- **Brand Signature Palette (Default, with optional Material You Dynamic Color toggle in Settings):**
  - **Light Theme:**
    - `background` / `surface`: `#F9F8FC` (Crisp Rag Swatch Paper)
    - `surfaceContainerLow`: `#F3F0FA` · `surfaceContainer`: `#ECE7F6` · `surfaceContainerHigh`: `#E3DCF2`
    - `onSurface` / `onBackground`: `#16151D` (Carbon Plastisol Ink — ~17.4:1 on `#F9F8FC`)
    - `onSurfaceVariant`: `#4A455C` (~8.4:1 on `#F9F8FC`)
    - `primary`: `#5B3CC4` (Pantone Registration Violet — 6.87:1 on `#F9F8FC`) · `onPrimary`: `#FFFFFF` (7.27:1)
    - `primaryContainer`: `#E7E0FF` · `onPrimaryContainer`: `#220E6B` (>11:1)
    - `secondary`: `#B81D2B` (Screen-Shop Crimson — 6.1:1 on `#F9F8FC`) · `onSecondary`: `#FFFFFF` (6.3:1)
    - `secondaryContainer`: `#F2545B` (Pantone Coral-Red Swatch Chip) · `onSecondaryContainer`: `#16151D` (5.34:1)
    - `tertiary`: `#0F6B5C` (Water-Based Teal Ink — 6.4:1 on `#F9F8FC`) · `onTertiary`: `#FFFFFF`
    - `outline`: `#6F6985` · `outlineVariant`: `#CFC8E2`
  - **Dark Theme:**
    - `background` / `surface`: `#16151D` (Darkroom Exposure Table)
    - `surfaceContainerLow`: `#1D1B26` · `surfaceContainer`: `#252230` · `surfaceContainerHigh`: `#2F2B3D`
    - `onSurface` / `onBackground`: `#F4F2FA` (~16.1:1 on `#16151D`)
    - `onSurfaceVariant`: `#C7C1D9` (~10.1:1 on `#16151D`)
    - `primary`: `#B8A6FF` (Luminous UV Violet — 8.5:1 on `#16151D`) · `onPrimary`: `#1E0B5C` (7.6:1)
    - `primaryContainer`: `#5B3CC4` · `onPrimaryContainer`: `#FFFFFF` (7.27:1)
    - `secondary`: `#F2545B` (Coral Registration Accent — 5.3:1 on `#16151D`) · `onSecondary`: `#16151D` (5.34:1)
    - `secondaryContainer`: `#7B1722` · `onSecondaryContainer`: `#FFDAD9`
    - `tertiary`: `#5CE0C8` (Cyan Discharge Ink — 11.4:1 on `#16151D`) · `onTertiary`: `#05332B`
    - `outline`: `#928BA8` · `outlineVariant`: `#3D384F`

## 3. Typography & Tabular Numerals
- **Display (`displayLarge`, `headlineMedium`, `titleLarge`):** `Outfit` (`SemiBold` / `Bold`) — geometric ink-press authority.
- **Body & Labels (`bodyLarge`, `bodyMedium`, `labelLarge`):** `Work Sans` (`Regular` / `Medium` / `SemiBold`) — crisp legibility at `100%`–`150%` `fontScale`.
- **Matrix Quantities, Stitch Counts & Currency (`tnum`):** `Space Mono` (`Regular` / `Bold`) with `fontFeatureSettings = "tnum"` on every size-cell counter, unit price, margin percentage, stitch-minute runtime, and total.

## 4. Navigation Paradigm: Size-Run Matrix Grid & Tiered Price Break Strip
1. **Top Swatch Strip (Custom `statusBarsPadding()` Header):** Job title / process mode badge (`Screen Print` / `Embroidery`), unit price & margin summary pill, and quick overflow/tools actions (Saved Quotes, Artwork AI, Settings/Pro).
2. **Docked Tiered Price Break Strip:** Horizontal scrollable/interactive quantity tier strip (`12+`, `24+`, `48+`, `72+`, `144+`, `288+`) showing live active break, next-tier savings nudge, and quick view switchers (`Matrix`, `Canvas`, `Catalog & AI`, `Export & Pro`) integrated as tactile press-station tabs rather than generic Material bottom tabs.
3. **Adaptive Layout:** Compact phones stack the Size-Run Matrix Grid above the Cost Breakdown Deck; expanded width / landscape places the Matrix Grid alongside the Live Cost & Margin Inspector.

## 5. Signature Interactive Compose `Canvas` Control
- **Interactive Pantone-Style Color Station & Size-Run Heatmap Matrix (`PantoneMatrixCanvas`):**
  - Renders active ink/thread Pantone stations with screen mesh / stitch-zone density bars alongside an XS–5XL + Youth size-run heat distribution and a **drag-to-adjust tier break marker** track.
  - Supports pointer drag on the tier-break threshold needle with `HapticFeedbackType.TextHandleMove` ticks as the run crosses discount tiers (`12`, `24`, `48`, `72`, `144`, `288`) and tap-to-inspect individual Pantone ink/thread stations.

## 6. Native Android Superpowers
1. **Jetpack Glance Live Production Queue Widget (`InkMatrixQueueWidget`):** Displays today's active quote/production run totals (garment count, decoration process, unit price, and scheduled stitch/press minutes) with one-tap launch into the active job or a fresh rush quote.
2. **Quick Settings Tile (`RushQuoteTileService`):** Launches InkMatrix directly into Rush Quote mode from the Android notification shade.
3. **Static App Shortcuts (`res/xml/shortcuts.xml`):** `New Screen Quote`, `Embroidery Calc`, `Artwork AI Scan`.

## 7. Accessibility & Edge-to-Edge Contract
- `enableEdgeToEdge()` in `MainActivity`, `statusBarsPadding()` on top headers, `navigationBarsPadding()` + `imePadding()` on bottom sheets and docked strips.
- Minimum `48.dp` touch targets on all `+`/`-` size steppers, tier chips, and icon buttons.
- `Modifier.semantics { testTagsAsResourceId = true }` on root Compose container and inside every `ModalBottomSheet` and `AlertDialog` content root.
- Verified at `1.0x` and `1.5x` `fontScale` with `maxLines` + ellipsis/wrapping safeguards and zero clipped buttons.
