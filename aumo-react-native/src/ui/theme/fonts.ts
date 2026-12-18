import { useFonts } from 'expo-font';

// Nama keluarga font. React Native tidak memetakan fontWeight ke berkas font
// kustom, jadi tiap bobot didaftarkan sebagai nama terpisah.
export const AumoFontFamily = {
  regular: 'Aptos',
  semiBold: 'Aptos-SemiBold',
  bold: 'Aptos-Bold',
  extraBold: 'Aptos-ExtraBold',
  black: 'Aptos-Black',
  icons: 'TablerIcons',
} as const;

// Berkas font disalin dari app/src/main/res/font/ ke assets/fonts/.
const fontFiles = {
  [AumoFontFamily.regular]: require('../../../assets/fonts/aptos_regular.ttf'),
  [AumoFontFamily.semiBold]: require('../../../assets/fonts/aptos_semibold.ttf'),
  [AumoFontFamily.bold]: require('../../../assets/fonts/aptos_bold.ttf'),
  [AumoFontFamily.extraBold]: require('../../../assets/fonts/aptos_extrabold.ttf'),
  [AumoFontFamily.black]: require('../../../assets/fonts/aptos_black.ttf'),
  [AumoFontFamily.icons]: require('../../../assets/fonts/tabler_icons.ttf'),
};

// Mengembalikan [siap, galat]. ThemeProvider (langkah 12) menahan tampilan
// sampai font siap.
export function useAumoFonts() {
  return useFonts(fontFiles);
}
