# SoftMix (`com.northfield.softmix`) — Design Identity Specification

## 1. Visual Archetype & Brand Mood
- **Archetype:** **Tactile Instrument** — outdoor field-calibration hardware built for pressure-washing and soft-wash contractors working under direct midday sun with wet gloves.
- **Navigation Paradigm:** **Tactile Proportioner Dial Deck & Surface Bid Card Stack** — a high-contrast instrument deck centered on three physical-feel metering controls (SH %, Water Flow, Surfactant oz/gal) paired with a stacked surface bid card workflow for driveways, siding, roofs, and decks.
- **Anti-Slop Commitment:** Zero generic card dashboards or purple gradients. Sharp chamfered instrument panels, calibrated tick marks, tabular monospace readouts (`tnum`), and haptic detents on every dial step.

## 2. Color System (Verified >= 4.5:1 WCAG AA Contrast)
- **Light Mode (Sunlight-Readable Driveway Deck):**
  - `background`: `#F0F6FA` (Bleach-Wash Ice Mist)
  - `surface`: `#FFFFFF` · `surfaceVariant`: `#DCEBF5`
  - `onBackground` / `onSurface`: `#0B151E` (> 15.1:1 contrast) · `onSurfaceVariant`: `#2D4559` (> 8.3:1 contrast)
  - `primary`: `#0369A1` (Deep Hydro Blue; white `#FFFFFF` on `#0369A1` = 5.77:1) · `primaryContainer`: `#CBE7F9` (`onPrimaryContainer`: `#072B42`)
  - `secondary`: `#3F6212` (Field Lime Ink; white `#FFFFFF` on `#3F6212` = 7.12:1) · `secondaryContainer`: `#84CC16` (`onSecondaryContainer`: `#0B151E` = 10.2:1)
  - `brandDialCyan`: `#0284C7` (Used for large graphic gauge strokes & 3:1+ instrument rings)
  - `brandSafetyLime`: `#84CC16` (Used for active safe-zone arc fills & high-contrast dark-ink badges)
  - `error`: `#B91C1C` (`onError`: `#FFFFFF` = 6.4:1)
- **Dark Mode (Dawn/Dusk Truck-Cab Console):**
  - `background`: `#0B151E` (Deep Rig Slate)
  - `surface`: `#11202D` · `surfaceVariant`: `#1B3144`
  - `onBackground` / `onSurface`: `#F0F6FA` (> 15.1:1 contrast) · `onSurfaceVariant`: `#B8CEDE` (> 9.8:1 contrast)
  - `primary`: `#38BDF8` (`onPrimary`: `#062436` = 8.4:1) · `primaryContainer`: `#0C4A6E` (`onPrimaryContainer`: `#E0F2FE`)
  - `secondary`: `#A3E635` (`onSecondary`: `#0B151E` = 12.1:1) · `secondaryContainer`: `#365314` (`onSecondaryContainer`: `#ECFCCB`)
  - `error`: `#FCA5A5` (`onError`: `#450A0A`)
- **Material You Dynamic Color:** Off by default so the SoftMix sunlight instrument palette is unmistakable; user-toggleable in Settings.

## 3. Typography Pairing
- **Display & Outdoor Headers:** `Barlow Condensed` (`Bold`, `SemiBold`) — narrow high-x-height numerals and labels readable at arm's length on a truck tailgate.
- **Technical Readouts & Calculator Metrics:** `JetBrains Mono` (`Regular`, `Bold`) with `fontFeatureSettings = "tnum"` on ALL SH%, GPM, valve dial positions (0-5), square footage, chemical gallons, and dollar quotes.
- **Body & Controls:** `Barlow` (`Regular`, `Medium`) — clean geometric clarity up to `150%` system `fontScale`.

## 4. Signature Interactive Control & Haptics
- **Dual-Ring Proportioner Valve Dial (`ProportionerDialCanvas`):**
  - Outer calibrated arc renders SH source concentration (`10.0%`–`12.5%`) vs target output concentration (`0.5%`–`6.0%`) with safety-zone bands (Vinyl/Stucco `0.8%–1.5%`, Shingle Roof `3.0%–5.0%`, Concrete `2.0%–4.0%`) and radial tick marks.
  - Inner dual metering rings simulate SH valve position (`0–5` quarter-turn detents) and Surfactant dosing (`oz/gal`) with drag-rotation or accessible +/- steppers and `HapticFeedbackType.TextHandleMove` / `LongPress` detents.
  - Center live tabular readout animates SH%, batch tank gallons, and downstream injector draw ratio (`10:1`, `15:1`, `20:1`) in real time.

## 5. Native Android Superpower
- **Jetpack Glance Home Screen Widget (`SoftMixRigWidget`):** Displays the contractor's active proportioner / downstream rig recipe (Target SH%, SH Valve Dial `0–5`, Water/SH split, Surfactant oz, and Surface preset) directly on the truck-mount tablet or phone home screen with instant deep-link launch into the Proportioner Deck.
- **Dynamic/Static App Shortcuts (`shortcuts.xml`):** Quick-launch actions for *Mix Proportioner* and *Area Quote*.
