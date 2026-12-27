# SoftMix (`soft-mix`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #36 of 150 (Wave 2 · Position #6/30)
- **Package ID:** `com.northfield.softmix`
- **Google Play Title (`<= 30` chars):** `SoftMix: Pressure Wash Quote`
- **Cluster & Pillar:** `A3` — Mobile Field Services, Property Inspection, Cleaning & Specialty Technicians (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **92/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `soft-mix-utlrt`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `soft-mix`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#soft-mix`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Dial exact SH% soft-wash ratios and quote driveways & siding in bright sunlight.
- **Competitor Gap Verified:** Pressure washing and soft-wash contractors complain that general CRM apps (QuoteIQ, Jobber) cost $30-$150/mo, fail outdoors with tiny low-contrast UIs under blinding sunlight, and lack dedicated downstream-injector / proportioner valve sodium hypochlorite (SH %) dilution math.
- **Primary ASO Keyword:** `pressure washing estimate app`
- **Secondary ASO Keywords:** `soft wash mix calculator`, `bleach dilution ratio app`, `house wash quote builder`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Tactile Proportioner Dial Deck & Surface Bid Card Stack**
- **Design Archetype:** Tactile Instrument
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F0F6FA` · Dark Surface: `#0B151E`
  - Primary Accent: `#0284C7` · Secondary Accent: `#84CC16`
- **Typography Pairing:** Barlow Condensed (Bold outdoor headers) + JetBrains Mono (SH%, GPM & sq-ft tnum) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Custom Compose Canvas dual-ring proportioner valve dial simulating SH, Water, and Surfactant metering knobs with instant live output % readout and haptic detents.
- **Native Android Superpower:** Jetpack Glance Widget displaying saved downstream/proportioner rig ratios right on the truck-mount tablet home screen for instant driveway reference.
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Dual chemical & area estimator: (1) Soft-wash proportioner engine calculating exact SH% (10%-12.5% source), water, and surfactant oz for batch tanks, metering valve dial positions (0-5), and downstream injector draw ratios (10:1, 15:1, 20:1) adjusted by target surface (stucco, vinyl, shingle roof, concrete); (2) Area & linear bid calculator with pitch/story multiplier and chemical gallon consumption.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- Offline soft-wash batch tank, downstream injector & proportioner dial SH% calculator
- Driveway, sidewalk, deck, and multi-story siding sq-ft bid estimator with pitch multipliers
- Substrate target presets (asphalt roof, vinyl, brick, concrete) with chemical gallon usage output
- Sunlight-readable high-contrast gloves-on UI with instant SMS/CSV quote export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`softmix_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`softmix_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`softmix_pro_lifetime`): `$49.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) exterior photo stain & delicate-surface SH% safety analyzer
- Firebase Auth & Named Cloud Firestore sync across estimator phone and rig crew tablets
- Branded homeowner estimate PDF with Good/Better/Best house-wash + concrete-seal packages and terms
- Multi-rig injector calibration profiles, chemical cost-per-gallon tracking, and seasonal job margin logs
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Surface stain & substrate safety advisor via Firebase AI Logic (gemini-2.5-flash): analyzes customer property photos from Photo Picker to classify organic vs rust/efflorescence stains, flag delicate substrates (oxidized siding, cedar, limestone), and output safe SH% target range + surfactant prep checklist in JSON.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`wash_jobs`, `mix_recipes`, `surface_rate_cards`, `equipment_rigs`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `marketplace-review-checklists`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-sh-proportioner-batch-mix-calc.yaml`
- `.maestro/02-driveway-and-siding-sqft-quote.yaml`
- `.maestro/03-save-rig-preset-and-share-quote.yaml`
