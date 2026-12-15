import React, { useState } from 'react';
import { FlatList, Pressable, Text, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { CurrencyFormatter } from '../core/currencyFormatter';
import { JournalTextInput } from '../journal/JournalFields';
import type { RootStackParamList } from '../navigation/routes';
import { AumoButton } from '../ui/components/AumoButton';
import { ConfirmDialog } from '../ui/components/ConfirmDialog';
import { ScreenTopBar } from '../ui/components/ScreenTopBar';
import { AumoFontFamily } from '../ui/theme/fonts';
import { useTheme } from '../ui/theme/ThemeProvider';
import { AccountFormDialog } from './AccountFormDialog';
import type { Account } from './coaApi';
import { useCoa } from './useCoa';

type Props = NativeStackScreenProps<RootStackParamList, 'Coa'>;

// Padanan CoaActivity.kt + CoaScreen.kt: pencarian, daftar akun, dialog Tambah dan Edit.
export function CoaScreen({ navigation }: Props) {
  const { colors, typography, dimens } = useTheme();
  const insets = useSafeAreaInsets();
  const { accounts, searchQuery, setSearchQuery, isLoading, isSubmitting, create, update, remove } = useCoa();
  const [adding, setAdding] = useState(false);
  const [editing, setEditing] = useState<Account | null>(null);
  const [deleting, setDeleting] = useState<Account | null>(null);
  const bold = { fontFamily: AumoFontFamily.bold };

  const row = (account: Account) => (
    <Pressable
      onPress={() => setEditing(account)}
      accessibilityRole="button"
      style={{ flexDirection: 'row', padding: dimens.spacingLarge, borderRadius: 8, backgroundColor: colors.surface }}
    >
      <View style={{ flex: 1 }}>
        <Text style={[typography.bodyMedium, bold, { color: colors.textPrimary }]}>
          {`${account.referenceNumber} - ${account.accountName}`}
        </Text>
        <Text style={[typography.labelSmall, { color: colors.textMuted, marginTop: 2 }]}>{account.type}</Text>
      </View>
      <View style={{ alignItems: 'flex-end' }}>
        <Text style={[typography.bodyMedium, { color: colors.textPrimary }]}>{CurrencyFormatter.format(account.balance)}</Text>
        {!account.isActive && <Text style={[typography.labelSmall, { color: colors.bad, marginTop: 2 }]}>Nonaktif</Text>}
      </View>
    </Pressable>
  );

  return (
    <View style={{ flex: 1, backgroundColor: colors.background }}>
      <ScreenTopBar title="Chart of Accounts" onBack={() => navigation.goBack()} />
      <View style={{ flex: 1, paddingHorizontal: dimens.spacingLarge }}>
        <View style={{ flexDirection: 'row', alignItems: 'center', columnGap: dimens.spacingSmall }}>
          <View style={{ flex: 1 }}>
            <JournalTextInput value={searchQuery} onChangeText={setSearchQuery} placeholder="Cari nama/nomor akun" />
          </View>
          <AumoButton label="Tambah" onPress={() => setAdding(true)} />
        </View>
        {accounts.length === 0 ? (
          <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center' }}>
            <Text style={[typography.bodyMedium, { color: colors.textMuted }]}>
              {isLoading ? 'Memuat...' : 'Belum ada akun.'}
            </Text>
          </View>
        ) : (
          <FlatList
            style={{ flex: 1 }}
            data={accounts}
            keyboardShouldPersistTaps="handled"
            keyExtractor={(account) => String(account.id)}
            ItemSeparatorComponent={() => <View style={{ height: dimens.spacingSmall }} />}
            contentContainerStyle={{ paddingVertical: dimens.spacingLarge, paddingBottom: dimens.spacingLarge + insets.bottom }}
            renderItem={({ item }) => row(item)}
          />
        )}
      </View>

      {adding && (
        <AccountFormDialog
          existing={null}
          isSubmitting={isSubmitting}
          onDismiss={() => setAdding(false)}
          onCreate={(request) => {
            setAdding(false);
            create(request);
          }}
          onUpdate={() => undefined}
          onDeleteRequest={() => undefined}
        />
      )}
      {editing && (
        <AccountFormDialog
          existing={editing}
          isSubmitting={isSubmitting}
          onDismiss={() => setEditing(null)}
          onCreate={() => undefined}
          onUpdate={(request) => {
            const account = editing;
            setEditing(null);
            update(account.id, request);
          }}
          onDeleteRequest={() => {
            setDeleting(editing);
            setEditing(null);
          }}
        />
      )}
      {deleting && (
        <ConfirmDialog
          title="Hapus Akun?"
          message={`Akun "${deleting.referenceNumber} - ${deleting.accountName}" akan dihapus. Akun yang sudah punya jurnal tidak dapat dihapus; nonaktifkan lewat Edit.`}
          confirmText="Hapus"
          dismissText="Batal"
          confirmColor={colors.bad}
          onConfirm={() => {
            const account = deleting;
            setDeleting(null);
            remove(account.id);
          }}
          onDismiss={() => setDeleting(null)}
        />
      )}
    </View>
  );
}
