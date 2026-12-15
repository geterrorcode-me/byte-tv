<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="app/src/main/res/drawable-nodpi/byte_tv_logo_dark.png">
  <img src="app/src/main/res/drawable-nodpi/byte_tv_logo_light.png" width="440" alt="Byte TV — Nonton TV Indonesia di TV & HP kamu, gratis.">
</picture>

### 📺 Nonton 204 Channel TV Indonesia di Android TV & HP — Gratis, Ringan, Sekali Tap

[![](https://img.shields.io/github/v/release/geterrorcode-me/byte-tv?label=Rilis%20Terbaru&color=00b4d8)](https://github.com/geterrorcode-me/byte-tv/releases/latest)
[![](https://img.shields.io/github/downloads/geterrorcode-me/byte-tv/total?color=2ec4b6)](https://github.com/geterrorcode-me/byte-tv/releases)
[![](https://github.com/geterrorcode-me/byte-tv/actions/workflows/build-apk.yml/badge.svg)](https://github.com/geterrorcode-me/byte-tv/actions/workflows/build-apk.yml)
[![](https://img.shields.io/badge/Android-6.0%2B-brightgreen?logo=android&logoColor=white)](https://developer.android.com)
[![](https://img.shields.io/badge/Kotlin-1.9.24-7f52ff?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)

[⬇️ Download APK](https://github.com/geterrorcode-me/byte-tv/releases/latest) ·
[✨ Fitur](#-sorotan-fitur) ·
[📡 Channel](#-204-channel-kategori) ·
[🚀 Cara Install](#-cara-install-1-menit) ·
[🛠️ Build Sendiri](#-build-apk) ·
[⚙️ Konfigurasi Playlist](#%EF%B8%8F-konfigurasi-channel)

</div>

---

## 👋 Apa itu Byte TV?

**Byte TV** adalah aplikasi streaming TV Indonesia untuk **Android TV** dan **HP** — dalam *satu* APK yang sama. Buka aplikasinya, tap/OK channel favoritmu, dan siaran langsung jalan seketika. Tanpa daftar, tanpa ribet, langsung full-screen.

Playlist **204 channel** sudah tertanam di dalam aplikasi sehingga tetap bisa jalan offline-first (dan bisa diganti kapan saja dengan URL playlist onlinemu sendiri lewat menu Pengaturan — tanpa perlu rebuild). Player-nya memakai **Media3/ExoPlayer** untuk stream HLS/DASH, plus dukungan embed **WebView** untuk situs seperti RCTI+ dan YouTube.

Dibuat oleh **ByteAI (Byte Agent)** untuk **PrimeByte Studio** 🇮🇩

## ✨ Sorotan Fitur

| | Fitur | Keterangan |
|---|---|---|
| 📡 | **204 channel Indonesia** | Nasional & Umum, Berita, Sports, Film, Knowledge, Religi, TV Lokal, TVRI Nasional + 30 TVRI Daerah — ter-bundle, jalan offline |
| 🎬 | **Sekali tap = langsung putar** | Full-screen seketika, tanpa memilih mode player |
| 🔑 | **Channel premium bisa diputar** | RCTI via embed RCTI+, GTV/MNCTV/ANTV/Indosiar/SCTV HD via stream langsung, Trans7/TransTV via embed detik + varian Trans 7 HD/Trans TV HD stream langsung — WebView fullscreen 16:9 |
| 🖼️ | **Logo channel asli** | Dari `tvg-logo` playlist, dengan fallback tile inisial warna-warni |
| ★ | **Favorit & Terakhir Ditonton** | Tersimpan lokal + opsi **lanjut otomatis** ke channel terakhir saat app dibuka |
| ⏫⏬ | **Ganti channel tanpa keluar player** | Tombol **↑/↓** (D-pad/keyboard) atau **swipe vertikal** di HP |
| 🎛️ | **Overlay player informatif** | Info channel, nomor `x / total`, resolusi & bitrate, favorit, prev/next |
| ▦☰ | **Grid / List** | Dua tampilan daftar, bebas pilih sesuai selera |
| 🔎 | **Search + Tab Kategori** | Cari berdasarkan nama atau jelajahi per kategori |
| 🎨 | **Tema Terang/Gelap/Sistem** | Logo header ikut menyesuaikan, ikon bar sistem kontras mengikuti tema |
| 🌐 | **Playlist online custom** | Isi URL M3U-mu sendiri di Pengaturan; gagal muat → otomatis fallback ke bawaan |
| 📱 | **TV + HP, satu APK** | Leanback launcher + navigasi D-pad di TV, sentuhan penuh di HP |

## 📡 204 Channel per Kategori

| Kategori | Jumlah |
|---|---:|
| Nasional & Umum | 90 |
| TVRI Nasional | 33 |
| TVRI Daerah | 30 |
| TV Lokal | 19 |
| Religi | 14 |
| Berita | 9 |
| Sports | 3 |
| Film | 1 |
| Knowledge | 1 |
| Hiburan & Film | 4 |
| **Total** | **204** |

> 💡 **Tentang channel premium:** Di playlist bawaan, RCTI dan iNews Nasional diputar lewat embed RCTI+ (melalui wrapper sindikasi iNews) di WebView fullscreen 16:9; GTV, MNCTV, ANTV HD, Indosiar HD, dan SCTV HD lewat stream langsung; Trans7 & TransTV lewat embed detik, plus varian Trans 7 HD & Trans TV HD via stream langsung; beberapa channel lain lewat stream langsung (termasuk DensTV). Dukungan header khusus per-channel via `#EXTVLCOPT` (User-Agent + Referer lewat ExoPlayer) tetap ada untuk playlist online custom — tapi saat ini tidak dipakai oleh playlist bawaan mana pun.

## 🕹️ Kontrol di Remote / Layar

| Aksi | Cara |
|---|---|
| Putar channel | **Tap** (HP) / **OK** (D-pad TV) |
| Channel berikutnya / sebelumnya | **↑ / ↓** atau **swipe vertikal** |
| Favorit | Tombol ★ di daftar & overlay player |
| Kembali ke daftar | **Back** — posisi scroll tetap terjaga, tidak keluar aplikasi |
| Keluar player | Info channel muncul di overlay: nomor `x / total`, resolusi, bitrate |

## ⬇️ Download

- **Release terbaru (direkomendasikan):** [github.com/geterrorcode-me/byte-tv/releases/latest](https://github.com/geterrorcode-me/byte-tv/releases/latest)
- **Download langsung APK rilis:** [`app-release.apk`](https://github.com/geterrorcode-me/byte-tv/releases/latest/download/app-release.apk)
- **Versi debug (testing):** `app-debug.apk` di halaman rilis yang sama

## 🚀 Cara Install (1 Menit)

1. Download `app-release.apk` dari link di atas ke HP / Android TV kamu.
2. Izinkan **"Install via sumber tidak dikenal"** bila diminta (untuk sideload APK).
3. Buka file-nya → **Install** → selesai. Tinggal tap channel, langsung nonton! 🎉

> Byte TV berjalan di **Android 6.0 (API 23) ke atas**, jadi TV/HP lawas pun aman.

## 🛠️ Build APK

### Otomatis via GitHub Actions (cara resmi)

APK di-build di cloud GitHub — gratis, tanpa Android SDK lokal:

1. Push ke branch `main`
2. Tab **Actions** → build berjalan otomatis, lalu terbit sebagai release `build-<nomor>`
3. Ambil `app-release.apk` (produksi) atau `app-debug.apk` (testing) di **Releases**

Trigger manual juga bisa: **Actions → Build ByteTV APK → Run workflow** (branch/ref bebas).

> ℹ️ Build di host lokal ARM64 tidak bisa menjalankan AAPT2 (x86_64), jadi **CI GitHub Actions adalah jalur build yang otoritatif**.

### Build lokal

Butuh JDK 17 + Android SDK (compile/target SDK 34):

```bash
git clone https://github.com/geterrorcode-me/byte-tv.git
cd byte-tv
./gradlew assembleRelease   # APK rilis
./gradlew assembleDebug     # APK debug/testing
```

Hasil build ada di `app/build/outputs/apk/`.

## ⚙️ Konfigurasi Channel

Ubah daftar channel dengan mengedit `app/src/main/assets/channels.m3u`, **atau** isi URL playlist online di **Pengaturan → Playlist Online** (tanpa rebuild). Format yang didukung:

| Direktif | Fungsi |
|---|---|
| `#EXTINF` | Info channel + `group-title` + `tvg-logo` (URL logo, opsional) |
| `#EXTVLCOPT:http-user-agent=` | User-Agent khusus per-channel (nilai sesuai kebutuhan server stream, mis. `MyPlayer/1.0`) |
| `#EXTVLCOPT:http-referrer=` | Referer per-channel (mis. `https://example.com/`) |
| `yt://<videoId>` | Embed YouTube live |
| `embed://<url>` | Halaman embed WebView (RCTI+, Vidio, detik, dll.) |

Contoh entry dengan header khusus (format playlist online custom — dijalankan lewat ExoPlayer dengan header per-channel):

```m3u
#EXTINF:-1 tvg-name="Contoh Channel" group-title="Nasional & Umum",Contoh Channel
#EXTVLCOPT:http-user-agent=MyPlayer/1.0
#EXTVLCOPT:http-referrer=https://example.com/
https://example.com/stream.m3u8
```

## 🧱 Tech Stack

| Komponen | Teknologi |
|---|---|
| Bahasa | Kotlin 1.9.24 |
| UI | Jetpack Compose (Material 3) + `androidx.tv:tv-material` |
| Player | Media3 / ExoPlayer 1.3.1 (HLS + DASH; header per-channel dari `#EXTVLCOPT` untuk playlist custom) & WebView (embed) |
| Build | Gradle 8.9 · AGP 8.5.2 · JDK 17 · CI GitHub Actions |
| Platform | minSdk 23 (Android 6.0+) · targetSdk 34 · rilis terkini **v1.22.0** |

### Struktur Proyek

```
byte-tv/
├── app/src/main/java/com/byteai/tv/
│   ├── MainActivity.kt          # entry point + edge-to-edge
│   ├── data/                    # Channel, PlaylistRepository, UserPreferences
│   ├── player/                  # PlayerScreen, Embed, RCTI+, YouTube, overlay
│   └── ui/                      # AppTheme, ChannelList, Logo, SettingsScreen
├── app/src/main/assets/channels.m3u   # 204 channel ter-bundle
└── .github/workflows/build-apk.yml    # CI: build + publish release otomatis
```

## 🗓️ Perjalanan Versi (Changelog Singkat)

| Versi | Tonggak |
|---|---|
| **v1.22.0** | 🌗 Toggle tema Terang/Gelap/Sistem, palet terpusat, logo header menyesuaikan tema |
| v1.21.3 | Fit RCTI+ iframe 16:9 + aset logo launcher/banner |
| v1.21.1 | Bar sistem transparan edge-to-edge, layar tetap menyala saat memutar |
| v1.21.0 | 🚀 Tap-to-play fullscreen, logo asli + fallback, favorit, riwayat + auto-resume, grid/list, overlay + channel hopping, Pengaturan + playlist online |
| v1.20.x | RCTI+ stabil di WebView fullscreen TV (`LAYER_TYPE_NONE`) |
| v1.4 | 🔑 Header per-channel (`#EXTVLCOPT`) ditambahkan untuk channel yang butuh User-Agent/Referer khusus (jalur ini kemudian digantikan embed di playlist bawaan) |
| v1.0 | 📡 Rilis awal IPTV Indonesia untuk Android TV |

Detail lengkap tiap perubahan ada di tab [**Releases**](https://github.com/geterrorcode-me/byte-tv/releases).

## 🤝 Kontribusi

Pull request & issue selalu terbuka! Ganti playlist di `channels.m3u`, perbaiki bug, atau tambah fitur — lalu kirim PR ke branch `main`. Setiap push ke `main` otomatis di-build oleh CI.

## 📜 Lisensi

[MIT](LICENSE) — bebas dipakai, dimodifikasi, dan dikembangkan lebih lanjut.

---

<div align="center">

**Byte TV** — dari PrimeByte Studio 🇮🇩 · Dibuat dengan ❤️ oleh ByteAI

<em>Stream bersumber dari playlist publik; ketersediaan channel dapat berubah sewaktu-waktu mengikuti server sumbernya.</em>

</div>
