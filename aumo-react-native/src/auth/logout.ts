import { dbConnectionManager } from '../data/dbConnectionManager';
import { navigationRef } from '../navigation/navigationRef';
import { sessionManager } from '../network/sessionManager';
import { sessionStore } from '../network/sessionStore';
import { authApi } from './authApi';

// Padanan LogoutActivity.kt. JWT bersifat stateless di sisi server: panggilan logout hanya
// formalitas (mencatat aktivitas), sesi berakhir begitu token dihapus. Fire-and-forget:
// request dikirim lebih dulu agar header Authorization masih memuat token, lalu sesi
// dibersihkan tanpa menunggu hasilnya.
export async function performLogout(): Promise<void> {
  authApi.logout().catch(() => {
    // Gagal atau 401 tidak menghalangi pengguna keluar.
  });

  sessionManager.clear();
  dbConnectionManager.stopHeartbeat();
  // Hapus juga sesi terenkripsi ("Ingat saya" dan biometrik); tanpa ini Splash akan
  // memulihkan sesi lama walau pengguna sudah keluar.
  try {
    await sessionStore.clear();
  } catch {
    // Gagal menghapus penyimpanan tidak boleh menghalangi kembali ke Login.
  }

  if (navigationRef.isReady()) {
    // Hapus seluruh riwayat layar, padanan FLAG_ACTIVITY_CLEAR_TASK.
    navigationRef.resetRoot({ index: 0, routes: [{ name: 'Login' }] });
  }
}
