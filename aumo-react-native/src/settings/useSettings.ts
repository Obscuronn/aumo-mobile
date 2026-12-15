import { useCallback, useEffect, useState } from 'react';
import * as Application from 'expo-application';
import { performLogout } from '../auth/logout';
import { AppLogger } from '../crashlog/appLogger';
import { appUpdateService } from '../update/appUpdateService';

// Padanan state SettingsActivity.kt: sakelar Auto-Update (disimpan lewat appUpdateService),
// versi aplikasi, dan aksi Logout.
export function useSettings() {
  const [autoUpdateEnabled, setAutoUpdateEnabledState] = useState(true);
  const [isLoggingOut, setIsLoggingOut] = useState(false);

  useEffect(() => {
    let active = true;
    appUpdateService.isAutoUpdateEnabled().then((enabled) => {
      if (active) setAutoUpdateEnabledState(enabled);
    });
    return () => {
      active = false;
    };
  }, []);

  const setAutoUpdateEnabled = useCallback((enabled: boolean) => {
    setAutoUpdateEnabledState(enabled);
    appUpdateService.setAutoUpdateEnabled(enabled).catch((error) => {
      AppLogger.error('SettingsViewModel', 'Gagal menyimpan sakelar Auto-Update', error);
    });
  }, []);

  const logout = useCallback(async () => {
    if (isLoggingOut) return;
    setIsLoggingOut(true);
    try {
      await performLogout();
    } finally {
      setIsLoggingOut(false);
    }
  }, [isLoggingOut]);

  const versionLabel = `Versi ${Application.nativeApplicationVersion ?? '-'} (${Application.nativeBuildVersion ?? '-'})`;

  return { autoUpdateEnabled, setAutoUpdateEnabled, logout, isLoggingOut, versionLabel };
}
