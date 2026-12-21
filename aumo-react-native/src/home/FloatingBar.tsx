import React from 'react';
import { View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useTheme } from '../ui/theme/ThemeProvider';

export type FloatingBarProps = {
  onPeriods: () => void;
  onCoa: () => void;
  onJournalEntry: () => void;
  onGeneralJournal: () => void;
  onReports: () => void;
};

// Floating bar Home (HOME-REDESIGN-GUIDE.md, butir 5 dan 6). Hanya dirender oleh
// HomeScreen, sehingga tidak tampil di layar lain. Isi lima slot dibuat di butir 7.
// elevation 8 mengikuti sudut dan ukuran ikon: tidak termasuk token spacing.
export function FloatingBar(_props: FloatingBarProps) {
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
    />
  );
}
