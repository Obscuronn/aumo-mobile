# Panduan Ubah Home — 25 Butir dan Temuan

Dokumen ini adalah urutan kerja untuk mengubah halaman Home versi React
Native. Folder kerja: `aumo-react-native/`. Kode Kotlin (`app/`) tidak
disentuh.

## Sasaran

| Sasaran | Keterangan |
|---|---|
| Home = Dashboard | Halaman Home lama (sapaan, kartu Hero, grid menu) dibuang. Konten Dashboard menjadi isi Home. |
| Floating bar | Lima ikon, hanya tampil di Home. |

Urutan ikon floating bar, dari kiri:

| Posisi | Tujuan | Route | Ikon (sudah ada di subset font) |
|---|---|---|---|
| 1 | Periods | `Periods` | `calendar` |
| 2 | COA | `Coa` | `gitFork` |
| 3 (tengah, besar, menonjol) | Journal Entry | `JournalEntry` | `filePlus` |
| 4 | General Journal | `GeneralJournalReport` | `book` |
| 5 | Reports | `ReportsMenu` | `reportAnalytics` |

## Keputusan Dasar

- Route `Home` dipertahankan sebagai halaman utama; isinya konten Dashboard.
  Splash, Login, dan Logout sudah menuju `Home`, sehingga alur tidak berubah.
- Route `Dashboard` dan `DashboardScreen.tsx` dihapus. `useDashboard.ts` dan
  `dashboardApi.ts` tetap di `src/dashboard/` sebagai lapisan data.
- Floating bar dirender di dalam `HomeScreen`, bukan di navigator. Dengan itu
  bar otomatis hanya muncul di Home.
- Tidak ada dependensi baru. Setiap ukuran dan warna diambil dari token.
- Tidak ada endpoint atau skema baru.

Status: `☐` belum, `☑` selesai dan diverifikasi.

---

## Fase A — Token (Butir 1–4)

| No | Butir | Status |
|---|---|---|
| 1 | Konfirmasi keputusan dasar di atas. Pastikan lima ikon (`calendar`, `gitFork`, `filePlus`, `book`, `reportAnalytics`) ada di `TablerIcons.ts`, sehingga font tidak perlu di-subset ulang. | ☑ |
| 2 | Tambahkan token ukuran di `ui/theme/dimens.ts`: `floatingBarHeight` 64 (mengikuti `bottomNavHeightMin`), `floatingBarMargin` 16, `floatingCenterSize` 56, `floatingCenterLift` 16, `iconLarge` 32. | ☑ |
| 3 | Tambahkan token warna di `ui/theme/colors.ts`: `floatingBarBg`, `floatingBarBorder`, `floatingCenterBg`, `floatingCenterRing`. Tidak ada warna literal di layar. | ☑ |
| 4 | Catat token baru di `SPACING-SCALE.md` dan hapus catatan bahwa `BottomNavHeightMin/Max` belum punya tempat pakai. | ☑ |

## Fase B — Komponen Floating Bar (Butir 5–11)

| No | Butir | Status |
|---|---|---|
| 5 | Buat `src/home/FloatingBar.tsx` dengan prop `onPeriods`, `onCoa`, `onJournalEntry`, `onGeneralJournal`, `onReports`. | ☑ |
| 6 | Posisi `absolute`: `bottom` = `floatingBarMargin` + `insets.bottom`; `left` dan `right` = `floatingBarMargin`. Tinggi `floatingBarHeight`, sudut bulat penuh, latar `floatingBarBg`, garis tepi `floatingBarBorder`, bayangan (`elevation`). | ☑ |
| 7 | Lima slot sama lebar, urutan dari kiri: Periods, COA, Journal Entry, General Journal, Reports. | ☑ |
| 8 | Tombol tengah: lingkaran `floatingCenterSize`, latar `floatingCenterBg`, cincin `floatingCenterRing`, terangkat `floatingCenterLift` di atas bar, ikon `filePlus` berukuran `iconLarge`. | ☑ |
| 9 | Empat ikon samping berukuran `iconStandard` (24), warna `textMuted`. Semua target sentuh minimal 48 (pakai `hitSlop` bila perlu). | ☐ |
| 10 | Setiap tombol memakai `accessibilityRole="button"` dan `accessibilityLabel`: "Periode", "Chart of Accounts", "Journal Entry", "General Journal", "Reports". | ☐ |
| 11 | Satu file maksimal 100 baris (aturan `check-file-length.yml`). Bila lebih, pisahkan `FloatingBarItem.tsx`. | ☐ |

