# 🧠 Heal Space - Mental Health & Consultation Management App

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com/)
[![Java](https://img.shields.io/badge/Language-Java-orange.svg)](https://www.oracle.com/java/)
[![Retrofit2](https://img.shields.io/badge/Networking-Retrofit2-blue.svg)](https://square.github.io/retrofit/)
[![Material Design](https://img.shields.io/badge/UI-Material%20Design-757575.svg)](https://material.io/)

**Heal Space** adalah aplikasi Android berbasis mobile yang dirancang untuk mendukung manajemen layanan kesehatan mental, penjadwalan sesi konsultasi psikologi, pencatatan rekapitulasi medis, serta sistem pengelolaan invoice dan status pembayaran.

Aplikasi ini memberikan pengalaman yang responsif, terstruktur, dan aman bagi pengguna dalam mengelola seluruh alur operasional konsultasi psikologi.

---

## 📱 Tampilan Aplikasi (App Screenshots)

| Splash Screen | Welcome / Landing | Halaman Login | Dashboard Admin |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/splash.png" width="180" alt="Splash Screen"/> | <img src="screenshots/welcome.png" width="180" alt="Landing Page"/> | <img src="screenshots/login.png" width="180" alt="Halaman Login"/> | <img src="screenshots/admin_dashboard.png" width="180" alt="Dashboard Admin"/> |

| Rekap Pasien | Form Konsultasi | Detail Invoice | Dashboard Psikolog |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/patient_list.png" width="180" alt="Rekap Pasien"/> | <img src="screenshots/consultation_form.png" width="180" alt="Form Konsultasi"/> | <img src="screenshots/invoice_detail.png" width="180" alt="Detail Invoice"/> | <img src="screenshots/psikolog_dashboard.png" width="180" alt="Dashboard Psikolog"/> |

---

## 🌟 Fitur Utama (Key Features)

### 🔐 1. Multi-Role Access Control
- **Admin**: Mengelola data pasien, data psikolog, transaksi booking konsultasi, dan penerbitan invoice.
- **Psikolog**: Dashboard khusus untuk memantau rekapitulasi data pasien serta menginput dan memperbarui catatan medis hasil sesi konsultasi.

### 👥 2. Manajemen Pasien & Psikolog
- Pencatatan profil pasien secara lengkap dengan sistem Auto-generated Patient ID.
- Fitur pencarian data pasien secara *real-time* (*Live Search Bar*).
- Pengelolaan profil dan spesialisasi profesional psikolog.

### 📅 3. Penjadwalan & Booking Konsultasi
- Pembuatan jadwal sesi konsultasi antara pasien dan psikolog.
- Perhitungan estimasi biaya layanan secara otomatis.
- Pemantauan status reservasi jadwal konsultasi.

### 📝 4. Rekapitulasi Catatan Medis
- Pencatatan keluhan pasien, diagnosis medis, dan rekomendasi terapi oleh psikolog.
- Tampilan riwayat rekapitulasi medis yang rapi dan terstruktur.

### 💳 5. Sistem Invoice & Transaksi Pembayaran
- Pembuatan invoice otomatis berdasarkan sesi booking yang dikonfirmasi.
- Pengelolaan dan pembaruan status pembayaran (Lunas / Belum Bayar).
- Ringkasan rincian tagihan yang transparan.

---

## 🛠️ Teknologi & Arsitektur (Tech Stack)

- **Platform**: Android Native
- **Bahasa Pemrograman**: Java (JDK 11)
- **Kompatibilitas**: Android 7.0 (API 24) hingga Android 14 (API 36)
- **Desain & UI**: Material Design 3 Components, ConstraintLayout, Dynamic Cards
- **Networking & Data**: Retrofit 2, RESTful API Client, Gson JSON Converter

---

## 📂 Arsitektur Modul Aplikasi

```text
com.example.healspace/
├── api/                        # Network & API Integration Layer
├── adapters/                   # RecyclerView Data Adapters
└── activities/                 # Application Screens & User Interfaces
```

---

## 📄 Lisensi & Hak Cipta

Diproduksi oleh **Glowgetters** © 2026.  
Hak Cipta Dilindungi Undang-Undang.
