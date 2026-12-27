# SoftMix — Pressure Wash & Soft-Wash Proportioner Quote App

**SoftMix** (`com.northfield.softmix`) is a high-contrast, sunlight-readable Android field instrument built for pressure-washing and soft-wash contractors. Dial exact Sodium Hypochlorite (SH %) dilutions and build Good/Better/Best driveway, roof, and siding quotes offline in seconds.

## Key Capabilities
- **Dual-Ring Proportioner Valve Dial (`0–5`):** Interactive Compose Canvas dial with haptic detents simulating SH, Water, and Surfactant metering valves, batch tank recipes, and downstream injector draw ratios (`10:1`, `15:1`, `20:1`).
- **Surface Safety Presets:** Calibrated SH% guardrails and chemical gallon usage for Vinyl Siding, Stucco/EIFS, Asphalt Shingle Roofs, Concrete, Wood Decks, and Brick Masonry.
- **Surface Bid Card Stack:** Area & linear foot estimator with roof/story pitch multipliers (`1.00x`–`1.55x`), gross margin telemetry, Good/Better/Best packages, and SMS / CSV / Pro PDF quote sharing.
- **Jetpack Glance Home Screen Widget:** Pin your active proportioner or downstream rig preset right to your truck-mount tablet or phone home screen.
- **AI Stain & Substrate Safety Advisor (Pro):** Uses Android Photo Picker + Firebase AI Logic (`gemini-2.5-flash`) with offline heuristic preview to classify organic vs. inorganic rust/efflorescence stains and flag delicate substrates.
- **Optional Crew Cloud Sync (Pro):** Google Credential Manager + multi-tenant Firebase Auth (`soft-mix-utlrt`) and named Cloud Firestore (`soft-mix`) sync across estimator phones and rig tablets.

## Offline-First & Privacy
- Core calculators, Room database, and exports work 100% offline with zero forced login and zero ads.
- Zero sensitive runtime permissions (Photo Picker only when voluntarily picking a property photo).
- See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for full details.

## Build
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
