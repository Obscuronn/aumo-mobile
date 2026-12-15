import { useSyncExternalStore } from 'react';

// Satu-satunya sumber kebenaran status koneksi ke backend Render. Tidak terikat layar
// mana pun: modul ini hidup selama proses aplikasi hidup, termasuk heartbeat-nya, agar
// indikator selalu mencerminkan kondisi server walau pengguna berada di layar lain.
// Padanan DbConnectionManager.kt.

// Jeda antar percobaan ulang saat server masih cold start atau heartbeat gagal.
const RETRY_DELAY_MS = 3_000;

// Render menidurkan server free-tier setelah ~15 menit tanpa traffic. Heartbeat jalan
// tiap 10 menit (margin 5 menit) agar server tidak sempat idle selama app berjalan.
const HEARTBEAT_INTERVAL_MS = 10 * 60 * 1000;

type PingDb = () => Promise<void>;

let connected = false;
let heartbeatStarted = false;
// Naik setiap heartbeat dihentikan; loop lama berhenti begitu generasinya tidak cocok.
let heartbeatGeneration = 0;
const subscribers = new Set<() => void>();

function setConnected(value: boolean): void {
  if (connected === value) return;
  connected = value;
  subscribers.forEach((notify) => notify());
}

const delay = (ms: number) => new Promise<void>((resolve) => setTimeout(resolve, ms));

// Mencoba ulang tanpa batas sampai ping berhasil, agar status "menyambung" benar-benar
// berarti masih mencoba, bukan sudah menyerah. Hijau hanya setelah respons resmi diterima.
async function connectWithRetry(onPingDb: PingDb, isCancelled: () => boolean = () => false): Promise<void> {
  for (;;) {
    if (isCancelled()) return;
    setConnected(false);
    try {
      await onPingDb();
      if (isCancelled()) return;
      setConnected(true);
      return;
    } catch {
      await delay(RETRY_DELAY_MS);
    }
  }
}

export const dbConnectionManager = {
  isConnected: (): boolean => connected,

  subscribe(listener: () => void): () => void {
    subscribers.add(listener);
    return () => subscribers.delete(listener);
  },

  // Memastikan koneksi aktif saat pertama dipanggil. Bila sudah terhubung, tidak ping ulang.
  async ensureConnected(onPingDb: PingDb): Promise<void> {
    if (connected) return;
    await connectWithRetry(onPingDb);
  },

  // Heartbeat berkala sekali per proses aplikasi. Aman dipanggil berulang: heartbeat
  // yang sudah berjalan tidak diduplikasi. Memakai loop async (bukan setInterval) agar
  // siklus tidak pernah tumpang tindih saat ping lambat.
  startHeartbeat(onPingDb: PingDb): void {
    if (heartbeatStarted) return;
    heartbeatStarted = true;
    const generation = ++heartbeatGeneration;
    const isCancelled = () => generation !== heartbeatGeneration;
    (async () => {
      for (;;) {
        await delay(HEARTBEAT_INTERVAL_MS);
        if (isCancelled()) return;
        await connectWithRetry(onPingDb, isCancelled);
      }
    })();
  },

  // Dipanggil saat Logout agar heartbeat tidak terus mengirim ping tanpa sesi. Home
  // memulai heartbeat lagi setelah pengguna masuk kembali.
  stopHeartbeat(): void {
    heartbeatStarted = false;
    heartbeatGeneration++;
  },

  // Panggil begitu sebuah request ke backend terbukti berhasil.
  markConnected: (): void => setConnected(true),

  // Panggil saat terjadi kegagalan jaringan atau timeout.
  setDisconnected: (): void => setConnected(false),
};

// Hook untuk indikator koneksi di layar.
export function useDbConnected(): boolean {
  return useSyncExternalStore(dbConnectionManager.subscribe, dbConnectionManager.isConnected);
}
