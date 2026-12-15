import { useCallback, useRef, useState } from 'react';
import { useFocusEffect } from '@react-navigation/native';
import { AppLogger } from '../crashlog/appLogger';
import { dbConnectionManager } from '../data/dbConnectionManager';
import { SessionExpiredError } from '../network/sessionExpiredHandler';
import { SingleFlight } from '../network/singleFlight';
import { safeBody } from '../network/safeBody';
import { useSnackbar } from '../ui/components/SnackbarHost';
import {
  periodsApi,
  type CreatePeriodRequest,
  type OpenPeriodInfoResponse,
  type Period,
  type PeriodsResponse,
  type SimpleApiResponse,
} from './periodsApi';

const TAG = 'PeriodsViewModel';

function errorText(error: unknown, fallback: string): string {
  return error instanceof Error && error.message ? error.message : fallback;
}

// Backend membalas dua bentuk: {success, message} (hasil service) atau ProblemDetails
// FluentValidation {title, errors: {Field: [msg]}} untuk HTTP 400. Keduanya dibaca di sini.
async function parseOpenResult(response: Response): Promise<{ success: boolean; message: string }> {
  let json: { success?: boolean; message?: string | null; title?: string | null; errors?: Record<string, string[]> } | null = null;
  try {
    json = JSON.parse(await response.text());
  } catch {
    json = null;
  }
  const success = response.ok && json?.success !== false;
  const firstError = json?.errors ? Object.values(json.errors)[0]?.[0] : undefined;
  const message = [json?.message, firstError, json?.title].find((m) => typeof m === 'string' && m.trim().length > 0);
  return {
    success,
    message: message ?? (success ? 'Period opened.' : `Failed to open period (HTTP ${response.status}).`),
  };
}

// Padanan PeriodsViewModel.kt.
export function usePeriods() {
  const [periods, setPeriods] = useState<Period[]>([]);
  const [selectedPeriodId, setSelectedPeriodId] = useState<number | null>(null);
  // Tidak null berarti dialog "Open New Period" tampil.
  const [openPeriodInfo, setOpenPeriodInfo] = useState<OpenPeriodInfoResponse | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const { showSnackbar } = useSnackbar();
  const flight = useRef(new SingleFlight()).current;

  // force false: diabaikan bila pemuatan sebelumnya masih berjalan. force true: dipakai
  // setelah data berubah (open, select, close); request lama dibatalkan.
  const load = useCallback(
    (force = false) => {
      flight.launch(async (signal) => {
        try {
          const body = await safeBody<PeriodsResponse>(await periodsApi.list());
          if (signal.aborted) return;
          setPeriods(body.periods ?? []);
          setSelectedPeriodId(body.selectedPeriodId ?? null);
          // Request terbukti berhasil: server Render sudah bangun.
          dbConnectionManager.markConnected();
        } catch (error) {
          if (error instanceof SessionExpiredError || signal.aborted) return;
          AppLogger.error(TAG, 'Error tertangkap', error);
          setPeriods([]);
          showSnackbar('Gagal memuat periode. Periksa koneksi atau coba lagi.');
        }
      }, force);
    },
    [flight, showSnackbar],
  );

  // Dimuat saat layar fokus, sehingga perubahan dari layar lain ikut terlihat.
  useFocusEffect(
    useCallback(() => {
      load();
    }, [load]),
  );

  const openNewPeriodDialog = useCallback(async () => {
    try {
      setOpenPeriodInfo(await safeBody<OpenPeriodInfoResponse>(await periodsApi.openInfo()));
    } catch (error) {
      if (error instanceof SessionExpiredError) return;
      AppLogger.error(TAG, 'Error tertangkap', error);
      showSnackbar(errorText(error, 'Network error.'));
    }
  }, [showSnackbar]);

  const dismissOpenPeriodDialog = useCallback(() => setOpenPeriodInfo(null), []);

  const open = useCallback(
    async (request: CreatePeriodRequest) => {
      if (isSubmitting) return;
      setIsSubmitting(true);
      try {
        const { success, message } = await parseOpenResult(await periodsApi.open(request));
        showSnackbar(message);
        if (success) {
          setOpenPeriodInfo(null);
          load(true);
        }
      } catch (error) {
        if (error instanceof SessionExpiredError) return;
        AppLogger.error(TAG, 'Error tertangkap', error);
        showSnackbar(errorText(error, 'Network error.'));
      } finally {
        setIsSubmitting(false);
      }
    },
    [isSubmitting, load, showSnackbar],
  );

  // Menandai periode yang sedang dilihat. Dashboard, Journal, dan Laporan mengikuti periode
  // IsSelected, bukan menerima periodId sebagai parameter.
  const select = useCallback(
    async (id: number) => {
      try {
        const response = await periodsApi.select(id);
        const body = await safeBody<SimpleApiResponse>(response);
        if (response.ok && body.success) load(true);
        else showSnackbar(body.message?.trim() || `Failed to switch period (HTTP ${response.status}).`);
      } catch (error) {
        if (error instanceof SessionExpiredError) return;
        AppLogger.error(TAG, 'Error tertangkap', error);
        showSnackbar(errorText(error, 'Network error.'));
      }
    },
    [load, showSnackbar],
  );

  const close = useCallback(
    async (id: number) => {
      try {
        const body = await safeBody<SimpleApiResponse>(await periodsApi.close(id));
        if (body.message?.trim()) showSnackbar(body.message);
        load(true);
      } catch (error) {
        if (error instanceof SessionExpiredError) return;
        AppLogger.error(TAG, 'Error tertangkap', error);
        showSnackbar(errorText(error, 'Network error.'));
      }
    },
    [load, showSnackbar],
  );

  return { periods, selectedPeriodId, openPeriodInfo, isSubmitting, openNewPeriodDialog, dismissOpenPeriodDialog, open, select, close };
}
