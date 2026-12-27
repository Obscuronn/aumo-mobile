# Panduan Rename (Refactor) Penamaan Entries

## Aturan penamaan

Tabel (daftar) memakai bentuk jamak "Entries". Input (form) memakai bentuk tunggal "Entry".

| Jenis      | Tabel              | Input                                 |
| ---------- | ------------------ | ------------------------------------- |
| General    | General Journal    | Journal Entry, tipe General           |
| Adjusting  | Adjusting Entries  | Journal Entry, tipe Adjusting         |
| Closing    | Closing Entries    | Tidak ada (dihitung otomatis)         |
| Reversing  | Dihapus            | Dihapus                               |
| Correcting | Correcting Entries | Journal Entry, tipe Correcting        |

## Batasan

- General Journal tidak diubah.
- Route API, nilai `journalType` di backend (`"General"`, `"Adjusting"`), dan nama field JSON tidak diubah. Sejak butir 41, `Correcting` adalah `journalType` tersendiri di backend.
- Semua input jurnal hanya melalui Journal Entry.
- `BaseJournalReportActivity`, `JournalReportScreen`, dan `JournalReportViewModel` tetap, karena dipakai juga oleh General Journal.

Semua path di bawah relatif terhadap `app/src/main/java/com/aumomobile/app/`, kecuali disebutkan lain.

## A. Adjusting

- [x] 1. `reports/menu/ReportsMenuActivity.kt`: ubah label `Adjusting Journal` menjadi `Adjusting Entries`.
- [x] 2. `reports/menu/ReportsMenuScreen.kt`: ubah `ReportMenuIcons.AdjustingJournal` menjadi `AdjustingEntries`.
- [x] 3. Ubah `reports/journals/AdjustingJournalReportActivity.kt` menjadi `AdjustingEntriesActivity.kt` (kelas dan komentar), lalu perbarui `AndroidManifest.xml` dan import.
- [x] 4. Ubah `getAdjustingJournal()` menjadi `getAdjustingEntries()` dan `loadAdjusting()` menjadi `loadAdjustingEntries()`, termasuk semua pemanggilnya.
- [x] 5. `journalentry/JournalEntryActivity.kt`: judul form menjadi `Adjusting Entry` atau `Edit Adjusting Entry` saat `journalType` bernilai `Adjusting`.

## B. Closing

- [x] 6. Ubah label menu `Closing Journal` menjadi `Closing Entries` dan ikon `ClosingJournal` menjadi `ClosingEntries`.
- [x] 7. Ubah folder `reports/financials/closingjournal/` menjadi `closingentries/`.
- [x] 8. Ubah `ClosingJournalActivity`, `ClosingJournalScreen`, dan `ClosingJournalViewModel` menjadi `ClosingEntriesActivity`, `ClosingEntriesScreen`, dan `ClosingEntriesViewModel`, lalu perbarui `AndroidManifest.xml`.
- [x] 9. `reports/financials/FinancialsApi.kt`: ubah `ClosingJournalLine`, `ClosingJournalGroup`, `ClosingJournalData`, `ClosingJournalReport`, dan `getClosingJournal()` ke penamaan `ClosingEntries...`. Properti `closingJournal` menjadi `closingEntries` dengan `@SerializedName("closingJournal")`.
- [x] 10. `ClosingEntriesScreen.kt`: ubah teks `Jurnal Penutup` dan `Jurnal ini` menjadi `Closing Entries`.

## C. Reversing

- ~~11. Rename label dan ikon Reversing.~~ Dibatalkan, diganti butir 22.
- ~~12. Rename Activity Reversing.~~ Dibatalkan, diganti butir 23.
- ~~13. Rename fungsi dan konstanta Reversing.~~ Dibatalkan, diganti butir 24.

## D. Correcting

- ~~14. Ubah folder `correctingentry/` menjadi `correctingentries/`.~~ Dibatalkan: folder dihapus (butir 36).
- ~~15. Rename picker menjadi `CorrectingEntries...`.~~ Dibatalkan: picker terpisah dihapus (butir 36).
- ~~16. Ganti nama layar picker menjadi `Correcting Entries`.~~ Dibatalkan, diganti butir 27–30.
- [x] 17. Judul Journal Entry menjadi `Correcting Entry` saat tipe `Correcting` dipilih.

## E. Penutup

- [x] 18. Perbarui komentar kode yang masih memakai nama lama.
- [x] 19. `README.md`: perbarui nama folder dan istilah.
- [x] 20. Jalankan `./gradlew compileDebugSources` dan `./gradlew ktlintCheck` setelah semua butir lain selesai.

## F. Temuan

Butir baru ditambahkan di sini dengan nomor lanjutan (21 dan seterusnya) setiap kali ada temuan saat mengerjakan butir sebelumnya.

- [x] 21. `README.md` menyebut folder `reports/journal/` dan `reports/ledger/`, sedangkan folder sebenarnya `reports/journals/` dan `reports/ledgers/`. Perbaiki bersama butir 19.

### Hapus Reversing Entries (keputusan B2)

