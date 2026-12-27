# Privacy Policy — InkMatrix

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD, 89 Queens Head Road, Birmingham, UK  
**Contact:** maanindersinghsidhu@gmail.com  
**Online Policy:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ink-matrix

## 1. Offline-First & Zero Tracking
InkMatrix runs 100% offline by default for garment size-run quoting, screen/embroidery costing, and production job-ticket/CSV exports. We display **zero ads** and include **zero third-party ad SDKs or behavioral analytics trackers**.

## 2. Data Stored Locally
Quotes, garment blank prices, Pantone station presets, and shop hourly-rate preferences are stored locally on your device using Android Room and DataStore Preferences.

## 3. Optional Cloud Sync & Google Sign-In
If you choose to sign in with Google in Settings, InkMatrix uses Google Credential Manager and a tenant-isolated Firebase Authentication tenant (`ink-matrix-bkdes`) plus a dedicated Cloud Firestore database (`ink-matrix`) solely to back up and sync your own quotes under `/users/{uid}/`.

## 4. Artwork Spec AI (Gemini 2.5 Flash)
When you explicitly choose an artwork mockup image for AI estimation, the selected image is processed via Firebase AI Logic (`gemini-2.5-flash`) solely to return color-separation and stitch estimates. When offline, InkMatrix performs local on-device heuristic color analysis without network transmission.

## 5. Purchases & Data Deletion
In-app subscriptions and lifetime unlocks are processed by Google Play Billing. To delete local data, uninstall the app or delete saved quotes inside the Catalog tab. To request cloud data deletion, contact `maanindersinghsidhu@gmail.com`.
