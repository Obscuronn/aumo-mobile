# Rujukan Komponen Material 3 (Aumo Mobile)

Material 3 `1.5.0` (dipatok di luar compose-bom `2024.05.00`). Sebelum membuat UI baru, pilih komponen dari daftar ini.
Warna memakai `AumoColors`, ukuran memakai `AumoDimens` (folder `theme/`).

## Struktur dan navigasi

| Komponen | Kegunaan | Contoh di |
|---|---|---|
| `Scaffold` | Kerangka setiap layar | `CoaScreen.kt`, `CrashLogScreen.kt`, `HomeScreen.kt` |
| `TopAppBar` | Judul layar dan aksi | `HomeTopBar.kt`, `ReportsMenuScreen.kt` |
| `BottomAppBar` | Bar aksi form | `JournalEntryScreen.kt` |
| `HorizontalFloatingToolbar` | Toolbar kapsul melayang di Home | `HomeBottomBar.kt` |

## Aksi

| Komponen | Kegunaan | Contoh di |
|---|---|---|
| `Button` | Aksi utama | `CoaScreen.kt`, `CrashLogScreen.kt`, `JournalEntryScreen.kt` |
| `TextButton` | Aksi sekunder dan dialog | `AumoDatePickerDialog.kt`, `CoaScreen.kt`, `ConfirmDialog.kt` |
| `IconButton` | Aksi berupa ikon | `HomeBottomBar.kt`, `JournalEntryScreen.kt`, `ReportsMenuScreen.kt` |
| `FilledTonalIconButton` | Ikon dengan latar (Settings) | `HomeTopBar.kt` |
| `FilledIconButton` | Tombol utama di tengah toolbar Home | `HomeBottomBar.kt` |
| `AssistChip` | Status dan aksi ringkas | `ConnectionBadge.kt`, `PeriodsScreen.kt` |

## Input

| Komponen | Kegunaan | Contoh di |
|---|---|---|
| `OutlinedTextField` | Isian teks dan tanggal | `CoaScreen.kt`, `CorrectionSourceSection.kt`, `JournalEntryScreen.kt` |
| `ExposedDropdownMenuBox` | Pilihan dari daftar | `CoaScreen.kt`, `CorrectionSourceSection.kt`, `JournalEntryScreen.kt` |
| `DropdownMenu` | Isi daftar pilihan | `CoaScreen.kt`, `CorrectionSourceSection.kt`, `JournalEntryScreen.kt` |
| `DropdownMenuItem` | Satu pilihan | `CoaScreen.kt`, `CorrectionSourceSection.kt`, `JournalEntryScreen.kt` |
| `Checkbox` | Pilihan ya/tidak di form | `LoginScreen.kt` |
| `Switch` | Aktif/nonaktif | `CoaScreen.kt`, `SettingsScreen.kt` |
| `DatePicker` | Kalender | `AumoDatePickerDialog.kt` |
| `DatePickerDialog` | Wadah kalender | `AumoDatePickerDialog.kt` |

## Penampil data

| Komponen | Kegunaan | Contoh di |
|---|---|---|
| `Card` | Kartu data | `BalanceSheetCard.kt`, `CoaScreen.kt`, `CorrectionSourceSection.kt` |
| `OutlinedCard` | Catatan dan peringatan | `JournalEntryScreen.kt`, `ReportComponents.kt` |
| `ListItem` | Baris menu | `ReportsMenuScreen.kt` |
| `Badge` | Penanda status | `ConnectionBadge.kt`, `PeriodsScreen.kt` |
| `HorizontalDivider` | Garis pemisah | `ReportComponents.kt`, `ReportsMenuScreen.kt`, `SettingsScreen.kt` |
| `Text` | Teks | `AumoDatePickerDialog.kt`, `BalanceLine.kt`, `CashBankSection.kt` |
| `Icon` | Ikon Material (ikon Tabler memakai `TablerIcon`) | `ReportsMenuScreen.kt` |

## Umpan balik dan wadah

| Komponen | Kegunaan | Contoh di |
|---|---|---|
| `AlertDialog` | Konfirmasi dan form dialog | `CoaScreen.kt`, `ConfirmDialog.kt`, `PeriodsScreen.kt` |
| `LinearProgressIndicator` | Proses dan progres unduhan | `UpdateCheckContent.kt` |
| `SnackbarHost` | Pesan singkat | `SnackbarMessageHost.kt` |
| `Surface` | Wadah dasar | `SplashScreen.kt` |

## Pembungkus siap pakai (`components/`)

| Fungsi | Dasar M3 |
|---|---|
| `ConfirmDialog` | `AlertDialog` |
| `AumoDatePickerDialog` | `DatePickerDialog`, `DatePicker` |
| `SnackbarMessageHost` | `SnackbarHost` |
| `aumoSwitchColors` | warna `Switch` |

## Contoh pemakaian

```kotlin
// Kartu (tambahkan onClick bila bisa diketuk)
Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(8.dp),
    colors = CardDefaults.cardColors(containerColor = AumoColors.Surface),
) { Column(Modifier.padding(AumoDimens.SpacingLarge)) { Text("Isi") } }

// Top bar (perlu @OptIn(ExperimentalMaterial3Api::class))
TopAppBar(
    title = { Text("Judul") },
    colors = TopAppBarDefaults.topAppBarColors(containerColor = AumoColors.Background),
)

// Dropdown (pola yang dipakai project ini)
ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
    OutlinedTextField(
        value = selected,
        onValueChange = {},
        readOnly = true,
        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
    )
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        options.forEach { option ->
            DropdownMenuItem(
                text = { Text(option) },
                onClick = {
                    selected = option
                    expanded = false
                },
            )
        }
    }
}

// Catatan
OutlinedCard(modifier = Modifier.fillMaxWidth()) {
    Text("Catatan", Modifier.padding(AumoDimens.SpacingLarge))
}

// Penanda status
Badge(containerColor = AumoColors.Good) { Text("Open") }
```

## Pengecualian (tidak tersedia atau tidak dipakai dari M3)

- Ikon Tabler (`icons/TablerIcons.kt`), dipertahankan atas keputusan pemilik.
- Baris tabel laporan, karena Compose M3 tidak menyediakan tabel data.
- Splash screen (gambar) dan dialog biometrik (UI sistem).

Perbarui file ini setiap kali menambah jenis komponen baru.
