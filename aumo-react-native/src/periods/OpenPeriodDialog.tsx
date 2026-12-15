import React, { useState } from 'react';
import { Modal, Pressable, ScrollView, Text, View } from 'react-native';
import { FieldLabel, JournalTextInput, PickerField } from '../journal/JournalFields';
import { OptionPickerModal } from '../ui/components/OptionPickerModal';
import { AumoFontFamily } from '../ui/theme/fonts';
import { useTheme } from '../ui/theme/ThemeProvider';
import { SetupMode, type AvailableAccount, type CreatePeriodRequest, type OpenPeriodInfoResponse } from './periodsApi';

type Props = {
  info: OpenPeriodInfoResponse;
  isSubmitting: boolean;
  onDismiss: () => void;
  onSubmit: (request: CreatePeriodRequest) => void;
};

type PickerTarget = 'cash' | 'bank' | 'retained' | null;

const digitsOnly = (text: string) => text.replace(/\D/g, '');
const decimalOnly = (text: string) => text.replace(/[^\d.]/g, '');

// Padanan OpenPeriodDialog (PeriodsScreen.kt) dengan dua kondisi:
// - hasExistingPermanentAccounts false: daftar akun Cash, Bank, Retained Earnings baru
//   beserta saldo awal (mode CreateNew).
// - hasExistingPermanentAccounts true: pilih akun yang dilanjutkan (mode LoadExisting).
export function OpenPeriodDialog({ info, isSubmitting, onDismiss, onSubmit }: Props) {
  const { colors, typography, dimens } = useTheme();
  const now = new Date();
  const [month, setMonth] = useState(String(now.getMonth() + 1));
  const [year, setYear] = useState(String(now.getFullYear()));
  const hasExisting = info.hasExistingPermanentAccounts;
  const cashAndBank = info.availableCashAndBankAccounts ?? [];
  const retainedOptions = info.availableRetainedEarningsAccounts ?? [];

  const [cash, setCash] = useState<AvailableAccount | null>(null);
  const [bank, setBank] = useState<AvailableAccount | null>(null);
  const [retained, setRetained] = useState<AvailableAccount | null>(null);
  const [picker, setPicker] = useState<PickerTarget>(null);

  const [cashCode, setCashCode] = useState('');
  const [cashName, setCashName] = useState('');
  const [cashBalance, setCashBalance] = useState('');
  const [bankCode, setBankCode] = useState('');
  const [bankName, setBankName] = useState('');
  const [bankBalance, setBankBalance] = useState('');
  const [retainedCode, setRetainedCode] = useState('');
  const [retainedName, setRetainedName] = useState('');

  // Pesan validasi lokal, agar tombol Open tidak diam saja bila ada isian kosong.
  const [errorText, setErrorText] = useState<string | null>(null);

  const submit = () => {
    const monthInt = Number.parseInt(month, 10);
    const yearInt = Number.parseInt(year, 10);
    if (Number.isNaN(monthInt) || monthInt < 1 || monthInt > 12) return setErrorText('Month must be between 1 and 12.');
    if (Number.isNaN(yearInt) || yearInt < 2000 || yearInt > 2100) return setErrorText('Year must be between 2000 and 2100.');

    let request: CreatePeriodRequest;
    if (hasExisting) {
      if (!cash || !bank || !retained) return setErrorText('Select the Cash, Bank, and Retained Earnings accounts.');
      if (cash.id === bank.id) return setErrorText('Cash Account and Bank Account cannot be the same.');
      request = {
        month: monthInt,
        year: yearInt,
        setupMode: SetupMode.loadExisting,
        cashAccountId: cash.id,
        bankAccountId: bank.id,
        retainedEarningsAccountId: retained.id,
      };
    } else {
      if ([cashCode, cashName, bankCode, bankName, retainedCode, retainedName].some((v) => v.trim().length === 0)) {
        return setErrorText('Complete all account fields (code and name).');
      }
      if (new Set([cashCode, bankCode, retainedCode]).size < 3) {
        return setErrorText('Account codes must be different from each other.');
      }
      const toNumber = (value: string) => {
        const parsed = Number.parseFloat(value);
        return Number.isNaN(parsed) ? null : parsed;
      };
      request = {
        month: monthInt,
        year: yearInt,
        setupMode: SetupMode.createNew,
        cashAccountCode: cashCode,
        cashAccountName: cashName.trim(),
        cashBalance: toNumber(cashBalance),
        bankAccountCode: bankCode,
        bankAccountName: bankName.trim(),
        bankBalance: toNumber(bankBalance),
        retainedEarningsAccountCode: retainedCode,
        retainedEarningsAccountName: retainedName.trim(),
      };
    }
    setErrorText(null);
    onSubmit(request);
  };

  const hint = (text: string) => <Text style={[typography.bodySmall, { color: colors.textSecondary }]}>{text}</Text>;

  const accountPicker = (label: string, selected: AvailableAccount | null, target: Exclude<PickerTarget, null>) => (
    <View style={{ rowGap: dimens.spacingSmall }}>
      <FieldLabel text={label} />
      <PickerField value={selected?.displayLabel ?? ''} placeholder="Select an account" icon="selector" enabled onPress={() => setPicker(target)} />
    </View>
  );

  const newAccountFields = (
    title: string,
    code: string,
    onCode: (v: string) => void,
    name: string,
    onName: (v: string) => void,
    balance?: string,
    onBalance?: (v: string) => void,
  ) => (
    <View style={{ rowGap: dimens.spacingSmall }}>
      <FieldLabel text={title} />
      <JournalTextInput value={code} onChangeText={(t) => onCode(digitsOnly(t))} placeholder="Reference Code" keyboardType="number-pad" />
      <JournalTextInput value={name} onChangeText={onName} placeholder="Account Name" />
      {balance !== undefined && onBalance && (
        <JournalTextInput value={balance} onChangeText={(t) => onBalance(decimalOnly(t))} placeholder="Opening Balance" keyboardType="numeric" />
      )}
    </View>
  );

  const pickerOptions = picker === 'retained' ? retainedOptions : cashAndBank;
  const pickerSelected = picker === 'cash' ? cash : picker === 'bank' ? bank : retained;
  const pickerTitle = picker === 'cash' ? 'Cash Account' : picker === 'bank' ? 'Bank Account' : 'Retained Earnings Account';

  const textButton = (label: string, color: string, onPress: () => void, disabled = false, bold = false) => (
    <Pressable
      onPress={onPress}
      disabled={disabled}
      accessibilityRole="button"
      style={{ minHeight: 40, justifyContent: 'center', paddingHorizontal: dimens.spacingLarge, opacity: disabled ? 0.5 : 1 }}
    >
      <Text style={[typography.labelLarge, { color }, bold && { fontFamily: AumoFontFamily.bold }]}>{label}</Text>
    </Pressable>
  );

  return (
    <>
      <Modal transparent animationType="fade" statusBarTranslucent onRequestClose={onDismiss}>
        <Pressable
          onPress={onDismiss}
          style={{ flex: 1, justifyContent: 'center', alignItems: 'center', padding: dimens.screenPadding, backgroundColor: 'rgba(0,0,0,0.6)' }}
        >
          <Pressable style={{ width: '100%', maxWidth: 560, maxHeight: '90%', padding: 24, borderRadius: 28, backgroundColor: colors.surface }}>
            <Text style={[typography.headlineSmall, { fontFamily: AumoFontFamily.bold, color: colors.textPrimary }]}>Open New Period</Text>
            <ScrollView keyboardShouldPersistTaps="handled" style={{ marginTop: dimens.spacingLarge }}>
              <View style={{ rowGap: dimens.spacingSmall }}>
                <View style={{ flexDirection: 'row', columnGap: dimens.spacingSmall }}>
                  <View style={{ flex: 1, rowGap: 2 }}>
                    <FieldLabel text="Month (1-12)" />
                    <JournalTextInput value={month} onChangeText={(t) => setMonth(digitsOnly(t))} keyboardType="number-pad" />
                  </View>
                  <View style={{ flex: 1, rowGap: 2 }}>
                    <FieldLabel text="Year" />
                    <JournalTextInput value={year} onChangeText={(t) => setYear(digitsOnly(t))} keyboardType="number-pad" />
                  </View>
                </View>
                {hasExisting ? (
                  <>
                    {hint('Select which existing accounts to carry forward into this period:')}
                    {accountPicker('Cash Account', cash, 'cash')}
                    {accountPicker('Bank Account', bank, 'bank')}
                    {accountPicker('Retained Earnings Account', retained, 'retained')}
                  </>
                ) : (
                  <>
                    {hint('No period has been closed yet. Register your permanent accounts and opening balances:')}
                    {newAccountFields('Cash Account', cashCode, setCashCode, cashName, setCashName, cashBalance, setCashBalance)}
                    {newAccountFields('Bank Account', bankCode, setBankCode, bankName, setBankName, bankBalance, setBankBalance)}
                    {newAccountFields('Retained Earnings Account', retainedCode, setRetainedCode, retainedName, setRetainedName)}
                  </>
                )}
                {errorText && <Text style={[typography.bodySmall, { color: colors.bad }]}>{errorText}</Text>}
              </View>
            </ScrollView>
            <View style={{ flexDirection: 'row', justifyContent: 'flex-end', marginTop: 24, columnGap: dimens.spacingSmall }}>
              {textButton('Cancel', colors.textSecondary, onDismiss)}
              {textButton('Open', colors.good, submit, isSubmitting, true)}
            </View>
          </Pressable>
        </Pressable>
      </Modal>
      {picker && (
        <OptionPickerModal
          title={pickerTitle}
          options={
            pickerOptions.length > 0
              ? pickerOptions.map((account) => ({ key: String(account.id), label: account.displayLabel }))
              : [{ key: '', label: 'No accounts available' }]
          }
          selectedKey={pickerSelected ? String(pickerSelected.id) : null}
          onSelect={(key) => {
            const account = pickerOptions.find((a) => String(a.id) === key);
            if (account) {
              if (picker === 'cash') setCash(account);
              else if (picker === 'bank') setBank(account);
              else setRetained(account);
            }
            setPicker(null);
          }}
          onDismiss={() => setPicker(null)}
        />
      )}
    </>
  );
}
