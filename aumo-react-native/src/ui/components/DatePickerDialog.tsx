import React, { useRef, useState } from 'react';
import { Modal, Pressable, Text, View } from 'react-native';
import { formatShortDateOf } from '../../core/dateFormat';
import { AumoFontFamily } from '../theme/fonts';
import { useTheme } from '../theme/ThemeProvider';
import { TablerIcon } from './TablerIcon';

type Props = {
  initial: Date;
  onDismiss: () => void;
  onConfirm: (date: Date) => void;
};

const MONTHS = [
  'Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni',
  'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember',
];
// Pekan dimulai Minggu: Minggu, Senin, Selasa, Rabu, Kamis, Jumat, Sabtu.
const WEEKDAYS = ['M', 'S', 'S', 'R', 'K', 'J', 'S'];
const FIRST_YEAR = 1950;
const LAST_YEAR = 2100;
const CELL = 44;
const GRID_HEIGHT = CELL * 6;

const sameDay = (a: Date, b: Date): boolean =>
  a.getFullYear() === b.getFullYear() && a.getMonth() === b.getMonth() && a.getDate() === b.getDate();

// Padanan AumoDatePickerDialog (Kotlin). Dibuka saat komponen dirender; layar memasangnya
// bersyarat. Digambar sendiri (bukan dialog bawaan Android) agar warnanya selalu mengikuti
// tema Aumo dan tidak bergantung pada tema sistem. Semua perhitungan memakai Date zona
// lokal, tanpa konversi UTC. Tombol teks dialog dikecualikan dari aturan tinggi 48.
export function DatePickerDialog({ initial, onDismiss, onConfirm }: Props) {
  const { colors, typography, dimens } = useTheme();
  const [selected, setSelected] = useState<Date>(initial);
  const [viewYear, setViewYear] = useState(initial.getFullYear());
  const [viewMonth, setViewMonth] = useState(initial.getMonth());
  const today = useRef(new Date()).current;

  const bold = { fontFamily: AumoFontFamily.bold };

  const shiftMonth = (delta: number) => {
    const next = new Date(viewYear, viewMonth + delta, 1);
    const year = next.getFullYear();
    if (year < FIRST_YEAR || year > LAST_YEAR) return;
    setViewYear(year);
    setViewMonth(next.getMonth());
  };

  // Sel kosong di awal untuk menggeser tanggal 1 ke kolom hari yang benar (Minggu = 0).
  const leading = new Date(viewYear, viewMonth, 1).getDay();
  const daysInMonth = new Date(viewYear, viewMonth + 1, 0).getDate();
  const cells: (number | null)[] = [
    ...Array<null>(leading).fill(null),
    ...Array.from({ length: daysInMonth }, (_, i) => i + 1),
  ];
  while (cells.length < 42) cells.push(null);
  const weeks: (number | null)[][] = Array.from({ length: 6 }, (_, w) => cells.slice(w * 7, w * 7 + 7));

  return (
    <Modal transparent animationType="fade" statusBarTranslucent onRequestClose={onDismiss}>
      <Pressable
        onPress={onDismiss}
        style={{
          flex: 1,
          justifyContent: 'center',
          alignItems: 'center',
          padding: dimens.screenPadding,
          backgroundColor: colors.scrim,
        }}
      >
        {/* Pressable di dalam menahan sentuhan agar tidak menutup dialog. */}
        <Pressable
          style={{
            width: '100%',
            maxWidth: 360,
            padding: dimens.spacingLarge,
            borderRadius: 28,
            backgroundColor: colors.surface,
            borderWidth: 1,
            borderColor: colors.border,
          }}
        >
          <View style={{ paddingHorizontal: dimens.spacingSmall, paddingBottom: dimens.spacingLarge }}>
            <Text style={[typography.labelMedium, { color: colors.textMuted }]}>Pilih tanggal</Text>
            <Text style={[typography.headlineSmall, bold, { color: colors.textPrimary }]}>
              {formatShortDateOf(selected)}
            </Text>
          </View>
          <View style={{ height: 1, backgroundColor: colors.border, marginBottom: dimens.spacingSmall }} />

          <View style={{ flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between' }}>
            <Text
              style={[
                typography.titleSmall,
                bold,
                { color: colors.textPrimary, paddingHorizontal: dimens.spacingSmall },
              ]}
            >
              {MONTHS[viewMonth]} {viewYear}
            </Text>
            <View style={{ flexDirection: 'row' }}>
              <ArrowButton direction="prev" onPress={() => shiftMonth(-1)} />
              <ArrowButton direction="next" onPress={() => shiftMonth(1)} />
            </View>
          </View>

          <View>
            <View style={{ flexDirection: 'row' }}>
              {WEEKDAYS.map((label, index) => (
                <View key={index} style={{ flex: 1, height: 32, justifyContent: 'center' }}>
                  <Text style={[typography.labelMedium, { color: colors.textMuted, textAlign: 'center' }]}>
                    {label}
                  </Text>
                </View>
              ))}
            </View>
            {/* Baris eksplisit berisi 7 sel (flex: 1). Lebar persen + flexWrap membuat kolom ke-7
                (Minggu) turun ke baris berikutnya akibat pembulatan 100/7. */}
            <View style={{ height: GRID_HEIGHT }}>
              {weeks.map((week, weekIndex) => (
                <View key={weekIndex} style={{ flexDirection: 'row', height: CELL }}>
                  {week.map((day, dayIndex) => {
                    if (day === null) return <View key={dayIndex} style={{ flex: 1, height: CELL }} />;
                    const date = new Date(viewYear, viewMonth, day);
                    const isSelected = sameDay(date, selected);
                    const isToday = sameDay(date, today);
                    return (
                      <Pressable
                        key={dayIndex}
                        onPress={() => setSelected(date)}
                        accessibilityRole="button"
                        accessibilityState={{ selected: isSelected }}
                        style={{ flex: 1, height: CELL, alignItems: 'center', justifyContent: 'center' }}
                      >
                        <View
                          style={{
                            width: 40,
                            height: 40,
                            borderRadius: 20,
                            alignItems: 'center',
                            justifyContent: 'center',
                            backgroundColor: isSelected ? colors.primary : colors.transparent,
                            borderWidth: isToday && !isSelected ? 1 : 0,
                            borderColor: colors.textMuted,
                          }}
                        >
                          <Text
                            style={[
                              typography.bodyMedium,
                              (isSelected || isToday) && bold,
                              { color: isSelected ? colors.textPrimary : colors.textSecondary },
                            ]}
                          >
                            {day}
                          </Text>
                        </View>
                      </Pressable>
                    );
                  })}
                </View>
              ))}
            </View>
          </View>

          <View
            style={{
              flexDirection: 'row',
              justifyContent: 'flex-end',
              marginTop: dimens.spacingSmall,
              columnGap: dimens.spacingSmall,
            }}
          >
            <DialogButton label="Cancel" color={colors.textMuted} onPress={onDismiss} />
            <DialogButton
              label="OK"
              color={colors.primary}
              onPress={() => onConfirm(new Date(selected.getFullYear(), selected.getMonth(), selected.getDate()))}
            />
          </View>
        </Pressable>
      </Pressable>
    </Modal>
  );
}

function ArrowButton({ direction, onPress }: { direction: 'prev' | 'next'; onPress: () => void }) {
  const { colors, dimens } = useTheme();
  return (
    <Pressable
      onPress={onPress}
      hitSlop={4}
      accessibilityRole="button"
      accessibilityLabel={direction === 'prev' ? 'Bulan sebelumnya' : 'Bulan berikutnya'}
      style={{ width: 40, height: 40, alignItems: 'center', justifyContent: 'center' }}
    >
      {/* Dicerminkan horizontal (bukan diputar 180°) agar posisi vertikal glyph tetap sama
          dengan ikon next, sehingga keduanya sejajar. */}
      <View style={{ transform: [{ scaleX: direction === 'prev' ? -1 : 1 }] }}>
        <TablerIcon name="chevronRight" size={dimens.iconStandard} color={colors.textPrimary} />
      </View>
    </Pressable>
  );
}

function DialogButton({ label, color, onPress }: { label: string; color: string; onPress: () => void }) {
  const { typography, dimens } = useTheme();
  return (
    <Pressable
      onPress={onPress}
      accessibilityRole="button"
      style={{ minHeight: 40, justifyContent: 'center', paddingHorizontal: dimens.spacingLarge }}
    >
      <Text style={[typography.labelLarge, { color }]}>{label}</Text>
    </Pressable>
  );
}
