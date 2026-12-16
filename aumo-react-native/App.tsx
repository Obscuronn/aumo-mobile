import React from 'react';
import { StatusBar } from 'expo-status-bar';
import * as NativeSplash from 'expo-splash-screen';
import { ThemeProvider } from './src/ui/theme/ThemeProvider';
import { AppNavigator } from './src/navigation/AppNavigator';
import { SnackbarHost } from './src/ui/components/SnackbarHost';
import { installCrashLogHandler } from './src/crashlog/installCrashLogHandler';
import { UpdatePromptHost } from './src/update/UpdatePromptHost';

// Padanan AumoApplication.onCreate: galat JavaScript yang tidak tertangani dicatat ke log.
installCrashLogHandler();

// Splash native (putih) ditahan sampai Splash JS selesai digambar, sehingga tidak ada
// celah latar window gelap di antara keduanya. SplashScreen.tsx memanggil hideAsync.
NativeSplash.preventAutoHideAsync().catch(() => {});

// Akar aplikasi: tema membungkus navigasi, host snackbar berada paling atas.
export default function App() {
  return (
    <ThemeProvider>
      <StatusBar style="light" />
      <AppNavigator />
      <SnackbarHost />
      <UpdatePromptHost />
    </ThemeProvider>
  );
}
