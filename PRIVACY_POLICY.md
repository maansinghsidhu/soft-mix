# Privacy Policy — SoftMix

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Support Contact:** maanindersinghsidhu@gmail.com  
**Online Policy URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#soft-mix

## 1. Local-First Operation
SoftMix (`com.northfield.softmix`) is designed to operate offline on your Android device. All proportioner rig presets, surface bid estimates, chemical pricing settings, and quote histories are stored locally in an on-device Room SQLite database and Jetpack DataStore preferences.

## 2. Permissions
SoftMix requests **zero sensitive runtime permissions** (no camera, location, contacts, or storage permissions). When you choose to analyze a property stain photo, SoftMix uses the system Android Photo Picker, granting temporary one-time access solely to the single image you select.

## 3. Optional Cloud Sync & AI Features (Pro)
- **Google Sign-In & Cloud Sync:** Signing in via Google Credential Manager is strictly optional. If you enable Cloud Sync, your rig presets, wash quotes, preferences, and AI advisories are stored in an owner-scoped Cloud Firestore database (`soft-mix` on project `fleet-03-maani`, tenant `soft-mix-utlrt`) accessible only to your authenticated user ID (`uid`).
- **Firebase AI Logic:** When you submit a selected property photo for stain inspection while online, the image is sent over TLS to Google Firebase AI Logic (`gemini-2.5-flash`) solely to return substrate safety and SH% recommendations.
- **Google Play Billing:** Subscriptions (`softmix_pro_monthly`, `softmix_pro_yearly`) and lifetime unlocks (`softmix_pro_lifetime`) are processed exclusively by Google Play Billing; Northfield Software LTD never receives or stores your payment card details.

## 4. Data Deletion & Export
You can export your data as CSV or JSON anytime from the Bid Stack or Rig Garage, delete individual records locally, or request complete cloud account/data deletion by emailing `maanindersinghsidhu@gmail.com`.
