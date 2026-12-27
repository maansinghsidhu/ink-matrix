# InkMatrix (`ink-matrix`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #38 of 150 (Wave 2 · Position #8/30)
- **Package ID:** `com.northfield.inkmatrix`
- **Google Play Title (`<= 30` chars):** `InkMatrix: Screen Print Quote`
- **Cluster & Pillar:** `A4` — Artisan Production, Culinary Business, CNC/Shop & Micro-Ag Operations (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **92/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `ink-matrix-bkdes`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `ink-matrix`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ink-matrix`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Hardware-agnostic screen-print & embroidery size-matrix quoting in seconds.
- **Competitor Gap Verified:** Play Store apparel/embroidery apps (Artspira, Creativate) suffer heavy hardware brand lock-in (Brother/Singer only), push design-pack subscriptions, and lack practical shop quoting tools for screen-setup charges, ink/color counts, stitch-count runtime, and XS-5XL size-run pricing tiers.
- **Primary ASO Keyword:** `screen printing quote app`
- **Secondary ASO Keywords:** `embroidery stitch price calc`, `tshirt size matrix pricing`, `apparel shop estimator`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Size-Run Matrix Grid & Tiered Price Break Strip**
- **Design Archetype:** Print-Shop Pantone Swatchbook
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F9F8FC` · Dark Surface: `#16151D`
  - Primary Accent: `#5B3CC4` · Secondary Accent: `#F2545B`
- **Typography Pairing:** Outfit (Display) + Work Sans (Body) + Space Mono (Matrix Quantities) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Pantone-Style Color Station & Size-Run Heatmap Matrix with drag-to-adjust tier break markers
- **Native Android Superpower:** Glance Live Production Queue Widget showing today's active screen/embroidery run totals & Quick Settings Tile for instant rush-quote entry
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Apparel decoration costing & production matrix engine: tallies garment quantities across XS-5XL + youth sizes with upcharges for 2XL+, computes screen-printing setup/reclaim/flash-cure fees and plastisol/water-based ink coverage per color station, calculates embroidery hooping time + stitch-count runtime (stitches / SPM + color-change trims), and applies automatic quantity price-break discount curves with contract vs retail margins.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline garment size-run matrix & screen/embroidery quoter with zero login or ads
- Automatic 2XL+ size upcharges, screen-count setup amortization & stitch-minute runtime math
- Interactive quantity tier slider showing break-even vs retail per-piece pricing
- Clean job-ticket text & CSV size breakdown export for production floor

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`inkmatrix_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`inkmatrix_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`inkmatrix_pro_lifetime`): `$64.99`
- **Pro Features:**
- Gemini 2.5 Flash artwork mockup analyzer for auto-estimating print colors, stitch counts & placements
- Multi-device shop team sync & cloud quote backup via Google Sign-In & Cloud Firestore
- Client-ready branded PDF apparel proposal with size-matrix table & artwork placement summary
- Saved garment blank catalogs, custom tiered markup matrices & quote conversion history
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal artwork mockup & DST/PES spec screenshot analyzer via Gemini 2.5 Flash returning structured JSON color-separation count, estimated stitch density zones, print placement dimensions, and recommended mesh/stabilizer specs.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`print_quotes`, `garment_catalogs`, `pricing_matrices`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `e2e-feature-qa`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-size-matrix-screen-quote.yaml`
- `.maestro/02-embroidery-stitch-tiering.yaml`
- `.maestro/03-pro-client-proposal-pdf.yaml`
