import React, { useEffect, useRef } from 'react';
import { Animated, Pressable, Text, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { TablerIcon } from '../ui/components/TablerIcon';
import { AumoFontFamily } from '../ui/theme/fonts';
import { useTheme } from '../ui/theme/ThemeProvider';

type Props = { isDbConnected: boolean; onSettingsClick: () => void };

// Padanan PremiumTopBar: nama app, pil status koneksi server, dan tombol Pengaturan.
// Pil memakai warna tetap (hijau/kuning) seperti di Kotlin.
export function HomeTopBar({ isDbConnected, onSettingsClick }: Props) {
  const { colors, typography, dimens } = useTheme();
  const insets = useSafeAreaInsets();
  const blink = useRef(new Animated.Value(0.3)).current;

  // Titik berkedip (0.3 ke 1, 700 ms bolak-balik) selama server belum tersambung.
  useEffect(() => {
    if (isDbConnected) {
      blink.setValue(1);
      return;
    }
    const loop = Animated.loop(
      Animated.sequence([
        Animated.timing(blink, { toValue: 1, duration: 700, useNativeDriver: true }),
        Animated.timing(blink, { toValue: 0.3, duration: 700, useNativeDriver: true }),
      ]),
    );
    loop.start();
    return () => loop.stop();
  }, [isDbConnected, blink]);

  const pill = isDbConnected
    ? { bg: colors.statusConnectedBg, border: colors.statusConnectedBorder, dot: colors.statusConnectedDot, text: colors.statusConnectedText, label: 'Connected' }
    : { bg: colors.statusWakingBg, border: colors.statusWakingBorder, dot: colors.statusWakingDot, text: colors.statusWakingText, label: 'Waking up server...' };

  return (
    <View
      style={{
        flexDirection: 'row',
        alignItems: 'center',
        paddingTop: insets.top + dimens.spacingSmall,
        paddingBottom: dimens.spacingSmall,
        paddingHorizontal: dimens.screenPadding,
      }}
    >
      <View style={{ flex: 1 }}>
        <Text style={[typography.titleMedium, { color: colors.textPrimary, fontFamily: AumoFontFamily.black }]}>
          Aumo Finance
        </Text>
        <View
          style={{
            flexDirection: 'row',
            alignItems: 'center',
            alignSelf: 'flex-start',
            marginTop: 2,
            paddingHorizontal: 8,
            paddingVertical: 2,
            borderRadius: 100,
            borderWidth: 1,
            borderColor: pill.border,
            backgroundColor: pill.bg,
          }}
        >
          <Animated.View
            style={{ width: 6, height: 6, borderRadius: 3, backgroundColor: pill.dot, opacity: isDbConnected ? 1 : blink }}
          />
          <Text style={[typography.labelSmall, { color: pill.text, fontFamily: AumoFontFamily.bold, marginLeft: dimens.spacingSmall }]}>
            {pill.label}
          </Text>
        </View>
      </View>

      <Pressable
        onPress={onSettingsClick}
        accessibilityRole="button"
        accessibilityLabel="Pengaturan"
        hitSlop={6}
        style={{
          width: 38,
          height: 38,
          borderRadius: 19,
          alignItems: 'center',
          justifyContent: 'center',
          borderWidth: 1,
          borderColor: colors.glassHairline,
          backgroundColor: colors.surfaceElevated,
        }}
      >
        <TablerIcon name="settings" size={dimens.iconSmall} />
      </Pressable>
    </View>
  );
}
