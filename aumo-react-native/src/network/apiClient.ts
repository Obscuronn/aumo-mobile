import { AppLogger } from '../crashlog/appLogger';
import { ApiError, buildUrl, type Method, NETWORK_TIMEOUT_MS, type RequestOptions } from './apiTypes';
import { healthColdStartGuard } from './healthColdStartGuard';
import { SessionExpiredError, sessionExpiredHandler } from './sessionExpiredHandler';
import { sessionManager } from './sessionManager';
import { SnackbarDuration, snackbar } from '../ui/components/SnackbarHost';

export { ApiError, BASE_URL, type RequestOptions } from './apiTypes';

async function send(method: Method, path: string, options: RequestOptions): Promise<Response> {
  const headers: Record<string, string> = { Accept: 'application/json' };
  if (options.body !== undefined) {
    headers['Content-Type'] = 'application/json';
  }
  // Setiap request menyertakan token bila sesi aktif (padanan AuthPlugin).
  if (sessionManager.isLoggedIn()) {
    headers.Authorization = `Bearer ${sessionManager.token}`;
  }

  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), NETWORK_TIMEOUT_MS);
  try {
    return await fetch(buildUrl(path, options.query), {
      method,
      headers,
      body: options.body !== undefined ? JSON.stringify(options.body) : undefined,
      signal: controller.signal,
    });
  } catch (error) {
    if (error instanceof ApiError) throw error;
    if (controller.signal.aborted) {
      throw new ApiError('Server tidak merespons. Silakan coba lagi.');
    }
    throw new ApiError('Tidak dapat terhubung ke server. Periksa koneksi internet Anda.');
  } finally {
    clearTimeout(timer);
  }
}

// Toast HTTP 429 dibatasi agar tidak berulang selama retry latar belakang (heartbeat).
const RATE_LIMIT_TOAST_INTERVAL_MS = 30_000;
let lastRateLimitToastAt = 0;

function notifyRateLimited(response: Response): void {
  const now = Date.now();
  if (now - lastRateLimitToastAt < RATE_LIMIT_TOAST_INTERVAL_MS) return;
  lastRateLimitToastAt = now;
  const seconds = Number.parseInt(response.headers.get('Retry-After') ?? '', 10);
  const wait = Number.isNaN(seconds) || seconds <= 0 ? 'beberapa saat' : `${seconds} detik`;
  snackbar.showSnackbar(`Terlalu banyak permintaan ke server. Mohon jeda ${wait}, lalu coba lagi.`, SnackbarDuration.short);
}

function logHttpError(method: Method, path: string, status: number): void {
  if (healthColdStartGuard.shouldSuppressError(path, status)) return;
  if (status >= 500) {
    healthColdStartGuard.reportFailure(method, path, status);
    return;
  }
  AppLogger.warn('HTTP', `${method} ${path} -> ${status}`);
}

// Respons 401 di endpoint selain login berarti token tidak berlaku lagi: sesi dibersihkan,
// pengguna diarahkan ke Login, dan pemanggil dihentikan dengan SessionExpiredError.
async function request(method: Method, path: string, options: RequestOptions = {}): Promise<Response> {
  const response = await send(method, path, options);
  healthColdStartGuard.onSuccess(response.ok ? path : '');
  // Hanya method, path, dan status: tanpa query, body, atau token (padanan ApiClient.kt).
  if (response.status >= 400) {
    logHttpError(method, path, response.status);
  }
  if (response.status === 429) notifyRateLimited(response);
  if (sessionExpiredHandler.isSessionExpiry(response.status, path)) {
    sessionExpiredHandler.handle();
    throw new SessionExpiredError();
  }
  return response;
}

export const apiClient = {
  request,
  get: (path: string, query?: RequestOptions['query']) => request('GET', path, { query }),
  post: (path: string, body?: unknown) => request('POST', path, { body }),
  put: (path: string, body?: unknown) => request('PUT', path, { body }),
  patch: (path: string, body?: unknown) => request('PATCH', path, { body }),
  delete: (path: string) => request('DELETE', path),
};
