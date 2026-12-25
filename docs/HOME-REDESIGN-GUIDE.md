# Panduan Rubah Home Page

## Susunan yang dituju

- `HomeActivity` tetap dipakai sebagai pintu masuk, sehingga Splash dan Login tidak berubah.
- Isi Home lama dibuang dan diganti konten Dashboard.
- `DashboardActivity` dihapus.
- Floating bar hanya dipasang di `HomeScreen`. Layar lain adalah Activity terpisah, sehingga bar tidak ikut tampil.

Urutan floating bar: **Periods · COA · JOURNAL ENTRY (besar, menonjol) · General Journal · Reports**

Semua path di bawah relatif terhadap `app/src/main/java/com/aumomobile/app/`.

## A. Persiapan konten Dashboard

- [x] 1. Pindahkan `BalanceLine` dari `dashboard/DashboardScreen.kt` ke `dashboard/BalanceLine.kt`.
- [x] 2. Pindahkan `CashBankSection` ke `dashboard/CashBankSection.kt`.
- [x] 3. Pindahkan blok ringkasan neraca ke `dashboard/BalanceSheetCard.kt`.
- [x] 4. Pindahkan blok laba rugi ke `dashboard/NetIncomeCard.kt`.
- [x] 5. Ubah `DashboardScreen` menjadi `DashboardContent(summary, modifier)` tanpa `Scaffold`, dalam `dashboard/DashboardContent.kt`, lalu hapus `DashboardScreen.kt`.

## B. Komponen Home

- [x] 6. Pindahkan `PremiumTopBar` ke `home/HomeTopBar.kt`. Status koneksi dan tombol Settings tetap ada.
- [x] 7. Buat `home/HomeNavItem.kt` berisi `label`, `icon`, dan `onClick`.
- [x] 8. Buat `home/HomeFloatingBar.kt`: bentuk kapsul, warna `AumoColors.SurfaceElevated`, border tipis, berjarak dari tepi layar.
- [x] 9. Isi slot 1 Periods (`TablerIcons.Calendar`) dan slot 2 COA (`TablerIcons.GitFork`).
- [x] 10. Buat `home/JournalEntryButton.kt` untuk slot 3: lingkaran 64 dp, warna `AumoColors.Primary`, ikon `TablerIcons.FilePlus` 28 dp.
- [x] 11. Naikkan tombol Journal Entry sekitar separuh tinggi tombol di atas bar. Pastikan tidak terpotong dan seluruh area yang terlihat bisa ditekan.
- [x] 12. Isi slot 4 General Journal (`TablerIcons.Book`) dan slot 5 Reports (`TablerIcons.ReportAnalytics`).
- [x] 13. Beri setiap ikon `contentDescription` lewat `semantics`, serta area sentuh minimal 48 dp.
- [x] 14. Tambahkan `navigationBarsPadding()` agar bar tidak tertutup tombol sistem.

## C. Rakit Home baru

- [x] 15. Tulis ulang `home/HomeScreen.kt`: `Scaffold` dengan `topBar = HomeTopBar`, `bottomBar = HomeFloatingBar`, dan isi `DashboardContent`.
- [x] 16. Terapkan `innerPadding` dan `verticalScroll` agar baris Bank terbawah tidak tertutup bar.
- [x] 17. Di `HomeActivity`, tambahkan `private val viewModel: DashboardViewModel by viewModels()`.
- [x] 18. Panggil `viewModel.load()` di `onResume()`, agar angka diperbarui setelah transaksi atau ganti periode.
- [x] 19. Hubungkan lima ikon ke `PeriodsActivity`, `CoaActivity`, `JournalEntryActivity`, `GeneralJournalReportActivity`, dan `ReportsMenuActivity`.

## D. Bersihkan sisa lama

- [x] 20. Hapus `HeroDashboardCard`, `BentoCard`, `SectionLabel`, `HomeMenuItem`, `HomeIcons`, salam, dan `getDynamicGreeting`.
- [x] 21. Hapus `dashboard/DashboardActivity.kt`.
- [x] 22. Hapus deklarasi `.dashboard.DashboardActivity` di `app/src/main/AndroidManifest.xml`.
- [x] 23. Perbarui komentar di `ReportsMenuActivity.kt` dan baris folder `dashboard/` di `README.md`.

## E. Uji

- [x] 24. Jalankan `./gradlew ktlintFormat lintDebug assembleDebug`. Jaga setiap file baru maksimal 100 baris.
- [x] 25. Uji di HP: urutan ikon, kelima tujuan, tombol kembali, scroll sampai bawah, Settings, dan bar tidak muncul di layar lain.

## F. Temuan

- [x] 26. Saat data masih dimuat atau gagal dimuat, Dashboard menampilkan "Belum ada periode dipilih". Pisahkan status memuat, gagal, dan belum pilih periode.
- [x] 27. Dashboard hanya dimuat di `onResume`. Jika server masih bangun saat Home dibuka, data tetap kosong setelah status menjadi Connected. Muat ulang saat `isDbConnected` berubah menjadi `true`.
- [x] 28. `README.md` menyebut backend ada di folder `/backend` pada repo yang sama, padahal folder itu tidak ada.
- [x] 29. Tombol Settings di `HomeTopBar.kt` berukuran 38 dp (di bawah 48 dp) dan tidak punya `contentDescription`.
- [x] 30. Android CI memberi peringatan bahwa `checkout@v4`, `setup-java@v4`, `setup-gradle@v4`, dan `git-auto-commit-action@v5` memakai Node.js 20 yang sudah usang.
- [x] 31. `android-ci.yml` hanya menjalankan `ktlintFormat` dan `lintDebug`, tidak `assembleDebug`. Butir 24 diverifikasi lewat workflow sementara yang cabangnya sudah dihapus.
- [x] 32. Android CI memakai JDK 17, sedangkan Android Build memakai JDK 21.
- [x] 33. `HomeTopBar.kt` memakai jarak samping 20 dp, sedangkan isi dan floating bar 16 dp (`AumoDimens.ScreenPadding`), sehingga tidak sejajar.
- [x] 34. `ConnectionBadge.kt` menulis warna langsung (`Color(0x...)`), tidak lewat `AumoColors`.
- [x] 35. `README.md` menyebut folder `journal/`, padahal nama foldernya `journalentry/`.
- [x] 36. CI memberi catatan bahwa Gradle 8.7 sudah usang.
- [x] 37. Ping `/api/v1/health` diulang tiap 3 detik tanpa henti, termasuk saat server membalas 429. Diganti jeda bertingkat (3-60 detik), minimal 30 detik untuk 429.
- [x] 38. `README.md` menyebut secret `GIT_PUSH_TOKEN`, `ANDROID_KEY_PASSWORD`, dan commit file penghitung versi, padahal `android-build.yml` tidak memakainya.
- [x] 39. Gradle 8.14.3 masih diberi catatan usang oleh CI. Naik ke Gradle 9 perlu sekaligus menaikkan AGP dan Kotlin.
- [ ] 40. CI masih memberi catatan bahwa Gradle 9.5.1 bukan versi terbaru. Gradle 9.6 ke atas memerlukan AGP 9, yang menuntut migrasi plugin di `app` dan `shared`.
