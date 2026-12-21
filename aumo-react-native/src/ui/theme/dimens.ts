// Skala density Aumo, mengikuti docs/SPACING-SCALE.md. Satuan: dp.
// Rentang dipecah menjadi dua konstanta (Small/Large, Min/Max).
// Aturan pembulatan spacing: di bawah 12 menjadi 8, mulai 12 menjadi 16.
export const AumoDimens = {
  screenPadding: 16,
  cardPadding: 16,
  spacingSmall: 8,
  spacingLarge: 16,
  buttonHeight: 48,
  inputHeightMin: 48,
  inputHeightMax: 56,
  iconStandard: 24,
  iconSmall: 20,
  topAppBarHeight: 56,
  bottomNavHeightMin: 64,
  bottomNavHeightMax: 80,
  // Floating bar Home (HOME-REDESIGN-GUIDE.md, butir 2).
  floatingBarHeight: 64, // sama dengan bottomNavHeightMin
  floatingBarMargin: 16, // jarak bar ke tepi layar kiri, kanan, dan bawah
  floatingCenterSize: 56, // lingkaran tombol Journal Entry di tengah
  floatingCenterLift: 16, // tinggi tombol tengah yang menonjol di atas bar
  iconLarge: 32, // ikon tombol tengah
} as const;
