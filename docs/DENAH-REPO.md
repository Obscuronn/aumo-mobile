# Denah Repo

## Tingkat Atas

```
aumo-mobile/
├── .github/workflows/    CI, cek panjang berkas, build rilis
├── app/
│   ├── build.gradle.kts  Konfigurasi modul dan dependensi
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/aumomobile/app/   Kode Kotlin
│       └── res/          Font, ikon, gambar, tema, XML
├── docs/                 Dokumentasi
├── gradle/wrapper/       Gradle Wrapper
├── build.gradle.kts      Versi plugin
├── settings.gradle.kts
└── README.md
```

## Kode Kotlin

Lokasi: `app/src/main/java/com/aumomobile/app/`. Total 185 berkas `.kt`.

| Folder | Berkas | Fungsi |
| --- | ---: | --- |
| `auth/` | 11 | Login dan biometrik |
| `coa/` | 10 | Chart of Accounts |
| `core/` | 3 | `Application`, format mata uang, `SyncManager` (belum diimplementasikan) |
| `crashlog/` | 5 | Pencatatan dan tampilan log crash |
| `dashboard/` | 7 | Ringkasan keuangan di Home |
| `data/` | 1 | Status koneksi backend (heartbeat) |
| `home/` | 6 | Halaman Home dan floating toolbar |
| `journalentry/` | 28 | Input jurnal General, Adjusting, Correcting |
| `logout/` | 1 | Logout |
| `network/` | 9 | Klien API, sesi, 401, cold start |
| `periods/` | 18 | Periode akuntansi |
| `reports/` | 49 | Laporan (lihat rincian) |
| `settings/` | 4 | Pengaturan |
| `splash/` | 2 | Layar pembuka dan pemulihan sesi |
| `ui/` | 10 | Komponen bersama, ikon, tema |
| `update/` | 10 | Pembaruan otomatis dari GitHub Releases |

### Rincian `reports/`

| Subfolder | Isi |
| --- | --- |
| `financials/` | `incomestatement`, `retainedearnings`, `financialposition`, `cashflow`, `closingentries` |
| `journals/` | General Journal, Adjusting Entries, Correcting Entries |
| `ledgers/` | Buku besar `permanent` dan `temporary` |
| `trialbalances/` | `unadjusted`, `adjusted`, `postclosing` |
| `worksheet/` | Kertas kerja |
| `menu/` | Menu laporan |

## Alur Layar

```
Splash ── sesi tersimpan ──> Home
   └──── tanpa sesi ───────> Login ──> Home

Home
├── Settings ──> Crash Log, Logout
├── Periods
├── COA
├── Journal Entry
├── General Journal
└── Reports
    ├── General Ledger: Permanent, Temporary
    ├── Trial Balance, Adjusting Entries, Adjusted Trial Balance
    ├── Worksheet
    ├── Income Statement, Retained Earnings
    ├── Financial Position, Cash Flows
    ├── Correcting Entries
    └── Closing Entries, Post-Closing Trial Balance
```

Jika biometrik aktif, Splash meminta verifikasi; bila gagal, diarahkan ke Login.

## Peta Endpoint

Semua endpoint berawalan `/api/v1`.

| Modul | Endpoint |
| --- | --- |
| Auth | `/auth/login`, `/auth/me`, `/auth/logout` |
| Koneksi | `/health` |
| Dashboard | `/dashboard` |
| COA | `/chart-of-accounts`, `/chart-of-accounts/{id}` |
| Periods | `/periods`, `/periods/open-info`, `/periods/select/{id}`, `/periods/close/{id}`, `/periods/clear-selection` |
| Journal Entry | `/journal-entry/{id}`, `/journal-entry/create`, `/journal-entry/edit/{id}`, `/journal-entry/{id}/correcting-entry`, `/journal-entry/search-descriptions`, `/journal-entry/next-transaction-number` |
| Jurnal | `/reports/journals/{general, adjusting, correcting, closing}` |
| Buku besar | `/reports/general-ledgers/{permanent, temporary}` |
| Neraca saldo | `/reports/trial-balances`, `/reports/worksheet` |
| Laporan keuangan | `/reports/income-statement`, `/reports/retained-earnings`, `/reports/statement-of-financial-position`, `/reports/statement-of-cash-flow` |

## Titik Masuk Perubahan

| Kebutuhan | Lokasi |
| --- | --- |
| Base URL atau header API | `network/ApiClient.kt` |
| Warna, ukuran, tipografi | `ui/theme/` |
| Rujukan komponen Material 3 | `ui/KOMPONEN_M3.md` |
| Tombol Home | `home/HomeBottomBar.kt` |
| Isi menu laporan | `reports/menu/*Sections.kt` |
| Layar baru | Folder fitur dan `AndroidManifest.xml` |

## Dokumen Lain di `docs/`

- [`IDENTITAS-REPO.md`](IDENTITAS-REPO.md)
- [`ENTRIES-RENAME-GUIDE.md`](ENTRIES-RENAME-GUIDE.md)
- [`SPACING-SCALE.md`](SPACING-SCALE.md)
- [`TYPOGRAPHY-SCALE.md`](TYPOGRAPHY-SCALE.md)
