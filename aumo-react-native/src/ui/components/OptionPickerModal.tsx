import React, { useMemo, useState } from 'react';
import { FlatList, Modal, Pressable, Text, TextInput, View } from 'react-native';
import { AumoFontFamily } from '../theme/fonts';
import { useTheme } from '../theme/ThemeProvider';

export type PickerOption = { key: string; label: string };

type Props = {
  title: string;
  options: PickerOption[];
  selectedKey?: string | null;
  onSelect: (key: string) => void;
  onDismiss: () => void;
  // Kolom cari. Bawaan: tampil otomatis bila pilihan lebih dari SEARCH_THRESHOLD.
  searchable?: boolean;
};

const SEARCH_THRESHOLD = 8;

// Pengganti ExposedDropdownMenuBox (Kotlin): daftar pilihan dalam dialog. Dipasang
// bersyarat oleh layar. Latar dan teks diset eksplisit agar daftar selalu terbaca.
export function OptionPickerModal({ title, options, selectedKey, onSelect, onDismiss, searchable }: Props) {
  const { colors, typography, dimens } = useTheme();
  const showSearch = searchable ?? options.length > SEARCH_THRESHOLD;
  const [query, setQuery] = useState('');
  const visibleOptions = useMemo(() => {
    const needle = query.trim().toLowerCase();
    return needle === '' ? options : options.filter((option) => option.label.toLowerCase().includes(needle));
  }, [options, query]);
  return (
    <Modal transparent animationType="fade" statusBarTranslucent onRequestClose={onDismiss}>
      <Pressable
        onPress={onDismiss}
        style={{
          flex: 1,
          // Dengan kolom cari, dialog diletakkan di atas agar keyboard tidak menutup daftar.
          justifyContent: showSearch ? 'flex-start' : 'center',
          paddingTop: showSearch ? 64 : dimens.screenPadding,
          paddingHorizontal: dimens.screenPadding,
          paddingBottom: dimens.screenPadding,
          backgroundColor: 'rgba(0,0,0,0.6)',
        }}
      >
        <Pressable
          style={{ maxHeight: showSearch ? '60%' : '70%', borderRadius: 16, backgroundColor: colors.surfaceElevated, paddingVertical: dimens.spacingSmall }}
        >
          <Text
            style={[
              typography.labelMedium,
              { color: colors.textMuted, fontFamily: AumoFontFamily.bold, padding: dimens.spacingLarge },
            ]}
          >
            {title}
          </Text>
          {showSearch && (
            <TextInput
              value={query}
              onChangeText={setQuery}
              placeholder="Cari..."
              placeholderTextColor={colors.textSecondary}
              autoCorrect={false}
              autoCapitalize="none"
              style={[
                typography.bodyMedium,
                {
                  color: colors.textPrimary,
                  backgroundColor: colors.background,
                  borderRadius: 8,
                  minHeight: dimens.buttonHeight,
                  marginHorizontal: dimens.spacingLarge,
                  marginBottom: dimens.spacingSmall,
                  paddingHorizontal: dimens.spacingLarge,
                },
              ]}
            />
          )}
          <FlatList
            data={visibleOptions}
            keyboardShouldPersistTaps="handled"
            ListEmptyComponent={
              <Text style={[typography.bodyMedium, { color: colors.textMuted, padding: dimens.spacingLarge }]}>
                Tidak ada hasil
              </Text>
            }
            keyExtractor={(option) => option.key}
            renderItem={({ item }) => (
              <Pressable
                onPress={() => onSelect(item.key)}
                accessibilityRole="button"
                style={{ minHeight: dimens.buttonHeight, justifyContent: 'center', paddingHorizontal: dimens.spacingLarge }}
              >
                <View>
                  <Text
                    style={[
                      typography.bodyMedium,
                      { color: item.key === selectedKey ? colors.primary : colors.textPrimary },
                      item.key === selectedKey && { fontFamily: AumoFontFamily.bold },
                    ]}
                  >
                    {item.label}
                  </Text>
                </View>
              </Pressable>
            )}
          />
        </Pressable>
      </Pressable>
    </Modal>
  );
}
