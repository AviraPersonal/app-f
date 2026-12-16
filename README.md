# iPLAY Y-OS KTV Remote Control (Android APK Project)

Proyek Android WebView siap compile yang membungkus antarmuka remote control **iPLAY Y-OS** (`app/src/main/assets/index.html`) dengan izin penuh akses jaringan lokal LAN (`usesCleartextTraffic=true`, `MIXED_CONTENT_ALWAYS_ALLOW`) dan akses kamera untuk **Scan QR Code**.

## Cara Compile Menjadi File `.apk` (Otomatis via GitHub Actions)
1. Buat repository baru di GitHub (Public atau Private).
2. Upload seluruh isi folder proyek ini ke repository tersebut.
3. Buka tab **Actions** -> pilih workflow **Build Android APK** -> klik **Run workflow** (atau otomatis berjalan saat upload/push).
4. Tunggu ±2 menit hingga selesai, lalu unduh file **`iPLAY-YOS-KTV-Remote-APK`** di bagian **Artifacts** di halaman workflow tersebut.

## Cara Compile via Android Studio (Lokal)
1. Buka folder proyek ini di **Android Studio**.
2. Tunggu Gradle sync selesai, lalu pilih menu **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**.
3. File `app-debug.apk` siap diinstal langsung ke HP Android maupun tablet kontrol ruangan KTV.
