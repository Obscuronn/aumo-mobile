import { AppLogger } from '../crashlog/appLogger';
import { ApiError, buildUrl, type Method, NETWORK_TIMEOUT_MS, type RequestOptions } from './apiTypes';
import { healthColdStartGuard } from './healthColdStartGuard';
import { SessionExpiredError, sessionExpiredHandler } from './sessionExpiredHandler';
import { sessionManager } from './sessionManager';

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