- [x] 22. `reports/menu/`: hapus item menu `Reversing Journal`, import-nya, dan `ReportMenuIcons.ReversingJournal`.
- [x] 23. Hapus `reports/journals/ReversingJournalReportActivity.kt` dan pendaftarannya di `AndroidManifest.xml`.
- [x] 24. Hapus `getReversingJournal()`, `REVERSING_JOURNAL_ENDPOINT`, dan `loadReversing()`.
- [x] 25. Hapus komentar yang menyebut Reversing di `reports/journals/`.
- [x] 26. Cari kata `Reversing` di `app/` dan `README.md`, pastikan tidak tersisa (`RepeatMode.Reverse` bukan bagian dari ini).

### Tabel Correcting Entries (keputusan B3)

- [x] 27. `JournalsReportViewModel.kt`: tambah `loadCorrectingEntries()`. Ambil data General dan Adjusting, saring `transactionNumber` berawalan `CE`, lalu urutkan menurut tanggal dan waktu dibuat. Jika salah satu gagal dimuat, tampilkan pesan.
- [x] 28. Buat `reports/journals/CorrectingEntriesActivity.kt` turunan `BaseJournalReportActivity`, sehingga bentuk tabel persis General Journal. Daftarkan di `AndroidManifest.xml`.
- ~~29. Menu `Correcting Entry` membuka picker lalu form input.~~ Dibatalkan, diganti butir 31–37.
- [x] 30. Perbarui komentar di `BaseJournalReportActivity.kt` dan `JournalsReportScreen.kt` agar mencakup Correcting Entries.

### Input Correcting lewat Journal Entry (keputusan B4)

- [x] 31. `journalentry/`: tambah `Correcting` pada pilihan Journal Type. Pilihan ini disembunyikan saat mengedit entri lama.
- [x] 32. Saat `Correcting` dipilih, tampilkan field `Entry to Correct` berupa dropdown berisi nomor transaksi yang tersedia (entri General dan Adjusting periode terpilih). Pindahkan logika pemuatan dari `CorrectingEntryPickerViewModel` ke `journalentry/`. Entri yang dikoreksi ditampilkan hanya dalam bentuk card yang tidak dapat diedit, di bawah card Journal Type/Entry Date/Transaction Number dan di atas daftar ayat jurnal (`Transaction Lines`).
- [x] 33. Setelah entri dipilih, pakai logika koreksi yang sudah ada (baris dibalik, keterangan, nomor `CE`, `POST /journal-entry/{id}/correcting-entry`). Tombol `Save` menolak jika entri belum dipilih.
- [x] 34. Saat tipe diganti dari `Correcting`, kosongkan entri terpilih, keterangan, dan baris hasil koreksi.
- [x] 35. Tampilkan peringatan periode ditutup dari picker lama di form Journal Entry.
- [x] 36. Hapus folder `correctingentry/`, pendaftarannya di `AndroidManifest.xml`, serta `EXTRA_CORRECTING_ENTRY_ID`.
- [x] 37. Menu `Corrections`: hapus item lama `Correcting Entry`, sisakan `Correcting Entries` yang membuka tabel. Ubah ikon `CorrectingEntry` menjadi `CorrectingEntries`.
- [x] 38. `README.md`: hapus baris folder `correctingentry/` dan jelaskan bahwa koreksi diinput lewat `journalentry/`. Kerjakan bersama butir 19.
- [x] 39. Nomor transaksi `CE` ditampilkan saat tipe `Correcting` dipilih (bukan `CE (dibuat saat disimpan)`), dan diperbarui saat tanggal diganti. Ambil dari `GET /journal-entry/next-transaction-number?journalType=Correcting`. Prasyarat di backend `aumo-finance`: `NextTransactionNumberQueryValidator` saat ini hanya menerima `General` dan `Adjusting`, sehingga harus menerima `Correcting` untuk route ini. Nomor ini pratinjau; nomor final ditetapkan saat disimpan.
- [x] 40. Isi entri terpilih hanya ditampilkan di card yang tidak dapat diedit, tidak disalin ke `Transaction Lines`. Ayat koreksi diisi pengguna mulai dari baris kosong. Menggantikan pembalikan baris otomatis pada butir 33.
- [x] 41. Backend: `journalType` `Correcting` tersendiri beserta route `GET /reports/journals/correcting`. Tabel Correcting Entries dan dropdown `Entry to Correct` memakai route tersebut. Koreksi periode lalu cukup dijelaskan pada keterangan; periode tertutup tidak disentuh.

## Keputusan

- [x] B1. Benar: Closing Entry dihitung otomatis oleh backend dan tidak disimpan sebagai entri. Form input tidak dibuat.
- [x] B2. Semua Reversing Entries di aplikasi mobile dihapus (butir 22–26). Backend `aumo-finance` tidak diubah.
- [x] B3. Correcting Entries harus berisi hasil koreksi (nomor `CE`) dengan bentuk tabel seperti General Journal (butir 27, 28, 30). Sejak butir 41, data diambil dari route khusus `GET /reports/journals/correcting`.
- [x] B4. Akses input Correcting sama dengan Adjusting, yaitu melalui Journal Entry. Alur lama (menu dan picker terpisah) salah dan dihapus (butir 31–37).
