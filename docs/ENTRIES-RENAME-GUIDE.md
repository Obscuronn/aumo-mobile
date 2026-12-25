# Panduan Rename (Refactor) Penamaan Entries

## Aturan penamaan

Tabel (daftar) memakai bentuk jamak "Entries". Input (form) memakai bentuk tunggal "Entry".

| Jenis      | Tabel              | Input                                 |
| ---------- | ------------------ | ------------------------------------- |
| General    | General Journal    | Journal Entry (sudah benar, tetap)    |
| Adjusting  | Adjusting Entries  | Adjusting Entry                       |
| Closing    | Closing Entries    | Tidak ada (dihitung otomatis)         |
| Reversing  | Dihapus            | Dihapus                               |
| Correcting | Correcting Entries | Correcting Entry                      |

## Batasan

- General Journal tidak diubah.
- Route API, nilai `journalType` (`"General"`, `"Adjusting"`), dan nama field JSON tidak diubah.
- `BaseJournalReportActivity`, `JournalReportScreen`, dan `JournalReportViewModel` tetap, karena dipakai juga oleh General Journal.

Semua path di bawah relatif terhadap `app/src/main/java/com/aumomobile/app/`, kecuali disebutkan lain.

## A. Adjusting

- [ ] 1. `reports/menu/ReportsMenuActivity.kt`: ubah label `Adjusting Journal` menjadi `Adjusting Entries`.
- [ ] 2. `reports/menu/ReportsMenuScreen.kt`: ubah `ReportMenuIcons.AdjustingJournal` menjadi `AdjustingEntries`.
- [ ] 3. Ubah `reports/journals/AdjustingJournalReportActivity.kt` menjadi `AdjustingEntriesActivity.kt` (kelas dan komentar), lalu perbarui `AndroidManifest.xml` dan import.
- [ ] 4. Ubah `getAdjustingJournal()` menjadi `getAdjustingEntries()` dan `loadAdjusting()` menjadi `loadAdjustingEntries()`, termasuk pemanggilan di `correctingentries/`.
- [ ] 5. `journalentry/JournalEntryActivity.kt`: judul form menjadi `Adjusting Entry` atau `Edit Adjusting Entry` saat `journalType` bernilai `Adjusting`.

## B. Closing

- [ ] 6. Ubah label menu `Closing Journal` menjadi `Closing Entries` dan ikon `ClosingJournal` menjadi `ClosingEntries`.
- [ ] 7. Ubah folder `reports/financials/closingjournal/` menjadi `closingentries/`.
- [ ] 8. Ubah `ClosingJournalActivity`, `ClosingJournalScreen`, dan `ClosingJournalViewModel` menjadi `ClosingEntriesActivity`, `ClosingEntriesScreen`, dan `ClosingEntriesViewModel`, lalu perbarui `AndroidManifest.xml`.
- [ ] 9. `reports/financials/FinancialsApi.kt`: ubah `ClosingJournalLine`, `ClosingJournalGroup`, `ClosingJournalData`, `ClosingJournalReport`, dan `getClosingJournal()` ke penamaan `ClosingEntries...`. Properti `closingJournal` menjadi `closingEntries` dengan `@SerializedName("closingJournal")`.
- [ ] 10. `ClosingEntriesScreen.kt`: ubah teks `Jurnal Penutup` dan `Jurnal ini` menjadi `Closing Entries`.

## C. Reversing

- ~~11. Rename label dan ikon Reversing.~~ Dibatalkan, diganti butir 22.
- ~~12. Rename Activity Reversing.~~ Dibatalkan, diganti butir 23.
- ~~13. Rename fungsi dan konstanta Reversing.~~ Dibatalkan, diganti butir 24.

## D. Correcting

- [ ] 14. Ubah folder `correctingentry/` menjadi `correctingentries/`.
- ~~15. Rename picker menjadi `CorrectingEntries...`.~~ Dibatalkan: picker adalah bagian input, sehingga nama `CorrectingEntryPicker...` tetap.
- ~~16. Ganti nama layar picker menjadi `Correcting Entries`.~~ Dibatalkan, diganti butir 27–30.
- [ ] 17. Judul picker dan form input tetap `Correcting Entry`.

## E. Penutup

- [ ] 18. Perbarui komentar kode yang masih memakai nama lama.
- [ ] 19. `README.md`: perbarui nama folder dan istilah.
- [ ] 20. Jalankan `./gradlew compileDebugSources` dan `./gradlew ktlintCheck` setelah semua butir lain selesai.

## F. Temuan

Butir baru ditambahkan di sini dengan nomor lanjutan (21 dan seterusnya) setiap kali ada temuan saat mengerjakan butir sebelumnya.

- [ ] 21. `README.md` menyebut folder `reports/journal/` dan `reports/ledger/`, sedangkan folder sebenarnya `reports/journals/` dan `reports/ledgers/`. Perbaiki bersama butir 19.

### Hapus Reversing Entries (keputusan B2)

- [ ] 22. `reports/menu/`: hapus item menu `Reversing Journal`, import-nya, dan `ReportMenuIcons.ReversingJournal`.
- [ ] 23. Hapus `reports/journals/ReversingJournalReportActivity.kt` dan pendaftarannya di `AndroidManifest.xml`.
- [ ] 24. Hapus `getReversingJournal()`, `REVERSING_JOURNAL_ENDPOINT`, dan `loadReversing()`.
- [ ] 25. Hapus komentar yang menyebut Reversing di `reports/journals/`.
- [ ] 26. Cari kata `Reversing` di `app/` dan `README.md`, pastikan tidak tersisa (`RepeatMode.Reverse` bukan bagian dari ini).

### Tabel Correcting Entries (keputusan B3)

- [ ] 27. `JournalsReportViewModel.kt`: tambah `loadCorrectingEntries()`. Ambil data General dan Adjusting, saring `transactionNumber` berawalan `CE`, lalu urutkan menurut tanggal dan waktu dibuat. Jika salah satu gagal dimuat, tampilkan pesan.
- [ ] 28. Buat `reports/journals/CorrectingEntriesActivity.kt` turunan `BaseJournalReportActivity`, sehingga bentuk tabel persis General Journal. Daftarkan di `AndroidManifest.xml`.
- [ ] 29. Menu `Corrections`: `Correcting Entries` membuka tabel (butir 28), `Correcting Entry` membuka picker lalu form input.
- [ ] 30. Perbarui komentar di `BaseJournalReportActivity.kt` dan `JournalsReportScreen.kt` agar mencakup Correcting Entries.

## Keputusan

- [x] B1. Benar: Closing Entry dihitung otomatis oleh backend dan tidak disimpan sebagai entri. Form input tidak dibuat.
- B2. Semua Reversing Entries di aplikasi mobile dihapus (butir 22–26). Backend `aumo-finance` tidak diubah.
- B3. Correcting Entries harus berisi hasil koreksi (nomor `CE`) dengan bentuk tabel seperti General Journal (butir 27–30). Backend belum punya route khusus, tetapi data `CE` sudah ada di route General dan Adjusting.
