import { useCallback, useEffect, useRef, useState } from 'react';
import { AppLogger } from '../crashlog/appLogger';
import { dbConnectionManager } from '../data/dbConnectionManager';
import { SessionExpiredError } from '../network/sessionExpiredHandler';
import { SingleFlight } from '../network/singleFlight';
import { safeBody } from '../network/safeBody';
import { useSnackbar } from '../ui/components/SnackbarHost';
import {
  coaApi,
  type Account,
  type AccountRequest,
  type AccountsResponse,
  type SimpleApiResponse,
  type UpdateAccountRequest,
} from './coaApi';

const TAG = 'CoaViewModel';
// Jeda ketikan sebelum pencarian dikirim, agar server Render kecil tidak dibanjiri request.
const SEARCH_DEBOUNCE_MS = 300;

// Padanan CoaViewModel.kt. Pencarian memakai replace = true: request lama dibatalkan agar
// hasil basi tidak menimpa hasil terbaru.
export function useCoa() {
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [searchQuery, setSearchQuery] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const { showSnackbar } = useSnackbar();
  const flight = useRef(new SingleFlight()).current;
  const queryRef = useRef('');
  queryRef.current = searchQuery;

  const load = useCallback(
    (search: string) => {
      flight.launch(async (signal) => {
        setIsLoading(true);
        try {
          const trimmed = search.trim();
          const body = await safeBody<AccountsResponse>(await coaApi.list(trimmed.length > 0 ? trimmed : null));
          if (signal.aborted) return;
          setAccounts(body.accounts ?? []);
          dbConnectionManager.markConnected();
        } catch (error) {
          if (error instanceof SessionExpiredError || signal.aborted) return;
          AppLogger.error(TAG, 'Error tertangkap', error);
          setAccounts([]);
          showSnackbar('Gagal memuat akun. Periksa koneksi atau coba lagi.');
        } finally {
          if (!signal.aborted) setIsLoading(false);
        }
      }, true);
    },
    [flight, showSnackbar],
  );

  // Muatan pertama langsung; perubahan kata kunci berikutnya ditunda sebentar.
  const firstLoad = useRef(true);
  useEffect(() => {
    if (firstLoad.current) {
      firstLoad.current = false;
      load(searchQuery);
      return;
    }
    const timer = setTimeout(() => load(searchQuery), SEARCH_DEBOUNCE_MS);
    return () => clearTimeout(timer);
  }, [searchQuery, load]);

  // Mengembalikan true bila backend menerima perubahan.
  const submit = useCallback(
    async (call: () => Promise<Response>, successMessage: string): Promise<boolean> => {
      if (isSubmitting) return false;
      setIsSubmitting(true);
      try {
        const response = await call();
        const body = await safeBody<SimpleApiResponse>(response);
        if (response.ok && body.success) {
          showSnackbar(successMessage);
          load(queryRef.current);
          return true;
        }
        showSnackbar(body.message?.trim() || `Gagal memproses permintaan (${response.status}).`);
        return false;
      } catch (error) {
        if (error instanceof SessionExpiredError) return false;
        AppLogger.error(TAG, 'Error tertangkap', error);
        showSnackbar(error instanceof Error && error.message ? error.message : 'Koneksi gagal');
        return false;
      } finally {
        setIsSubmitting(false);
      }
    },
    [isSubmitting, load, showSnackbar],
  );

  const create = useCallback(
    (request: AccountRequest) => submit(() => coaApi.create(request), 'Akun ditambahkan.'),
    [submit],
  );
  const update = useCallback(
    (id: number, request: UpdateAccountRequest) => submit(() => coaApi.update(id, request), 'Akun diperbarui.'),
    [submit],
  );
  // Backend MENOLAK hapus bila akun sudah punya baris jurnal (400, pesan menyuruh
  // menonaktifkan akun lewat Edit); pesan itu diteruskan apa adanya ke snackbar.
  const remove = useCallback((id: number) => submit(() => coaApi.remove(id), 'Akun dihapus.'), [submit]);

  return { accounts, searchQuery, setSearchQuery, isLoading, isSubmitting, create, update, remove };
}
