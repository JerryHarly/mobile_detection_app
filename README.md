# 🍋 Citrus — AgriCure

Aplikasi Android untuk **deteksi penyakit tanaman jeruk** menggunakan kamera dan kecerdasan buatan berbasis TensorFlow Lite. Dibangun dengan Jetpack Compose, Firebase Authentication, dan arsitektur MVVM + Hilt.

---

## ✨ Fitur Utama

- **Scan & Deteksi Penyakit** — Ambil foto daun jeruk menggunakan kamera, dan AI akan mengklasifikasikan jenis penyakitnya secara real-time
- **Riwayat Deteksi** — Lihat histori hasil pemindaian sebelumnya yang tersimpan di database lokal (Room)
- **Edukasi** — Artikel dan informasi seputar penyakit tanaman jeruk beserta cara penanganannya
- **Login & Register** — Autentikasi menggunakan Email/Password dan Google Sign-In via Firebase Auth
- **Profil Pengguna** — Kelola data akun dan ubah kata sandi

---

## 🛠️ Tech Stack

| Layer | Teknologi |
|-------|-----------|
| UI | Jetpack Compose, Material 3 |
| Navigasi | Navigation Compose |
| Arsitektur | MVVM + Clean Architecture |
| DI | Dagger Hilt |
| Database Lokal | Room |
| Autentikasi | Firebase Auth (Email & Google Sign-In) |
| Jaringan | Retrofit + OkHttp |
| Machine Learning | TensorFlow Lite |
| Kamera | CameraX |
| Async | Kotlin Coroutines + Flow |

---

## 🚀 Cara Menjalankan Proyek

### Prasyarat
- Android Studio Hedgehog (2023.1.1) atau lebih baru
- JDK 11
- Android SDK (minSdk 26, targetSdk 35)

### Langkah Setup Firebase

Proyek ini menggunakan Firebase. File `google-services.json` **tidak disertakan** dalam repositori ini karena alasan keamanan.

Untuk menjalankan proyek ini secara lokal:

1. Buat proyek Firebase baru di [Firebase Console](https://console.firebase.google.com)
2. Daftarkan aplikasi Android dengan package name: `com.example.citrus`
3. Unduh file `google-services.json` dari Firebase Console
4. Tempatkan file tersebut di direktori `app/`:
   ```
   Citrus/
   └── app/
       └── google-services.json  ← letakkan di sini
   ```
5. Aktifkan **Firebase Authentication** (Email/Password & Google Sign-In) di Firebase Console

### Menjalankan Aplikasi
```bash
# Clone repositori
git clone https://github.com/<username>/Citrus.git
cd Citrus

# Letakkan google-services.json Anda di folder app/
# Lalu sync & run dari Android Studio
```

---

## 📱 Screenshot

<img width="1500" height="1125" alt="Hand and iPhone 16 Pro" src="https://github.com/user-attachments/assets/593ce9c2-4f0c-497a-b1d3-682099fb7f2b" />
<img width="1500" height="1153" alt="Hand and iPhone 16 Pro (1)" src="https://github.com/user-attachments/assets/c4f0a84e-d209-427a-abac-980dbfc7b703" />



---

## 📄 Lisensi

Proyek ini dibuat untuk keperluan akademik dan portofolio.
