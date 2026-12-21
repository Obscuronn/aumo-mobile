import React, { useState } from 'react';
import { Switch, Text, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import type { RootStackParamList } from '../navigation/routes';
import { AumoButton } from '../ui/components/AumoButton';
import { ConfirmDialog } from '../ui/components/ConfirmDialog';
import { ScreenTopBar } from '../ui/components/ScreenTopBar';
import { useTheme } from '../ui/theme/ThemeProvider';
import { useSettings } from './useSettings';

type Props = NativeStackScreenProps<RootStackParamList, 'Settings'>;

// Padanan SettingsScreen.kt: sakelar Perbarui Otomatis, tombol Lihat Log (route CrashLog),
// tombol Logout dengan konfirmasi, dan footer versi.
export function SettingsScreen({ navigation }: Props) {
  const { colors, typography, dimens } = useTheme();
  const insets = useSafeAreaInsets();
  const { autoUpdateEnabled, setAutoUpdateEnabled, logout, isLoggingOut, versionLabel } = useSettings();
  const [confirmingLogout, setConfirmingLogout] = useState(false);

  return (
    <View style={{ flex: 1, backgroundColor: colors.background }}>
      <ScreenTopBar title="Pengaturan" onBack={() => navigation.goBack()} />
      <View style={{ flex: 1, padding: dimens.spacingLarge, paddingBottom: dimens.spacingLarge + insets.bottom }}>
        <View style={{ flex: 1 }}>
          <View style={{ flexDirection: 'row', alignItems: 'center', paddingVertical: dimens.spacingLarge }}>
            <Text style={[typography.bodyMedium, { flex: 1, color: colors.textPrimary }]}>Perbarui Otomatis</Text>
            <Switch
              value={autoUpdateEnabled}
              onValueChange={setAutoUpdateEnabled}
              trackColor={{ false: colors.surfaceElevated, true: colors.primary }}
              thumbColor={colors.white}
            />
          </View>

          <AumoButton
            label="Lihat Log"
            color={colors.surface}
            onPress={() => navigation.navigate('CrashLog')}
            style={{ marginTop: dimens.spacingLarge }}
          />
          <AumoButton
            label="Logout"
            color={colors.bad}
            loading={isLoggingOut}
            onPress={() => setConfirmingLogout(true)}
            style={{ marginTop: 24 }}
          />
        </View>

        <View style={{ alignItems: 'center', paddingTop: dimens.spacingLarge }}>
          <View style={{ alignSelf: 'stretch', height: 1, backgroundColor: colors.border }} />
          <Text style={[typography.labelSmall, { color: colors.textMuted, marginTop: dimens.spacingSmall }]}>
            {versionLabel}
          </Text>
          <Text style={[typography.labelSmall, { color: colors.textMuted, marginTop: dimens.spacingSmall }]}>
            {'\u00A9 2026 Obscuronn'}
          </Text>
        </View>
      </View>

      {confirmingLogout && (
        <ConfirmDialog
          title="Logout?"
          message="Anda akan keluar dari akun ini dan sesi tersimpan akan dihapus."
          confirmText="Logout"
          dismissText="Batal"
          confirmColor={colors.bad}
          onConfirm={() => {
            setConfirmingLogout(false);
            logout();
          }}
          onDismiss={() => setConfirmingLogout(false)}
        />
      )}
    </View>
  );
}
