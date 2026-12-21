import React, { useState } from 'react';
import { FlatList, Pressable, Text, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import type { RootStackParamList } from '../navigation/routes';
import { AumoButton } from '../ui/components/AumoButton';
import { ConfirmDialog } from '../ui/components/ConfirmDialog';
import { ScreenTopBar } from '../ui/components/ScreenTopBar';
import { TablerIcon } from '../ui/components/TablerIcon';
import type { TablerIconName } from '../ui/icons/TablerIcons';
import { AumoFontFamily } from '../ui/theme/fonts';
import { useTheme } from '../ui/theme/ThemeProvider';
import { OpenPeriodDialog } from './OpenPeriodDialog';
import type { Period } from './periodsApi';
import { usePeriods } from './usePeriods';

type Props = NativeStackScreenProps<RootStackParamList, 'Periods'>;

// Padanan PeriodsActivity.kt + PeriodsScreen.kt.
export function PeriodsScreen({ navigation }: Props) {
  const { colors, typography, dimens } = useTheme();
  const insets = useSafeAreaInsets();
  const { periods, selectedPeriodId, openPeriodInfo, isSubmitting, openNewPeriodDialog, dismissOpenPeriodDialog, open, select, close } =
    usePeriods();
  const [pendingClose, setPendingClose] = useState<Period | null>(null);
  const bold = { fontFamily: AumoFontFamily.bold };

  const chip = (icon: TablerIconName, label: string, tint: string, onPress: () => void) => (
    <Pressable
      onPress={onPress}
      accessibilityRole="button"
      style={{ flexDirection: 'row', alignItems: 'center', padding: dimens.spacingSmall, borderRadius: 8, backgroundColor: `${tint}26` }}
    >
      <TablerIcon name={icon} size={14} color={tint} />
      <Text style={[typography.labelSmall, bold, { color: tint, marginLeft: dimens.spacingSmall }]}>{label}</Text>
    </Pressable>
  );

  const card = (period: Period) => {
    const isSelected = period.id === selectedPeriodId;
    return (
      <View
        style={{
          padding: dimens.spacingLarge,
          borderRadius: 12,
          borderWidth: 1,
          borderColor: isSelected ? colors.primary : colors.surfaceElevated,
          backgroundColor: colors.surface,
        }}
      >
        <View style={{ flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between' }}>
          <Text style={[typography.titleMedium, bold, { color: colors.textPrimary }]}>{period.periodName}</Text>
          <View style={{ padding: dimens.spacingSmall, borderRadius: 6, backgroundColor: period.isClosed ? colors.bad : colors.good }}>
            <Text style={[typography.labelSmall, bold, { color: colors.white }]}>{period.isClosed ? 'Closed' : 'Open'}</Text>
          </View>
        </View>
        <Text style={[typography.bodySmall, { color: colors.textSecondary, marginTop: dimens.spacingSmall }]}>
          {`${period.startDate.slice(0, 10)} \u2013 ${period.endDate.slice(0, 10)}`}
        </Text>
        <View style={{ flexDirection: 'row', columnGap: dimens.spacingSmall, marginTop: dimens.spacingSmall }}>
          {chip('eye', isSelected ? 'Viewing' : 'View', isSelected ? colors.primary : colors.textSecondary, () => select(period.id))}
          {!period.isClosed && chip('lock', 'Close', colors.bad, () => setPendingClose(period))}
        </View>
      </View>
    );
  };

  return (
    <View style={{ flex: 1, backgroundColor: colors.background }}>
      <ScreenTopBar title="Periods" onBack={() => navigation.goBack()} />
      <AumoButton
        label="Open New Period"
        icon="circlePlus"
        bold
        onPress={openNewPeriodDialog}
        style={{ marginHorizontal: dimens.spacingLarge, marginTop: dimens.spacingSmall, marginBottom: dimens.spacingSmall }}
      />
      {periods.length === 0 ? (
        <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center' }}>
          <TablerIcon name="calendarOff" size={40} color={colors.textMuted} />
          <Text style={[typography.bodyMedium, { color: colors.textMuted, marginTop: dimens.spacingSmall }]}>No periods yet</Text>
        </View>
      ) : (
        <FlatList
          style={{ flex: 1 }}
          data={periods}
          keyExtractor={(period) => String(period.id)}
          ItemSeparatorComponent={() => <View style={{ height: dimens.spacingLarge }} />}
          contentContainerStyle={{ padding: dimens.spacingLarge, paddingBottom: dimens.spacingLarge + insets.bottom }}
          renderItem={({ item }) => card(item)}
        />
      )}

      {openPeriodInfo && (
        <OpenPeriodDialog info={openPeriodInfo} isSubmitting={isSubmitting} onDismiss={dismissOpenPeriodDialog} onSubmit={open} />
      )}
      {pendingClose && (
        <ConfirmDialog
          title="Close Period?"
          message={`Period "${pendingClose.periodName}" will be closed and cannot accept new entries anymore. Continue?`}
          confirmText="Close"
          dismissText="Cancel"
          confirmColor={colors.bad}
          onConfirm={() => {
            const period = pendingClose;
            setPendingClose(null);
            close(period.id);
          }}
          onDismiss={() => setPendingClose(null)}
        />
      )}
    </View>
  );
}
