# Identitas Repo

## Ringkasan

| Pos | Keterangan |
| --- | --- |
| Nama | `aumo-mobile` |
| Alamat | https://github.com/Obscuronn/aumo-mobile |
| Cabang utama | `main` |
| Produk | Aumo Finance, aplikasi akuntansi |
| Label aplikasi | Aumo |
| Platform | Android native (tanpa target iOS) |
| Peran | Klien REST API; logika bisnis dan database berada di backend |
| Backend | [`aumo-backend`](https://github.com/Obscuronn/aumo-backend) |
| Base URL | `https://aumo.onrender.com` |

## Identitas Aplikasi

| Pos | Nilai |
| --- | --- |
| `namespace` | `com.aumomobile.app` |
| `applicationId` | `com.bnrc.aumomobile` (debug: akhiran `.debug`) |
| `minSdk` / `targetSdk` / `compileSdk` | 28 / 34 / 37 |
| Versi rilis | CalVer `yy.M.N` |

## Teknologi

| Bagian | Pilihan |
| --- | --- |
| Bahasa | Kotlin (bytecode JVM 17) |
| Build | Gradle Kotlin DSL, AGP 9.1.1, Gradle 9.5.1 |
| UI | Jetpack Compose, Material 3 `1.5.0`, ikon Tabler |
| Jaringan | Ktor Client 2.3.12 (OkHttp), Gson |
| Autentikasi | JWT Bearer, `BiometricPrompt` |
| Penyimpanan sesi | `EncryptedSharedPreferences` |
| Mutu kode | ktlint, Android Lint |
| CI/CD | GitHub Actions |

## Aturan Kerja

1. Endpoint dan skema database tidak dibuat di repo ini.
2. `minSdk` 28 dikunci.
3. `applicationId` tidak boleh diubah.
4. Berkas maksimal 100 baris; pelanggaran menggagalkan CI (`.md` dikecualikan).
5. CI dapat membuat commit perbaikan gaya otomatis; jalankan `git pull` sebelum bekerja.

Rincian build dan CI/CD tersedia di [`README.md`](../README.md).
