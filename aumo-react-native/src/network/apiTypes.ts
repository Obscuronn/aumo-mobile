export const BASE_URL = 'https://aumo.onrender.com';

// Render free-tier bisa cold start 30-60 detik. Timeout bawaan terlalu pendek,
// request keburu dianggap gagal padahal server masih booting.
export const NETWORK_TIMEOUT_MS = 45_000;

// Galat seragam untuk semua kegagalan jaringan, timeout, dan response tidak valid.
// Status HTTP 4xx/5xx TIDAK melempar galat: pemanggil memeriksa response.status
// dan membaca body galat, sama seperti expectSuccess = false di ApiClient.kt.
export class ApiError extends Error {
  readonly status?: number;

  constructor(message: string, status?: number) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
  }
}

export type Method = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';
export type QueryValue = string | number | boolean | null | undefined;

export type RequestOptions = {
  query?: Record<string, QueryValue>;
  body?: unknown;
};

export function buildUrl(path: string, query?: RequestOptions['query']): string {
  if (!path.startsWith('/')) {
    throw new ApiError(`Path harus diawali "/": ${path}`);
  }
  const pairs = Object.entries(query ?? {})
    .filter(([, value]) => value !== undefined && value !== null)
    .map(([key, value]) => `${encodeURIComponent(key)}=${encodeURIComponent(String(value))}`);
  return `${BASE_URL}${path}${pairs.length > 0 ? `?${pairs.join('&')}` : ''}`;
}
