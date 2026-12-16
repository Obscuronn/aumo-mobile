import { useSyncExternalStore } from 'react';
import { AppState, type AppStateStatus, type NativeEventSubscription } from 'react-native';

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
// Waktu terakhir server terbukti merespons. Dipakai untuk memutuskan perlu tidaknya ping
// ulang saat app kembali ke latar depan (timer JS berhenti selama app di latar belakang).
let lastOkAt = Date.now();
let appStateSubscription: NativeEventSubscription | null = null;
let resumePinging = false;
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
      lastOkAt = Date.now();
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

    // Timer JS tidak berjalan saat app di latar belakang, sehingga server Render bisa
    // tidur tanpa heartbeat. Begitu app kembali aktif dan sudah lewat satu interval sejak
    // respons terakhir, ping ulang dengan jalur retry yang sama.
    appStateSubscription = AppState.addEventListener('change', (state: AppStateStatus) => {
      if (state !== 'active' || resumePinging) return;
      if (Date.now() - lastOkAt < HEARTBEAT_INTERVAL_MS) return;
      resumePinging = true;
      connectWithRetry(onPingDb, isCancelled).finally(() => {
        resumePinging = false;
      });
    });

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
    appStateSubscription?.remove();
    appStateSubscription = null;
  },

  // Panggil begitu sebuah request ke backend terbukti berhasil.
  markConnected: (): void => {
    lastOkAt = Date.now();
    setConnected(true);
  },

  // Panggil saat terjadi kegagalan jaringan atau timeout.
  setDisconnected: (): void => setConnected(false),
};

// Hook untuk indikator koneksi di layar.
export function useDbConnected(): boolean {
  return useSyncExternalStore(dbConnectionManager.subscribe, dbConnectionManager.isConnected);
}
