import React from 'react';
import { Pressable, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { TablerIcon } from '../ui/components/TablerIcon';
import type { TablerIconName } from '../ui/icons/TablerIcons';
import { useTheme } from '../ui/theme/ThemeProvider';

export type FloatingBarProps = {
  onPeriods: () => void;
  onCoa: () => void;
  onJournalEntry: () => void;
  onGeneralJournal: () => void;
  onReports: () => void;
};

type SlotProps = { icon: TablerIconName; onPress: () => void };

const slot = { flex: 1, height: '100%', alignItems: 'center', justifyContent: 'center' } as const;

// Slot samping: ikon abu (textMuted) di tengah slot yang memenuhi tinggi bar.
function SideSlot({ icon, onPress }: SlotProps) {
  const { colors, dimens } = useTheme();
  return (
    <Pressable onPress={onPress} style={slot}>
      <TablerIcon name={icon} size={dimens.iconStandard} color={colors.textMuted} />
    </Pressable>
  );
}

// Floating bar Home (HOME-REDESIGN-GUIDE.md, butir 5 sampai 8). Hanya dirender oleh
// HomeScreen, sehingga tidak tampil di layar lain. Lima slot sama lebar, dari kiri:
// Periods, COA, Journal Entry (tombol tengah menonjol), General Journal, Reports.
// elevation 8 mengikuti sudut dan ukuran ikon: tidak termasuk token spacing.
export function FloatingBar({ onPeriods, onCoa, onJournalEntry, onGeneralJournal, onReports }: FloatingBarProps) {
  const { colors, dimens } = useTheme();
  const insets = useSafeAreaInsets();

  return (
    <View
      style={{
        position: 'absolute',
        left: dimens.floatingBarMargin,
        right: dimens.floatingBarMargin,
        bottom: dimens.floatingBarMargin + insets.bottom,
        height: dimens.floatingBarHeight,
        borderRadius: dimens.floatingBarHeight / 2,
        borderWidth: 1,
        borderColor: colors.floatingBarBorder,
        backgroundColor: colors.floatingBarBg,
        elevation: 8,
        flexDirection: 'row',
        alignItems: 'center',
      }}
    >
      <SideSlot icon="calendar" onPress={onPeriods} />
      <SideSlot icon="gitFork" onPress={onCoa} />

      {/* Tombol tengah: lingkaran primary, cincin warna latar, menonjol di atas bar. */}
      <View style={slot}>
        <Pressable
          onPress={onJournalEntry}
          style={{
            position: 'absolute',
            top: -dimens.floatingCenterLift,
            width: dimens.floatingCenterSize,
            height: dimens.floatingCenterSize,
            borderRadius: dimens.floatingCenterSize / 2,
            borderWidth: dimens.spacingSmall / 2,
            borderColor: colors.floatingCenterRing,
            backgroundColor: colors.floatingCenterBg,
            alignItems: 'center',
            justifyContent: 'center',
          }}
        >
          <TablerIcon name="filePlus" size={dimens.iconLarge} color={colors.white} />
        </Pressable>
      </View>

      <SideSlot icon="book" onPress={onGeneralJournal} />
      <SideSlot icon="reportAnalytics" onPress={onReports} />
    </View>
  );
}
