# Citrus — AgriCure

Aplikasi Android untuk **deteksi penyakit tanaman jeruk secara real-time** menggunakan kamera dan kecerdasan buatan berbasis YOLOv8 + TensorFlow Lite. Dibangun dengan Jetpack Compose, Firebase Authentication, dan arsitektur MVVM + Clean Architecture.

> Proyek Tugas Akhir — Universitas Putra Indonesia YPTK Padang

---

## Screenshot

<img width="400" alt="Home Screen" src="https://github.com/user-attachments/assets/593ce9c2-4f0c-497a-b1d3-682099fb7f2b" />
<img width="400" alt="Scan Screen" src="https://github.com/user-attachments/assets/c4f0a84e-d209-427a-abac-980dbfc7b703" />

---

## Fitur Utama

- **Scan & Deteksi Real-Time** — Arahkan kamera ke daun jeruk, AI langsung mengklasifikasikan jenis penyakit secara on-device tanpa koneksi internet
- **Akurasi Tinggi** — Model mencapai **99.5% accuracy dengan 100% recall** pada dataset pengujian
- **Riwayat Deteksi** — Histori hasil pemindaian tersimpan secara lokal menggunakan Room Database
- **Edukasi** — Artikel dan panduan penanganan penyakit tanaman jeruk
- **Autentikasi** — Login via Email/Password dan Google Sign-In menggunakan Firebase Auth
- **Profil Pengguna** — Kelola akun dan ubah kata sandi

---

## Model Machine Learning

| Atribut | Detail |
|--------|--------|
| Arsitektur | YOLOv8 (fine-tuned) |
| Format deployment | TensorFlow Lite (.tflite) |
| Inferensi | On-device (tanpa internet) |
| Accuracy | 99.5% |
| Recall | 100% |

---

## Tech Stack

| Layer | Teknologi |
|-------|-----------|
| UI | Jetpack Compose, Material 3 |
| Navigasi | Navigation Compose |
| Arsitektur | MVVM + Clean Architecture |
| DI | Dagger Hilt |
| Database Lokal | Room |
| Autentikasi | Firebase Auth (Email & Google Sign-In) |
| Jaringan | Retrofit + OkHttp |
| Machine Learning | YOLOv8 + TensorFlow Lite |
| Kamera | CameraX |
| Async | Kotlin Coroutines + Flow |

---

## Cara Menjalankan Proyek

### Prasyarat
- Android Studio Hedgehog (2023.1.1) atau lebih baru
- JDK 11
- Android SDK (minSdk 26, targetSdk 35)

### Setup Firebase

Proyek ini menggunakan Firebase. File `google-services.json` tidak disertakan karena alasan keamanan.

1. Buat proyek Firebase baru di [Firebase Console](https://console.firebase.google.com)
2. Daftarkan aplikasi Android dengan package name: `com.example.citrus`
3. Unduh `google-services.json` dan letakkan di direktori `app/`:
   ```
   Citrus/
   └── app/
       └── google-services.json
   ```
4. Aktifkan **Firebase Authentication** (Email/Password & Google Sign-In)

### Menjalankan Aplikasi
```bash
git clone https://github.com/JerryHarly/mobile_detection_app.git
cd mobile_detection_app
# Letakkan google-services.json di folder app/
# Buka di Android Studio, sync, lalu run
```

---

## Lisensi

Proyek ini dibuat untuk keperluan akademik dan portofolio pribadi.
