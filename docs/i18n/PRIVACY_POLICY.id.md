# Kebijakan Privasi — SoftMix

**Tanggal Berlaku:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontak Dukungan:** maanindersinghsidhu@gmail.com  

## 1. Operasi Berbasis Lokal
SoftMix (`com.northfield.softmix`) beroperasi secara offline pada perangkat Android Anda. Seluruh preset rig proporsioner, estimasi penawaran permukaan, pengaturan biaya kimia, dan riwayat penawaran disimpan secara lokal dalam database Room SQLite on-device dan preferensi Jetpack DataStore.

## 2. Izin
SoftMix meminta **nol izin runtime sensitif** (tanpa kamera, lokasi, kontak, atau penyimpanan). Saat Anda memilih untuk menganalisis foto noda properti, SoftMix menggunakan Pemilih Foto Android sistem, yang memberikan akses satu kali khusus untuk gambar tunggal yang Anda pilih.

## 3. Sinkronisasi Cloud & Fitur AI Opsional (Pro)
- **Masuk Google & Sinkronisasi Cloud:** Masuk melalui Google Credential Manager bersifat opsional. Jika diaktifkan, data Anda disimpan di Cloud Firestore (`soft-mix` pada proyek `fleet-03-maani`, tenant `soft-mix-utlrt`) yang hanya dapat diakses oleh UID Anda.
- **Logika AI Firebase:** Saat Anda mengirim foto properti untuk inspeksi noda secara online, gambar dikirim melalui TLS ke Google Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengembalikan rekomendasi keselamatan substrat dan SH%.
- **Penagihan Google Play:** Langganan dan pembukaan kunci seumur hidup diproses secara eksklusif oleh Google Play Billing.

## 4. Penghapusan & Ekspor Data
Anda dapat mengekspor data sebagai CSV atau JSON kapan saja dari Aplikasi, menghapus catatan individual secara lokal, atau meminta penghapusan akun cloud lengkap dengan mengirim email ke `maanindersinghsidhu@gmail.com`.