## Fase C — Dashboard Menjadi Home (Butir 12–18)

| No | Butir | Status |
|---|---|---|
| 12 | Buat `src/home/HomeSummary.tsx`: pindahkan isi `DashboardScreen.tsx` (ringkasan neraca, laba rugi, Kas, Bank, pesan galat dengan tombol "Coba Lagi", pesan "Belum ada periode dipilih"). | ☐ |
| 13 | Ganti isi `HomeScreen.tsx`: `HomeTopBar` di atas, `HomeSummary` di dalam `ScrollView`, `FloatingBar` di atasnya. | ☐ |
| 14 | Pertahankan `HomeTopBar` (nama app, pil status koneksi, tombol Pengaturan). Hapus sapaan, kartu Hero, dan grid menu: `HomeCards.tsx` dan `greeting.ts` dihapus bila tidak dipakai lagi. | ☐ |
| 15 | Pertahankan `ensureConnected` dan `startHeartbeat` di `HomeScreen`, karena hanya Home yang memulainya. | ☐ |
| 16 | Buang `insets.top` dari padding konten (top bar sudah menanganinya). | ☐ |
| 17 | Padding bawah `ScrollView` = `floatingBarHeight` + `floatingBarMargin` + `floatingCenterLift` + `insets.bottom` + `screenPadding`, agar kartu Bank paling bawah tidak tertutup bar. | ☐ |
| 18 | Pastikan `useFocusEffect` di `useDashboard` tetap memuat ulang data saat kembali dari Periods dan Journal Entry. | ☐ |

## Fase D — Navigasi (Butir 19–21)

| No | Butir | Status |
|---|---|---|
| 19 | Hubungkan lima tombol dengan `navigation.navigate`: `Periods`, `Coa`, `JournalEntry`, `GeneralJournalReport`, `ReportsMenu`. | ☐ |
| 20 | Hapus route `Dashboard` dari `AppNavigator.tsx` dan `routes.ts`, hapus `DashboardScreen.tsx`, lalu `grep` memastikan tidak ada `navigate('Dashboard')` tersisa. | ☐ |
| 21 | Bar hanya di Home: periksa `ReportsMenu`, `Periods`, `Coa`, `JournalEntry`, dan `Settings` tanpa bar. Tombol kembali dari layar tujuan kembali ke Home; tombol kembali di Home keluar dari aplikasi. | ☐ |

## Fase E — Pengujian dan Dokumen (Butir 22–25)

| No | Butir | Status |
|---|---|---|
| 22 | `tsc --noEmit` lolos dan `pnpm install --frozen-lockfile` tidak berubah (tidak ada dependensi baru). | ☐ |
| 23 | Uji di perangkat kecil dan besar, dengan navigasi gestur dan tiga tombol: bar tidak menutup konten, tombol tengah tidak terpotong, jarak bawah benar. | ☐ |
| 24 | Uji empat keadaan Home: periode terpilih, tanpa periode, periode ditutup, dan galat jaringan. Bar tampil di semua keadaan. | ☐ |
| 25 | Perbarui dokumen: `REACT-NATIVE-GUIDE.md` (langkah 18 dan 21: Home berisi Dashboard, floating bar hanya di Home), komentar di `routes.ts`, dan `SPACING-SCALE.md`. Lalu commit dan push. | ☐ |

---

## Fase F — Temuan (Butir 26 dan seterusnya)

Menampung temuan yang muncul selama pengerjaan butir 1–25 dan tidak
dikerjakan di tempatnya. Tambahkan di bagian bawah dengan nomor berlanjut.
Bila tidak ada temuan, tabel dibiarkan kosong. Ubah status menjadi `☑`
setelah selesai dan diverifikasi.

Format setiap butir: **Temuan** (asal butir), lalu **Tindakan**.

| No | Temuan (asal) | Tindakan | Status |
|---|---|---|---|
| 26 | Android tidak meneruskan ketukan ke area di luar batas induk, sehingga bagian tombol tengah yang menonjol di atas bar (`floatingCenterLift` 16) bisa tidak merespons (8) | Uji ketukan di bagian yang menonjol di perangkat (bersama butir 23). Bila tidak merespons, bungkus bar dan tombol tengah dalam wadah yang tingginya mencakup bagian menonjol, dengan `pointerEvents="box-none"` | ☐ |
