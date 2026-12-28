# InkMatrix Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task cleanly in `D:\App Factory\apps\ink-matrix`.

**Goal:** Build InkMatrix (`com.northfield.inkmatrix`), a 100% bespoke commercial Google Play Android app for hardware-agnostic screen-print and embroidery size-matrix quoting, with 100% green GitHub Actions CI, KVM Maestro E2E, and signed Play Release AAB.

**Architecture:** Single-flavor Play-first Compose app (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17) structured around a pure-Kotlin apparel decoration costing engine (`domain/`), Room + DataStore persistence (`data/local/`), Play Billing Library v8 (`data/billing/`), Gemini 2.5 Flash Firebase AI Logic with offline fallback (`data/ai/`), tenant-scoped Auth + named Firestore sync (`data/cloud/`), and a bespoke Size-Run Matrix Grid & Tiered Price Break Strip UI (`ui/`) plus Glance Widget and Quick Settings Tile (`superpower/`).

**Tech Stack:** Kotlin 2.1.20, AGP 8.9.1, Jetpack Compose Material 3 (BOM 2025.04.01), Room 2.7.0, DataStore 1.1.4, Glance 1.1.1, Play Billing 8.0.0, Firebase BoM 34.x/35.3.0 (`firebase-ai`, `firebase-auth`, `firebase-firestore`), Credential Manager 1.5.0, Robolectric 4.14.1 (`sdk=35`), Detekt 1.23.8, Spotless 7.0.2.

**Spec:** `docs/APP_SPEC.md` and `docs/DESIGN_IDENTITY.md`.

## Global Constraints
- Package ID: `com.northfield.inkmatrix`, `versionCode = 10000`, `versionName = "1.0.0"`.
- `FIREBASE_PROJECT_ID = "fleet-03-maani"`, `FIREBASE_TENANT_ID = "ink-matrix-bkdes"`, `FIRESTORE_DATABASE_ID = "ink-matrix"`.
- Zero local `./gradlew` or emulator execution; all build/lint/test/E2E/AAB runs execute on GitHub Actions.
- `Modifier.semantics { testTagsAsResourceId = true }` on root Compose container and inside every `ModalBottomSheet` and `AlertDialog`.
- Standard 13-locale parity passing `validate_i18n.py ink-matrix --fix-percent` with 0 errors.

## Review Focus
1. **Cold launch ViewModel instantiation**: `by viewModels()` uses `AndroidViewModelFactory`, which crashes unless `@JvmOverloads` or a single-arg `(Application)` constructor exists.
2. **2XL+ size upcharges & zero-quantity runs**: 0-piece runs must return $0 totals without divide-by-zero when computing unit price or break-even cost.
3. **CSV formula injection & malformed imports**: Leading `=`, `+`, `-`, `@`, `\t`, `\r` (even after leading spaces) must be prefixed with `'`, and oversized imports rejected cleanly.
4. **Offline/CI Firebase unavailability**: Missing `google-services.json` in PR #1 CI must never crash `FirebaseApp` initialization, AI analysis, or Cloud Sync UI.
5. **150% `fontScale` & narrow 360dp viewports**: Size-run stepper cells and docked tier strips must remain clickable (`>= 48dp`) without text clipping or off-screen CTAs.

---

### Task 1: Gradle Build, Detekt, ProGuard, Manifest, Resources & XML Config
- Author `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `config/detekt/detekt.yml`, `app/build.gradle.kts`, `app/proguard-rules.pro`, `app/src/test/resources/robolectric.properties`, `app/src/main/res/raw/keep.xml`, `app/src/main/res/xml/locales_config.xml`, `app/src/main/res/xml/file_paths.xml`, `app/src/main/res/xml/shortcuts.xml`, `app/src/main/res/xml/ink_matrix_widget_info.xml`, `app/src/main/AndroidManifest.xml`, and `app/src/main/res/values/strings.xml` + launcher icon vector/adaptive XMLs.

### Task 2: Pure-Kotlin Apparel Costing Engine & Export Sanitizer (`domain/`)
- Implement `GarmentModels.kt`, `MatrixCostEngine.kt`, `ExportSanitizer.kt`, and `MatrixCostEngineTest.kt` + `ExportSanitizerTest.kt` covering Youth/XS–5XL tallying, 2XL+ upcharges, screen vs embroidery math, zero-piece guards, tier break curves, and CSV sanitization.

### Task 3: Room Database, DataStore, Play Billing v8, Gemini 2.5 Flash AI & Tenant Cloud Sync (`data/`)
- Implement `InkMatrixDatabase.kt` (`@Upsert`, `exportSchema = true`), `PreferencesRepository.kt` (`Dispatchers.IO`), `BillingEntitlementRepository.kt` (Play Billing 8.0.0 + `ON_RESUME` + test preview), `ArtworkSpecAnalyzer.kt` (Firebase AI `gemini-2.5-flash` + offline analyzer fallback), `CloudSyncRepository.kt` (Credential Manager + tenant `FirebaseAuth` + named `FirebaseFirestore`), `ProposalPdfExporter.kt`, plus unit tests for billing/AI/sync fallbacks.

### Task 4: Bespoke Pantone Swatchbook UI, Interactive `Canvas`, Glance Widget & Quick Settings Tile (`ui/` + `superpower/`)
- Implement `Color.kt`, `Type.kt`, `Theme.kt`, `InkMatrixViewModel.kt`, `PantoneMatrixCanvas.kt`, `TopSwatchHeader.kt`, `TierPriceBreakStrip.kt`, `MatrixQuoteScreen.kt`, `HeatmapStudioScreen.kt`, `CatalogAiScreen.kt`, `ExportProSheet.kt`, `SettingsProScreen.kt`, `InkMatrixApp.kt`, `MainActivity.kt`, `InkMatrixQueueWidget.kt`, `RushQuoteTileService.kt`, and Robolectric Compose UI tests (`InkMatrixUiTest.kt`).

### Task 5: 13-Language Localization, Fastlane Storefront, Docs & Cloud CI Verification (PR #1)
- Generate genuine native translations via `flash_lite` subagents across 12 Android `values-<qual>/strings.xml`, 13 Fastlane metadata folders, `LICENSE`, `README.md`, `PRIVACY_POLICY.md`, and 24 `docs/i18n/` docs.
- Verify `python "D:\App Factory\scripts\validate_i18n.py" ink-matrix --fix-percent` passes with 0 errors.
- Push `feat/bespoke-app`, open PR #1, fix any CI findings until `compile-check` + `release-gate` are green, and merge to `main`.

### Task 6: Adversarial QA, 3 KVM Maestro E2E Flows & Signed Play AAB (PR #2)
- Branch `feat/qa-release-e2e`, run 1-pass adversarial QA (`flash`), author `.maestro/01-size-matrix-screen-quote.yaml`, `.maestro/02-embroidery-stitch-tiering.yaml`, `.maestro/03-pro-client-proposal-pdf.yaml`, push PR #2, verify Stage 1 + Stage 2 KVM Maestro + `release-gate` green, merge to `main`, and verify `play-publish.yml` (`build_only`) produces signed Release AAB.
