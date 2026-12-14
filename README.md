# Byte TV 📺

Aplikasi **Android TV + HP** untuk nonton TV online streaming Indonesia gratis.
Dibuat oleh **ByteAI** (Byte Agent) untuk PrimeByte Studio.

## ✨ Fitur
- 📡 **202 channel TV Indonesia** (nasional, berita, religi, TV lokal, TVRI nasional + daerah) — playlist bawaan di-bundle, jalan offline
- 🔎 **Search** — cari channel by nama atau kategori
- 📂 **Tab kategori** — dikelompokin per kategori + jumlah channel; ada juga tab **★ Favorit** dan **Terakhir Ditonton**
- 🎬 **Player HLS** (Media3 / ExoPlayer) full-screen **langsung** — sekali tap/OK, putar sekarang juga (tanpa milih mode)
- 🖼️ **Logo channel** dari `tvg-logo` playlist (fallback tile inisial warna-warni kalau tidak ada/gagal)
- ★ **Favorit** tersimpan lokal (tombol bintang di daftar & di overlay player)
- 🕒 **Terakhir ditonton** tersimpan otomatis + opsi **lanjut otomatis** (buka channel terakhir saat app dibuka)
- ▦ **Grid / ☰ List** — ganti tampilan daftar sesuai selera
- 🎛️ **Overlay player** — info channel, nomor `x / total`, resolusi & bitrate (player native), tombol favorit + prev/next
- ⏫⏬ **Ganti channel tanpa keluar player** — tombol **↑/↓** (D-pad/keyboard) atau **swipe vertikal** di HP
- ⚙️ **Pengaturan** — warna aksen (5 pilihan), mode tampilan awal, lanjut otomatis, **URL playlist online** custom, hapus favorit & riwayat
- 🔑 **Dukungan channel premium** — baca header `#EXTVLCOPT` (User-Agent + Referer) untuk channel yang butuh header khusus (RCTI, MNCTV, GTV, ANTV, Trans7, TransTV)
- 📱 **Android TV** (leanback launcher + D-pad) & **HP** (touch) dalam satu APK
- 🎨 UI dark mode (navy `#121326` + cyan, warna aksen bisa diganti), ringan, minim dependensi
- ⚡ **Offline-first** — playlist online custom (kalau diisi) gagal → otomatis fallback ke playlist bawaan
- ⬅️ Tombol Back balik ke daftar channel (bukan keluar app) saat streaming; posisi scroll tetap terjaga

## 📦 Build APK (GitHub Actions)
APK di-build otomatis di GitHub (gratis, cloud) — tanpa perlu Android SDK di mesin lokal.

1. Push ke branch `main`
2. Buka tab **Actions** → build jalan otomatis
3. Hasil: `app-release.apk` (rilis/produksi) + `app-debug.apk` (testing) di **Releases**

Atau trigger manual: **Actions → Build ByteTV APK → Run workflow** (bisa pilih branch/ref apa pun).

## 📥 Download
- **Release (rekomendasi):** https://github.com/geterrorcode-me/byte-tv/releases/latest
- **Langsung (build terbaru):** `app-release.apk`

## ⚙️ Konfigurasi Channel
Edit `app/src/main/assets/channels.m3u` untuk mengubah daftar channel, **atau** isi URL playlist online di **Pengaturan → Playlist Online** (tanpa perlu rebuild). Format mendukung:
- `#EXTINF` — info channel + `group-title` + `tvg-logo` (URL logo, opsional)
- `#EXTVLCOPT:http-user-agent=` — UA khusus (mis. `NSPlayer`, `DENSGO`, `TVRIKLIK`)
- `#EXTVLCOPT:http-referrer=` — Referer (mis. `https://www.rctiplus.com/`)
- URL `yt://<videoId>` — embed YouTube; URL `embed://<url>` — halaman embed WebView (mis. RCTI+, Vidio, detik)

Contoh channel premium:
```
#EXTINF:-1 tvg-name="RCTI" group-title="Nasional & Umum",RCTI
#EXTVLCOPT:http-user-agent=NSPlayer/12.00.9651.000
#EXTVLCOPT:http-referrer=https://www.rctiplus.com/
https://liveplus.rctiplus.id/RTMP-IN.m3u8
```

## 🛠️ Tech Stack
- Kotlin 1.9.24 + Jetpack Compose (Material3)
- Media3 / ExoPlayer (HLS + DASH, per-channel HTTP headers) & WebView (embed/RCTI+/YouTube)
- Gradle 8.9 + AGP 8.5.2, JDK 17
- minSdk 23 (Android 6.0+), targetSdk 34
- versionName 1.21.0 (versionCode 34)

## 📜 Lisensi
MIT — bebas dipakai & dimodifikasi.