# KasKu — Scaffold Android (Kotlin + Room)

Sumber awal versi Android dari prototipe web. Tujuan tahap ini: data layer
identik dengan skema `.db` aplikasi lama, layar inti terbentuk, dan jalur
cadangan/impor lama tersambung. **Belum dikompilasi di VM ini** (tidak ada
Android SDK/Gradle); buka folder ini di Android Studio (Giraffe/Hedgehog) lalu
sinkronisasi Gradle.

## Buka di Android Studio

1. `File → Open` → pilih folder `android/`.
2. Biarkan Gradle sync (wrapper akan dibuat otomatis; `compileSdk 34`, minSdk 23).
3. `Run ▶` pada emulator/HP. Aplikasi mulai dengan basis data kosong.
4. Layar **Cadangan** → *Restore .db dari aplikasi lama* → pilih
   `Bukukas 28-Des-2026.db`; hasil diharapkan 3 akun, 43 transaksi, 1 di sampah.

## Struktur

```
app/src/main/java/id/kasku/app/
├─ KaskuApp.kt                     # holder AppDatabase
├─ data/local/
│  ├─ AppDatabase.kt                # Room version 1
│  ├─ entity/AccountEntity.kt       # tabel accounts
│  ├─ entity/CashTransactionEntity.kt # tabel cashTransaction
│  └─ dao/{AccountDao,TransactionDao}.kt
├─ data/repository/LedgerRepository.kt  # agregasi, periode, simpan entri
├─ data/backup/
│  ├─ BackupManager.kt              # salin berkas Room (= Backup Data .db)
│  ├─ ZipBackup.kt                   # cadangan ZIP: db/ + images/; restore ZIP
│  ├─ AttachmentStore.kt             # salin foto ke filesDir/kasku-images
│  ├─ OriginalDbImporter.kt          # baca .db lama (SQLite framework) → Room
│  └─ CsvExporter.kt                 # CSV pembuka Excel
├─ util/{Money,Dates}.kt
└─ ui/
   ├─ MainActivity.kt + MainScreen.kt     # navigasi 3 tab
   ├─ ledger/{LedgerViewModel,LedgerScreen}.kt
   └─ backup/{BackupViewModel,BackupScreen}.kt
```

## Pemetaan web ↔ Android

| Web `kasku_db_v1` | Room |
| --- | --- |
| `accounts[]` `{id,name,openingBalance}` | `accounts(_id,name)`; saldo awal dihitung dari entri `Opening Balance` |
| `txns[]` `type(in/out)` | `cashTransaction.transactionType` 1/2 |
| `txns.amount` (Rupiah bulat) | `cash_in` / `cash_out` (REAL); lihat catatan mata uang di bawah |
| `txns.note` | `notes` |
| `txns.category` | `description` |
| `txns.accountId` | `accounts` (nama akun) |
| `txns.date/time` | `date` epoch milidetik |
| `trash[]` | `cashTransaction.isDeleted = 1`, `deletedDate` |
| lampiran `attachmentName` | `bill` berisi relatif path `images/…` untuk foto lokal; URI `content://` lama dibawa sebagai teks |

## Yang sudah disediakan vs masih tahap berikut

- Sudah: entitas & DAO, repository agregasi, periode Semua/Harian/Mingguan/Bulanan/Tahunan,
  simpan masuk/keluar, hapus→sampah, pulihkan, salin `.db`, impor `.db` lama, ekspor CSV,
  **cadangan ZIP (.db + seluruh foto)** dan **restore ZIP**, pemilih foto galeri yang
  byte-nya disimpan ke `filesDir/kasku-images`.
- Berikutnya: layar Ringkasan penuh, transfer berpasangan, pencarian/urutkan/rentang,
  PDF (Print/WebView), ekspor **.xls** (Apache POI atau workbook HTML), pengaturan
  lengkap, PIN/biometrik, Google Drive, kamera langsung (`takePicture`), multi-foto per
  entri (`bill2/bill3`), serta migrasi saldo awal.

## Risiko data yang dicatat

1. Uang masih REAL seperti aplikasi lama; migrasikan ke satuan kecil (sen/cents)
   bila mata uang desimal dipakai.
2. Tidak ada FK `accounts.accounts` demi kompatibilitas berkas `.db` lama; jaga
   konsistensi nama di repository.
3. Impor memakai `INSERT IGNORE` berdasar `id` asli; impor ulang tidak menduplikat.
4. Berkas `.db` lama hanya menyimpan URI `content://`; foto asli tidak ikut. Cadangan
   ZIP versi ini menyertakan folder `images/` agar foto ikut; URI lama dari impor `.db`
   tetap ditandai sebagai teks karena berkasnya tidak tersedia di perangkat ini.
