# Install cepat ke HP Android

Ada dua jalur. Jalur A berfungsi hari ini tanpa build; Jalur B menghasilkan aplikasi
native (APK) dari sumber di folder ini.

## A. Jalur tercepat: web prototype sebagai aplikasi di HP (tanpa build)

1. Buka tautan web KasKu di Chrome HP Android.
2. Menu **⋮** (titik tiga) → **Tambahkan ke layar utama** / *Add to Home screen*.
3. Ikon muncul seperti aplikasi; dibuka layar penuh.
4. Catatan: data tersimpan di browser HP itu (lokal), bukan akun online; gunakan menu
   Cadangan → ekspor ZIP/JSON sebelum mengganti browser/HP.

## B. APK native dari `android/`

### Opsi B1 — Tanpa Android Studio: GitHub Actions (disarankan cepat)

Panduan lengkap klik-demi-klik untuk pemula: **`GITHUB-APK-GUIDE.md`**.
Ringkas:

1. Buat repository GitHub kosong (publik/privat bebas).
2. Unggah **isi folder `android/`** sebagai root repo: `settings.gradle.kts`,
   `build.gradle.kts`, folder `app/`, dan folder `.github/` berada di root.
3. Tab **Actions** → workflow **Build debug APK** → **Run workflow** (push ke `main` juga memicu).
4. Selesai: unduh artifact `kasku-debug-apk` → ekstrak `app-debug.apk`; bisa langsung
   diunduh di HP lewat browser repo.
5. Tap `app-debug.apk` → izinkan instalasi dari sumber tidak known → **Install**.

Workflow ada di `.github/workflows/build-apk.yml`; runner memasang JDK 17 + Gradle 8.9
dan menjalankan `:app:assembleDebug`.

### Opsi B2 — Android Studio di laptop/PC

1. Install Android Studio (Hedgehog/Iguana atau lebih baru) + SDK Platform 34.
2. **Open** → pilih folder `android/`; tunggu Gradle sync selesai.
3. HP: **Pengaturan → Tentang ponsel** → ketuk *Nomor build* 7× untuk Opsi Pengembang;
   aktifkan **Debug USB**, colok kabel USB, izinkan debugging di layar HP.
4. Tekan **Run ▶**; aplikasi terpasang dan langsung terbuka.
5. Tanpa kabel: **Build → Build App Bundle(s) / APK(s) → Build APK(s)**;
   ambil `app/build/outputs/apk/debug/app-debug.apk`, kirim ke HP (WhatsApp/Google Drive/USB), lalu tap untuk instal.

### B3 — Baris perintah (jika sudah ada SDK + platform-tools)

```bash
cd android
gradle :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Setelah aplikasi terpasang

1. Layar **Cadangan**:
   - **Restore .db dari aplikasi lama** → pilih `Bukukas 28-Des-2026.db` (hasil harapan: 3 akun, 43 transaksi, 1 sampah).
   - Lampirkan foto pada entri lewat tombol **📎 Lampirkan foto struk**.
   - **Cadang ZIP (.db + foto)** untuk menyimpan data beserta gambar; ganti HP/data → **Pulihkan ZIP**.
2. Izin galeri diminta saat memilih foto pertama; izinkan agar byte tersimpan di aplikasi.

## Catatan penting

- Hasil di atas adalah **debug APK** (cocok untuk uji coba), belum ditandatangani rilis.
  Untuk distribusi publik perlu `keystore` + konfigurasi signing di tahap rilis.
- VM pembuatan sumber tidak memiliki Android SDK, jadi tidak ada APK di paket ini;
  workflow/Android Studio yang mengompilasi.
- Web prototype dan database native terpisah; migrasi web ke native dilakukan lewat
  ekspor lalu impor `.db`/ZIP, bukan berbagi `localStorage`.
