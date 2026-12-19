import { AppLogger } from './appLogger';

type GlobalHandler = (error: unknown, isFatal?: boolean) => void;
type ErrorUtilsShape = { getGlobalHandler: () => GlobalHandler; setGlobalHandler: (handler: GlobalHandler) => void };

// Batas tunggu penulisan log crash sebelum handler bawaan dijalankan, agar app tidak
// tertahan bila penyimpanan lambat.
const FATAL_WRITE_TIMEOUT_MS = 1_500;

let installed = false;
let rejectionTrackerInstalled = false;

type RejectionTrackingOptions = { allRejections?: boolean; onUnhandled?: (id: number, error: unknown) => void };

const onUnhandledRejection = (_id: number, error: unknown): void => {
  // Bukan galat fatal: tidak menahan app, cukup dicatat ke log.
  AppLogger.error('CRASH', 'Unhandled promise rejection', error);
};

// Promise rejection yang tidak ditangkap tidak lewat ErrorUtils. Di release, pelacaknya
// mati secara bawaan, jadi dihidupkan di sini: lewat Hermes bila Promise bawaan Hermes
// dipakai, atau lewat pustaka `promise` milik React Native (polyfill Promise RN).
function installRejectionTracker(): void {
  if (rejectionTrackerInstalled) return;
  const options: RejectionTrackingOptions = { allRejections: true, onUnhandled: onUnhandledRejection };
  const hermes = (globalThis as { HermesInternal?: { enablePromiseRejectionTracker?: (o: RejectionTrackingOptions) => void } }).HermesInternal;
  if (hermes?.enablePromiseRejectionTracker) {
    hermes.enablePromiseRejectionTracker(options);
    rejectionTrackerInstalled = true;
    return;
  }
  try {
    // eslint-disable-next-line @typescript-eslint/no-require-imports
    const tracking = require('promise/setimmediate/rejection-tracking') as { enable: (o: RejectionTrackingOptions) => void };
    tracking.enable(options);
    rejectionTrackerInstalled = true;
  } catch (error) {
    AppLogger.warn('CRASH', `Pelacak promise rejection tidak aktif: ${String(error)}`);
  }
}

// Padanan CrashLogHandler.kt + AumoApplication.kt: mencatat galat JavaScript yang tidak
// tertangani lewat AppLogger, lalu meneruskan ke handler bawaan React Native (layar galat
// di debug, penutupan app di release). Dipanggil satu kali saat app dimulai.
export function installCrashLogHandler(): void {
  const errorUtils = (globalThis as { ErrorUtils?: ErrorUtilsShape }).ErrorUtils;
  if (installed || !errorUtils) return;
  installed = true;
  installRejectionTracker();

  const previous = errorUtils.getGlobalHandler();
  errorUtils.setGlobalHandler((error, isFatal) => {
    const label = isFatal ? 'Uncaught exception (fatal)' : 'Uncaught exception';
    const written = AppLogger.fatal('CRASH', label, error);
    const timeout = new Promise<void>((resolve) => setTimeout(resolve, FATAL_WRITE_TIMEOUT_MS));
    Promise.race([written, timeout]).finally(() => previous?.(error, isFatal));
  });
}
