import { useCallback, useRef, useState } from 'react';
import { useFocusEffect } from '@react-navigation/native';
import { AppLogger } from '../crashlog/appLogger';
import { safeBody } from '../network/safeBody';
import { SingleFlight } from '../network/singleFlight';
import { dashboardApi, type DashboardSummary } from './dashboardApi';

export type DashboardState = {
  summary: DashboardSummary | null;
  // true bila request terakhir gagal (jaringan atau server), berbeda dari periode kosong.
  failed: boolean;
  loading: boolean;
  reload: () => void;
};

// Padanan DashboardViewModel.kt + onResume. Data dimuat ulang setiap layar kembali
// fokus: periode aktif bisa berubah dari halaman Periode tanpa layar ini dibuat ulang.
// Butir 48: keadaan galat dipisahkan dari keadaan tanpa periode.
export function useDashboard(): DashboardState {
  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [failed, setFailed] = useState(false);
  const [loading, setLoading] = useState(true);
  const flight = useRef(new SingleFlight()).current;

  const load = useCallback(() => {
    setLoading(true);
    flight.launch(async (signal) => {
      let next: DashboardSummary | null = null;
      let error = false;
      try {
        next = await safeBody<DashboardSummary>(await dashboardApi.getSummary());
      } catch (e) {
        AppLogger.error('useDashboard', 'Error tertangkap', e);
        // Sesi berakhir ditangani sessionExpiredHandler; galat lain menampilkan pesan galat.
        error = true;
      }
      if (signal.aborted) return;
      setSummary(next);
      setFailed(error);
      setLoading(false);
    });
  }, [flight]);

  useFocusEffect(load);
  return { summary, failed, loading, reload: load };
}
