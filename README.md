# Kerajaan Nusantara

Game simulasi strategi kerajaan 2D untuk Android, dibuat dengan Java dan Android Canvas.

## Build uji Android

<badge>Debug APK</badge>

- Status build: **berhasil**
- Workflow: [Android APK](https://github.com/dzullzulianty-eng/XBx16-Stage5./actions)
- Package: `com.kerajaan.game`
- Versi: `1.0` (versionCode 1)
- Minimum Android: **8.0 (API 26)**
- Target SDK: 34
- Orientasi permainan: landscape
- Mode: offline

Build uji ini mempertahankan sistem permainan dari sumber Java: peta enam wilayah, simulasi pangan/emas/kayu, penduduk, pajak, pembangunan, AI musuh, dan pertempuran.

## Mengunduh dan memasang

1. Buka [hasil build yang berhasil](https://github.com/dzullzulianty-eng/XBx16-Stage5./actions/runs/51940616621).
2. Gulir ke bagian **Artifacts**.
3. Unduh `KerajaanNusantara-debug-apk`.
4. Ekstrak ZIP artifact, lalu buka `app-debug.apk` di HP Android.
5. Bila muncul peringatan, izinkan pemasangan aplikasi dari sumber yang sedang digunakan.

APK ini adalah build debug untuk pengujian, bukan rilis Play Store. Artifact GitHub tersimpan sampai 25 Januari 2027.

## Build ulang

Setiap push ke branch `main` akan menjalankan GitHub Actions. Build dapat dimulai manual melalui tab **Actions** → **Android APK** → **Run workflow**.

Untuk build lokal, gunakan JDK 17 dan Android SDK platform 34:

```bash
chmod +x ./gradlew
./gradlew --no-daemon clean assembleDebug
```

APK dibuat di `app/build/outputs/apk/debug/app-debug.apk`.

## Struktur proyek

- `app/src/main/java/com/kerajaan/game/GameView.java`: layar, input, ekonomi dan simulasi utama.
- `Terrain.java`: peta dan lingkungan.
- `Art.java`: ilustrasi bangunan dan kastil.
- `Kingdom.java`: pembangunan dan ekonomi.
- `Battle.java`: simulasi pertempuran.
- `MainActivity.java`: entry point Android.

## Catatan pengujian

Build telah berhasil dikompilasi, diverifikasi oleh Android Asset Packaging Tool, dan diunggah sebagai artifact GitHub Actions. Pengujian pemasangan pada perangkat fisik belum dilakukan; hasil instalasi dan performa tetap perlu diuji pada HP Android.
