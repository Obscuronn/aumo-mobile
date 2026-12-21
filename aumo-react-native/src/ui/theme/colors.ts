// Seluruh warna yang dipakai app RN dicatat di sini; tidak ada warna literal di layar.
export const AumoColors = {
  // Palet Matte Black + Ningrat Purple. Sepuluh nilai ini sama persis dengan AumoColors di Theme.kt.
  primary: '#523363',
  background: '#0A0A0A',
  surface: '#141014',
  surfaceElevated: '#1E121F',
  good: '#4FA36A',
  bad: '#D7192F',
  textPrimary: '#FFFFFF',
  textSecondary: '#D8D8D8',
  textMuted: '#9C8FA6',
  border: '#4A2E59',

  // Putih dan transparan.
  white: '#FFFFFF', // teks, ikon, dan jempol sakelar di atas warna pekat
  splashBackground: '#FFFFFF', // latar layar splash (sama dengan splash native)
  transparent: 'transparent',

  // Lapisan gelap di belakang dialog (scrim).
  scrim: 'rgba(0,0,0,0.6)',

  // Turunan palet dengan alpha.
  badSoft: 'rgba(215,25,47,0.15)', // bad 15%: tombol hapus baris jurnal
  borderSoft: 'rgba(74,46,89,0.4)', // border 40%: pemisah menu Reports
  primarySoft: 'rgba(82,51,99,0.1)', // primary 10%: latar ikon kartu Bento
  mutedHairline: 'rgba(156,143,166,0.15)', // textMuted 15%: garis tipis Home

  // Efek kaca (putih transparan) pada kartu Home.
  glassHairline: 'rgba(255,255,255,0.06)', // garis tepi tipis kartu dan tombol
  glassFaint: 'rgba(255,255,255,0.08)', // lingkaran dekorasi besar
  glass: 'rgba(255,255,255,0.12)', // dasar ikon kaca
  glassStrong: 'rgba(255,255,255,0.14)', // latar ikon utama kartu Hero
  glassBorder: 'rgba(255,255,255,0.18)', // garis tepi ikon utama kartu Hero
  onHeroMuted: 'rgba(255,255,255,0.75)', // teks sekunder di atas kartu Hero

  // Floating bar Home (HOME-REDESIGN-GUIDE.md, butir 3). Nilai diturunkan dari palet.
  floatingBarBg: '#1E121F', // sama dengan surfaceElevated
  floatingBarBorder: 'rgba(74,46,89,0.4)', // border 40%
  floatingCenterBg: '#523363', // sama dengan primary
  floatingCenterRing: '#0A0A0A', // sama dengan background: cincin pemisah tombol tengah dan bar

  // Gradasi kartu Hero: primary, heroGradientMid, primary (sama dengan HomeScreen.kt).
  heroGradientMid: '#1E3A5F',

  // Pil status koneksi di Home (sama dengan HomeScreen.kt untuk teks dan titik).
  statusConnectedBg: '#DCFCE7',
  statusConnectedBorder: 'rgba(134,239,172,0.5)',
  statusConnectedDot: '#16A34A',
  statusConnectedText: '#15803D',
  statusWakingBg: '#FFF8E1',
  statusWakingBorder: '#FFE082',
  statusWakingDot: '#FFC107',
  statusWakingText: '#8D6E00',
} as const;

// Catatan: chip Periods menurunkan latar dari warna palet dengan sufiks alpha heksadesimal
// (`${tint}26`, sekitar 15%); tidak ada warna baru di luar daftar di atas.
