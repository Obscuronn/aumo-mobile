import { AppLogger } from '../crashlog/appLogger';

// Render free-tier bisa cold start 30-60 detik.
const COLD_START_GRACE_MS = 60_000;
const HEALTH_PATH = '/api/v1/health';
const GATEWAY_STATUSES = new Set([502, 503, 504]);

let coldStartSince: number | null = null;

export const healthColdStartGuard = {
  onSuccess(path: string): void {
    if (path === HEALTH_PATH) {
      coldStartSince = null;
    }
  },

  shouldSuppressError(path: string, status: number): boolean {
    if (path !== HEALTH_PATH || !GATEWAY_STATUSES.has(status)) {
      return false;
    }
    coldStartSince ??= Date.now();
    return Date.now() - coldStartSince < COLD_START_GRACE_MS;
  },

  reportFailure(method: string, path: string, status: number): void {
    AppLogger.error('HTTP', `${method} ${path} -> ${status}`);
  },
};
