import { RetryAfterError } from '../data/dbConnectionManager';
import { apiClient } from '../network/apiClient';

// Ping ke /api/v1/health (anonim, ringan, ikut mengecek database), bukan ke /periods
// yang butuh login dan mengunduh seluruh daftar periode. Status non-2xx WAJIB dianggap
// gagal: apiClient tidak melempar galat untuk 4xx/5xx, jadi 502/503 atau halaman HTML
// gateway Render saat cold start tidak melempar sendiri. Tanpa pemeriksaan ini
// indikator hijau padahal server belum siap. Galat dibiarkan naik ke
// dbConnectionManager untuk di-retry.
export async function pingBackend(): Promise<void> {
  const response = await apiClient.get('/api/v1/health');
  if (response.status === 429) {
    // Retry-After berisi detik; bila tidak ada atau bukan angka, backoff biasa yang berlaku.
    const seconds = Number.parseInt(response.headers.get('Retry-After') ?? '', 10);
    throw new RetryAfterError('Health check ditolak (HTTP 429)', Number.isNaN(seconds) ? 0 : seconds * 1000);
  }
  if (!response.ok) {
    throw new Error(`Health check gagal (HTTP ${response.status})`);
  }
}
