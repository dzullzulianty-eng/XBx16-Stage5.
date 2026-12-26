# Kerajaan Nusantara

Game strategi kerajaan 2D untuk Android, dibuat dengan Java dan Android Canvas. Repositori ini disiapkan sebagai **build uji pertama** agar permainan bisa dicoba sebelum pengembangan fitur berikutnya.

## Status proyek

- Platform: Android native
- Orientasi: landscape
- Minimum Android: 8.0 (API 26)
- Compile/target SDK: 34
- Mode: offline
- Build: APK Debug melalui GitHub Actions
- Kode gameplay dari ZIP yang diberikan dipertahankan; perubahan tahap ini hanya melengkapi kemasan proyek dan otomasi build.

## Cara mendapatkan APK

1. Buka tab **Actions** repositori ini.
2. Pilih workflow **Android APK**.
3. Buka run terbaru dan pastikan statusnya **Success**.
4. Di bagian **Artifacts**, unduh `KerajaanNusantara-debug-apk`.
5. Ekstrak ZIP artifact dan instal `app-debug.apk` di HP Android.
6. Bila diminta, izinkan pemasangan aplikasi dari sumber yang digunakan untuk membuka APK.

APK ini adalah build debug untuk pengujian, bukan rilis Play Store. Artifact disimpan selama 14 hari oleh GitHub Actions.

## Kontrol permainan

- Pilih tingkat kesulitan ketika permainan dimulai.
- Ketuk wilayah pada peta untuk melihat informasi dan tindakan.
- Geser satu jari untuk memindahkan peta.
- Cubit dua jari untuk memperbesar atau memperkecil peta.
- Gunakan tombol kecepatan dan jeda untuk mengatur waktu simulasi.
- Gunakan tindakan rekrutmen, pajak, bangunan, serta penyerangan wilayah sesuai sumber daya dan kondisi kerajaan.

## Struktur sumber

Arsip proyek Android lengkap disimpan sebagai potongan Base64 di folder `source/`. Workflow menyatukan potongan tersebut, memeriksa SHA-256 arsip, mengekstraknya, lalu menjalankan `clean assembleDebug`. Cara ini dipakai agar arsip ZIP asli bisa disimpan melalui GitHub Contents API tanpa mengubah file gameplay.

## Build lokal

Perlu JDK 17, Android SDK platform 34, Android Build Tools 34.0.0, `curl`, dan `unzip`.

Dari folder proyek Android:

```bash
chmod +x gradlew
./gradlew --no-daemon clean assembleDebug
```

APK akan dibuat di `app/build/outputs/apk/debug/app-debug.apk`.

## Catatan

- Jika build gagal, lihat log pada tab **Actions**; jangan menganggap APK siap dipasang sampai workflow berstatus **Success**.
- Simpan salinan data permainan sebelum menguji versi berikutnya.
- Tahap ini belum menambahkan peta, bangunan, atau mekanisme gameplay baru.