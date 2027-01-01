# Aumo Mobile (Android, Kotlin native)

Aplikasi Android native (bukan React Native/Flutter/MAUI) untuk Aumo Finance.
Folder ini murni **konsumen REST API** — semua logika bisnis, skema database,
dan endpoint ada di repositori terpisah,
[`aumo-backend`](https://github.com/Obscuronn/aumo-backend). Jangan buat
skema/endpoint baru di sini; kalau app butuh perubahan API, perubahannya masuk
ke backend di repositori tersebut.

Autentikasi pakai **JWT Bearer** (bukan cookie session seperti web): login
mengembalikan token, dikirim di setiap request berikutnya lewat header
`Authorization: Bearer <token>`.

## Tech stack

| Bagian     | Pilihan                                                                                                                                                                                                                                                                                                                           |
| ---------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Bahasa | Kotlin (bytecode JVM 17); CI memakai JDK 17, build rilis memakai JDK 21 |
| Build | Gradle Kotlin DSL (`build.gradle.kts`), AGP 9.1.1 (Kotlin bawaan AGP), Gradle 9.5.1, plugin Compose 2.2.20, Gradle Wrapper (`./gradlew`, tidak butuh Android Studio) |
| SDK | `minSdk` 28 / Android 9 (**dikunci**, jangan dinaikkan tanpa instruksi eksplisit), `compileSdk` 37, `targetSdk` 34 |
| UI | 100% Jetpack Compose dengan Material 3 `1.5.0` (dipatok di luar Compose BOM `2024.05.00`), ikon Tabler. Tanpa layout XML, View, atau RecyclerView. Activity hanya host tipis (`setContent`). `FragmentActivity` dipakai di Login dan Splash karena `BiometricPrompt` mewajibkannya. Rujukan komponen: [`ui/KOMPONEN_M3.md`](app/src/main/java/com/aumomobile/app/ui/KOMPONEN_M3.md) |
| Networking | Ktor Client (engine OkHttp) + Gson, base URL `https://aumo.onrender.com`                                                                                                                                                                                                                                                  |
| Sesi       | `EncryptedSharedPreferences` (AES256-GCM via Android Keystore) untuk "ingat saya", `BiometricPrompt` untuk login sidik jari/wajah                                                                                                                                                                                                 |
| Async      | Kotlinx Coroutines                                                                                                                                                                                                                                                                                                                |
| Lint | ktlint (`org.jlleitschuh.gradle.ktlint` 14.2.0) dan Android Lint |
| CI/CD | GitHub Actions (`.github/workflows/`) |

`applicationId` = `com.bnrc.aumomobile` — harus tetap sama dengan app MAUI
lama supaya Play Store menganggap rilis berikutnya sebagai update, bukan
aplikasi baru (lihat komentar di `app/build.gradle.kts`).

## Build

```
./gradlew compileDebugSources # cek sintaks dan kompilasi
./gradlew ktlintCheck         # cek gaya kode
./gradlew ktlintFormat        # perbaiki gaya kode otomatis
./gradlew lintDebug           # Android Lint
./gradlew assembleDebug       # APK debug, tidak perlu signing
./gradlew assembleRelease     # APK release, unsigned
```

APK debug memakai `applicationId` berakhiran `.debug`, sehingga dapat terpasang
berdampingan dengan versi rilis.

## CI/CD

| Workflow | Pemicu | Fungsi |
| -------- | ------ | ------ |
| `android-ci.yml` | push dan pull request ke `main`, manual | `ktlintFormat`, `ktlintCheck`, kompilasi debug, Android Lint. Pada push ke `main`, hasil perbaikan gaya di-commit otomatis, sehingga lakukan `git pull` sebelum melanjutkan kerja |
| `check-file-length.yml` | push dan pull request ke `main` | Peringatan untuk file di atas 100 baris (file `.md` dikecualikan); tidak menggagalkan build |
| `android-build.yml` | manual (`workflow_dispatch`) | Build, sign, dan publikasi APK rilis |

Alur `android-build.yml`: versi CalVer (`yy.M.N`) dari rilis GitHub terakhir,
build release APK, decode keystore, zipalign dan sign, unggah artifact, lalu
publikasi GitHub Release. Secret yang dipakai: `ANDROID_KEYSTORE_BASE64`,
`ANDROID_KEY_ALIAS`, dan `ANDROID_KEYSTORE_PASSWORD` (sekaligus password key).

## Perilaku aplikasi

- **Cold start server.** Respons 429/502/503/504 non-JSON dari gateway Render
  dianggap cold start selama maksimal 6 menit dan tidak dicatat sebagai error.
  Hanya request GET yang diulang otomatis, agar data tidak tersimpan ganda.
- **Sesi berakhir.** Respons 401 (selain login) menghapus sesi dan mengarahkan
  pengguna ke layar Login.
- **Auto-update.** Diperiksa saat Splash (hanya build rilis, dapat dimatikan di
  Settings). Unduhan menunggu konfirmasi pengguna.
- **Offline.** Aplikasi bersifat online-only; sinkronisasi offline belum ada.

## Struktur folder

Package: `app/src/main/java/com/aumomobile/app/`

| Folder                   | Fungsi                                                                                                                                                                                                                                                                                                                                            |
| ------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `auth/`                  | Login (screen, viewmodel, API) + helper biometrik                                                                                                                                                                                                                                                                                                 |
| `coa/`                   | Chart of Accounts (daftar akun)                                                                                                                                                                                                                                                                                                                   |
| `core/`                  | Kelas `Application`, formatter mata uang, `SyncManager` (placeholder sinkronisasi offline, belum diimplementasikan)                                                                                                                                                                                                                               |
| `crashlog/`              | Penangkap crash kustom (uncaught exception handler) + layar untuk melihat log crash tersimpan                                                                                                                                                                                                                                                     |
| `dashboard/`             | Konten ringkasan keuangan yang ditampilkan di Home                                                                                                                                                                                                                                                                                                           |
| `data/`                  | `DbConnectionManager` — pemantau status koneksi ke backend (heartbeat, karena Render free-tier bisa sleep). Heartbeat sengaja seumur proses aplikasi, bukan seumur satu Activity                                                                                                                                                                  |
| `home/` | Home (`HomeActivity`/`HomeScreen`): ringkasan Dashboard, status koneksi, dan floating toolbar berisi Periods, COA, Journal Entry (tengah), General Journal, Reports |
| `journalentry/` | Input jurnal bertipe `General`, `Adjusting`, dan `Correcting`. Untuk koreksi: pilih entri sumber, isi ayat koreksi sendiri, simpan lewat `POST /api/v1/journal-entry/{id}/correcting-entry`. Entri sumber tidak diubah |
| `logout/`                | Proses logout                                                                                                                                                                                                                                                                                                                                     |
| `network/` | `ApiClient` (Ktor, base URL, header Authorization), `SessionManager` dan `SessionStore` (sesi), `SessionExpiredHandler` (401), `ColdStartGuard` (cold start), `SingleFlight` (cegah request ganda) |
| `periods/`               | Manajemen periode akuntansi (buka/tutup periode)                                                                                                                                                                                                                                                                                                  |
| `reports/` | Laporan per jenis: `financials/` (Posisi Keuangan, Laba Rugi, Perubahan Modal, Arus Kas, Closing Entries), `journals/` (General Journal, Adjusting Entries, Correcting Entries), `ledgers/` (Buku Besar permanent/temporary), `trialbalances/` (unadjusted/adjusted/post-closing), `worksheet/` (Kertas Kerja), `menu/` (navigasi laporan) |
| `settings/`              | Pengaturan aplikasi                                                                                                                                                                                                                                                                                                                               |
| `splash/`                | Splash screen, titik pemulihan sesi tersimpan saat app dibuka                                                                                                                                                                                                                                                                                     |
| `ui/components/` | Komponen Compose bersama: `SnackbarMessageHost`, `ConfirmDialog`, `AumoDatePickerDialog`, `AumoSwitchColors` |
| `ui/icons/`, `ui/theme/` | Ikon Tabler (font glyph) dan tema Compose (`AumoColors`, `AumoDimens`) |
| `update/` | Cek rilis terbaru di GitHub Releases, dialog konfirmasi, unduh, dan pasang APK |

Di luar `app/`: `docs/` (panduan rename entri, skala spasi, dan tipografi), `gradle/` (Gradle Wrapper), `build.gradle.kts` &
`settings.gradle.kts` (konfigurasi level proyek), `gradlew`/`gradlew.bat`
(wrapper script).

## Batasan platform

Hanya menyasar Android — tidak ada dan tidak direncanakan target iOS.
