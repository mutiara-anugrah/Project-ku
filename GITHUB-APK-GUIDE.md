# Panduan pemula: membuat APK lewat GitHub (tanpa Android Studio)

Tujuan: mengubah sumber di folder ini menjadi `app-debug.apk` yang bisa langsung
dipasang di HP, hanya dengan akun GitHub gratis. Tidak perlu menginstal SDK atau
Android Studio di laptop — proses kompilasi berjalan di server GitHub.

## Yang disiapkan

- Akun gratis di <https://github.com/signup>.
- Berkas scaffold: `kasku-android-scaffold.zip`; **ekstrak dulu** di komputer.
- Laptop/PC hanya untuk unggah file (bisa lewat browser, tanpa mengetik perintah).
- HP Android (minimal Android 6 / API 23) untuk memasang APK.

## Struktur yang benar setelah diunggah (penting)

Repo berisi **isi folder `android/`**, bukan membungkusnya lagi dalam folder `android/`:

```
kasku-android/                ← root repository
├─ settings.gradle.kts        ← harus di root
├─ build.gradle.kts
├─ gradle.properties
├─ README.md
├─ INSTALL.md
├─ .github/
│  └─ workflows/
│     └─ build-apk.yml         ← pembuat APK
└─ app/
   ├─ build.gradle.kts
   ├─ proguard-rules.pro
   └─ src/main/...
```

Kalau `settings.gradle.kts` ada di dalam `app/` atau di subfolder lain, build akan gagal.

## Langkah 1 — Buat repository

1. Buka <https://github.com>, login.
2. Tanda **+** di kanan atas → **New repository**.
3. Isi:
   - Repository name: `kasku-android`
   - Visibility: **Public** (boleh Private juga; artifact tetap bisa diunduh pemilik).
   - Jangan centang "Add a README file".
4. Klik **Create repository**.

## Langkah 2 — Unggah sumber (cara klik di browser)

1. Di halaman repo baru, klik tautan **uploading an existing file** (di bawah teks
   "...or push an existing repository").
2. Buka folder hasil ekstrak zip di komputer. Masuk ke dalam folder `android/`.
3. **Pilih semua isi** (file `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`,
   folder `app`, folder `.github`, README, INSTALL) lalu seret ke halaman unggah GitHub.
   Jangan menyeret folder `android`-nya sebagai satu lapis folder.
4. Tunggu semua selesai terunggah (status hijau/ada nama file).
5. Kolom komentar boleh dibiarkan apa adanya, lalu klik **Commit changes**.

### Alternatif (perintah Git, bila terbiasa)

```bash
cd android
git init
git add .
git commit -m "Scaffold KasKu untuk build APK"
git branch -M main
git remote add origin https://github.com/USERNAME/kasku-android.git
git push -u origin main
```

## Langkah 3 — Jalankan pembuatan APK

Workflow otomatis berjalan setiap push ke `main`/`master`, atau bisa dijalankan manual:

1. Buka tab **Actions** di repo.
2. Klik workflow **Build debug APK** di daftar kiri.
3. Jika muncul tombol **Run workflow** → klik → cabang `main` → **Run workflow**.
4. Baris pekerjaan berwarna kuning/ oranye saat berjalan; tunggu sampai hijau
   (umumnya 3–10 menit; pertama kali lebih lama karena mengunduh dependensi).

> Jika tab Actions kosong/menolak: **Settings → Actions → General → Allow all
> actions and reusable workflows** → Save, lalu ulangi Langkah 3.

## Langkah 4 — Unduh APK

1. Klik nama hasil run yang hijau.
2. Di panel kanan bawah, bagian **Artifacts** → klik **kasku-debug-apk**.
   Browser mengunduh sebuah zip.
3. Ekstrak zip tersebut; hasilnya `app-debug.apk`.
4. Cara paling praktis: lakukan Langkah 3–4 langsung dari browser HP (akun GitHub
   yang sama), lalu unduh artifact dan buka. Atau kirim file APK ke HP lewat
   WhatsApp/Telegram/Tersimpan sendiri, Google Drive, atau kabel USB.

## Langkah 5 — Pasang di HP Android

1. Salin `app-debug.apk` ke penyimpanan HP, lalu ketuk filenya.
2. Jika muncul peringatan *“Install from unknown sources not allowed”*:
   - Android modern: setuju/izinkan melalui pengaturan aplikasi yang dipakai
     (Chrome, Files, pengelola file), lalu kembali dan tekan **Install**.
   - Beberapa merek minta izin tambahan di **Keamanan / Akses khusus**.
3. Setelah terpasang, buka aplikasi **KasKu**.

## Langkah 6 — Isi data seperti aplikasi lama

1. Buka layar **Cadangan**.
2. **Restore .db dari aplikasi lama** → pilih `Bukukas 28-Des-2026.db`;
   hasil harapan: 3 akun, 43 transaksi, 1 entri di Sampah.
3. Pada entri, ketuk **📎 Lampirkan foto struk** dan izinkan akses galeri.
4. **Cadang ZIP (.db + foto)** sebelum ganti HP; di perangkat baru pakai **Pulihkan ZIP**.

## Jika build merah (X)

1. Klik run yang merah → klik job di daftar kiri → baca baris merah di log.
2. Penyebab tersering:
   - File tidak berada di root (struktur pada awal dokumen salah).
   - Folder `.github/workflows` tidak ikut terunggah (workflow tidak muncul).
   - Koneksi saat unggah terputus sehingga file kosong/parsial.
3. Perbaiki struktur, commit ulang; workflow berjalan otomatis, lalu **Run workflow** lagi.
4. Tidak perlu menginstal SDK di laptop; semua kegagalan kompilasi terbaca di log Actions.

## Batasan yang perlu diketahui

- Ini **debug APK** untuk uji coba; belum ditandatangani untuk Google Play.
- MinSdk 23 → Android 6.0 ke atas; targetSdk 34.
- Artifact Actions disimpan terbatas (umumnya 90 hari); unduh segera setelah hijau.
- Versi rilis publik nanti memerlukan keystore dan konfigurasi signing pada tahap berikutnya.
