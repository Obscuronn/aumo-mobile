import { useSyncExternalStore } from 'react';
import { AppState, type AppStateStatus, type NativeEventSubscription } from 'react-native';

// Satu-satunya sumber kebenaran status koneksi ke backend Render. Tidak terikat layar
// mana pun: modul ini hidup selama proses aplikasi hidup, termasuk heartbeat-nya, agar
// indikator selalu mencerminkan kondisi server walau pengguna berada di layar lain.
// Padanan DbConnectionManager.kt.

// Jeda percobaan ulang saat server masih cold start atau heartbeat gagal: mulai dari 3 detik,
// berlipat dua tiap kegagalan beruntun, dibatasi 60 detik (cold start Render 30-60 detik).
// Backoff menjaga app tidak membanjiri backend sehingga terkena pembatasan laju (HTTP 429).
const RETRY_BASE_DELAY_MS = 3_000;
const RETRY_MAX_DELAY_MS = 60_000;
const RETRY_JITTER_MS = 1_000;
// Batas atas Retry-After yang dihormati, agar nilai aneh dari server tidak membekukan app.
const RETRY_AFTER_MAX_MS = 5 * 60 * 1000;

// Dilempar pemanggil ping saat server meminta app menunggu (HTTP 429 dengan Retry-After).
export class RetryAfterError extends Error {
  readonly retryAfterMs: number;
  constructor(message: string, retryAfterMs: number) {
    super(message);
    this.name = 'RetryAfterError';
    this.retryAfterMs = Math.min(Math.max(retryAfterMs, 0), RETRY_AFTER_MAX_MS);
  }
}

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
// Satu rangkaian percobaan sekaligus: ensureConnected, heartbeat, dan kembalinya app ke
// latar depan berbagi rangkaian yang sama, bukan menjalankan loop retry sendiri-sendiri.
let connecting: Promise<void> | null = null;
const subscribers = new Set<() => void>();

function setConnected(value: boolean): void {
  if (connected === value) return;
  connected = value;
  subscribers.forEach((notify) => notify());
}

const delay = (ms: number) => new Promise<void>((resolve) => setTimeout(resolve, ms));

// Mencoba ulang tanpa batas sampai ping berhasil, agar status "menyambung" benar-benar
// berarti masih mencoba, bukan sudah menyerah. Hijau hanya setelah respons resmi diterima.
async function retryLoop(onPingDb: PingDb, isCancelled: () => boolean): Promise<void> {
  let failures = 0;
  for (;;) {
    if (isCancelled()) return;
    setConnected(false);
    try {
      await onPingDb();
      if (isCancelled()) return;
      lastOkAt = Date.now();
      setConnected(true);
      return;
    } catch (error) {
      const backoff = Math.min(RETRY_BASE_DELAY_MS * 2 ** failures, RETRY_MAX_DELAY_MS);
      const serverWait = error instanceof RetryAfterError ? error.retryAfterMs : 0;
      failures += 1;
      await delay(Math.max(backoff, serverWait) + Math.random() * RETRY_JITTER_MS);
    }
  }
}

function connectWithRetry(onPingDb: PingDb, isCancelled: () => boolean = () => false): Promise<void> {
  if (connecting) return connecting;
  connecting = retryLoop(onPingDb, isCancelled).finally(() => {
    connecting = null;
  });
  return connecting;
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
