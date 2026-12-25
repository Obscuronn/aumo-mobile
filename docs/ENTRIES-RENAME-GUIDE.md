# Panduan Rename (Refactor) Penamaan Entries

## Aturan penamaan

Tabel (daftar) memakai bentuk jamak "Entries". Input (form) memakai bentuk tunggal "Entry".

| Jenis      | Tabel              | Input                                 |
| ---------- | ------------------ | ------------------------------------- |
| General    | General Journal    | Journal Entry (sudah benar, tetap)    |
| Adjusting  | Adjusting Entries  | Adjusting Entry                       |
| Closing    | Closing Entries    | Closing Entry (belum ada form, B1)    |
| Reversing  | Reversing Entries  | Reversing Entry (belum ada form, B2)  |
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
- [ ] 4. Ubah `getAdjustingJournal()` menjadi `getAdjustingEntries()` dan `loadAdjusting()` menjadi `loadAdjustingEntries()`, termasuk pemanggilan di `correctingentry/`.
- [ ] 5. `journalentry/JournalEntryActivity.kt`: judul form menjadi `Adjusting Entry` atau `Edit Adjusting Entry` saat `journalType` bernilai `Adjusting`.

## B. Closing

- [ ] 6. Ubah label menu `Closing Journal` menjadi `Closing Entries` dan ikon `ClosingJournal` menjadi `ClosingEntries`.
- [ ] 7. Ubah folder `reports/financials/closingjournal/` menjadi `closingentries/`.
- [ ] 8. Ubah `ClosingJournalActivity`, `ClosingJournalScreen`, dan `ClosingJournalViewModel` menjadi `ClosingEntriesActivity`, `ClosingEntriesScreen`, dan `ClosingEntriesViewModel`, lalu perbarui `AndroidManifest.xml`.
- [ ] 9. `reports/financials/FinancialsApi.kt`: ubah `ClosingJournalLine`, `ClosingJournalGroup`, `ClosingJournalData`, `ClosingJournalReport`, dan `getClosingJournal()` ke penamaan `ClosingEntries...`. Properti `closingJournal` menjadi `closingEntries` dengan `@SerializedName("closingJournal")`.
- [ ] 10. `ClosingEntriesScreen.kt`: ubah teks `Jurnal Penutup` dan `Jurnal ini` menjadi `Closing Entries`.

## C. Reversing

- [ ] 11. Ubah label menu `Reversing Journal` menjadi `Reversing Entries` dan ikon `ReversingJournal` menjadi `ReversingEntries`.
- [ ] 12. Ubah `ReversingJournalReportActivity` menjadi `ReversingEntriesActivity`, lalu perbarui `AndroidManifest.xml`.
- [ ] 13. Ubah `getReversingJournal()`, `loadReversing()`, dan `REVERSING_JOURNAL_ENDPOINT` menjadi `getReversingEntries()`, `loadReversingEntries()`, dan `REVERSING_ENTRIES_ENDPOINT`. Nilai endpoint tetap.

## D. Correcting

- [ ] 14. Ubah folder `correctingentry/` menjadi `correctingentries/`.
- [ ] 15. Ubah `CorrectingEntryPickerActivity`, `CorrectingEntryPickerScreen`, dan `CorrectingEntryPickerViewModel` menjadi `CorrectingEntriesActivity`, `CorrectingEntriesScreen`, dan `CorrectingEntriesViewModel`, lalu perbarui `AndroidManifest.xml`.
- [ ] 16. Ubah judul layar daftar dan label menu menjadi `Correcting Entries`, serta ikon `CorrectingEntry` menjadi `CorrectingEntries`.
- [ ] 17. Judul form input tetap `Correcting Entry`.

## E. Penutup

- [ ] 18. Perbarui komentar kode yang masih memakai nama lama.
- [ ] 19. `README.md`: perbarui nama folder dan istilah.
- [ ] 20. Jalankan `./gradlew compileDebugSources` dan `./gradlew ktlintCheck`.

## F. Temuan

Butir baru ditambahkan di sini dengan nomor lanjutan (21 dan seterusnya) setiap kali ada temuan saat mengerjakan butir sebelumnya.

- [ ] 21. `README.md` menyebut folder `reports/journal/` dan `reports/ledger/`, sedangkan folder sebenarnya `reports/journals/` dan `reports/ledgers/`. Perbaiki bersama butir 19.

## Catatan untuk diputuskan

- B1. Closing Entry dihitung otomatis oleh backend dan tidak disimpan sebagai entri. Form input tidak dibuat.
- B2. Belum ada form Reversing Entry, dan endpoint daftarnya masih ditandai placeholder di `JournalsReportApi.kt`. Perlu dicek di `aumo-finance`.
- B3. Layar daftar Correcting saat ini berisi entri General dan Adjusting yang **akan** dikoreksi, bukan daftar hasil koreksi (nomor CE). Butir 16 hanya mengganti nama.
