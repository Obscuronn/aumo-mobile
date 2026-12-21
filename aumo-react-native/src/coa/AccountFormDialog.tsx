import React, { useState } from 'react';
import { Modal, Pressable, ScrollView, Switch, Text, View } from 'react-native';
import { FieldLabel, JournalTextInput, PickerField } from '../journal/JournalFields';
import { OptionPickerModal } from '../ui/components/OptionPickerModal';
import { AumoFontFamily } from '../ui/theme/fonts';
import { useTheme } from '../ui/theme/ThemeProvider';
import { CoaAccountTypes, type Account, type AccountRequest, type UpdateAccountRequest } from './coaApi';

type Props = {
  // null berarti mode Tambah; berisi akun berarti mode Edit (dengan sakelar Active dan Delete).
  existing: Account | null;
  isSubmitting: boolean;
  onDismiss: () => void;
  onCreate: (request: AccountRequest) => void;
  onUpdate: (request: UpdateAccountRequest) => void;
  onDeleteRequest: () => void;
};

// Padanan AccountFormDialog (CoaScreen.kt): Add Account dan Edit Account dalam satu dialog.
export function AccountFormDialog({ existing, isSubmitting, onDismiss, onCreate, onUpdate, onDeleteRequest }: Props) {
  const { colors, typography, dimens } = useTheme();
  const [refNumber, setRefNumber] = useState(existing ? String(existing.referenceNumber) : '');
  const [name, setName] = useState(existing?.accountName ?? '');
  const [type, setType] = useState<string>(existing?.type ?? CoaAccountTypes[0]);
  const [isActive, setIsActive] = useState(existing?.isActive ?? true);
  const [pickingType, setPickingType] = useState(false);
  const [errorText, setErrorText] = useState<string | null>(null);

  const save = () => {
    const referenceNumber = Number.parseInt(refNumber, 10);
    if (Number.isNaN(referenceNumber)) {
      setErrorText('Reference Number wajib diisi.');
      return;
    }
    if (name.trim().length === 0) {
      setErrorText('Account Name wajib diisi.');
      return;
    }
    setErrorText(null);
    const request = { referenceNumber, accountName: name.trim(), type };
    if (existing) onUpdate({ ...request, role: existing.role, isActive });
    else onCreate(request);
  };

  const textButton = (label: string, color: string, onPress: () => void, disabled = false) => (
    <Pressable
      onPress={onPress}
      disabled={disabled}
      accessibilityRole="button"
      style={{ minHeight: 40, justifyContent: 'center', paddingHorizontal: dimens.spacingLarge, opacity: disabled ? 0.5 : 1 }}
    >
      <Text style={[typography.labelLarge, { color }]}>{label}</Text>
    </Pressable>
  );

  return (
    <>
      <Modal transparent animationType="fade" statusBarTranslucent onRequestClose={onDismiss}>
        <Pressable
          onPress={onDismiss}
          style={{ flex: 1, justifyContent: 'center', alignItems: 'center', padding: dimens.screenPadding, backgroundColor: colors.scrim }}
        >
          <Pressable style={{ width: '100%', maxWidth: 560, maxHeight: '90%', padding: 24, borderRadius: 28, backgroundColor: colors.surface }}>
            <Text style={[typography.headlineSmall, { fontFamily: AumoFontFamily.bold, color: colors.textPrimary }]}>
              {existing ? 'Edit Account' : 'Add Account'}
            </Text>
            <ScrollView keyboardShouldPersistTaps="handled" style={{ marginTop: dimens.spacingLarge }}>
              <View style={{ rowGap: dimens.spacingSmall }}>
                <FieldLabel text="Reference Number (e.g., 101)" />
                <JournalTextInput
                  value={refNumber}
                  onChangeText={(text) => setRefNumber(text.replace(/\D/g, ''))}
                  keyboardType="number-pad"
                />
                <FieldLabel text="Account Name" />
                <JournalTextInput value={name} onChangeText={setName} />
                <FieldLabel text="Type" />
                <PickerField value={type} icon="selector" enabled onPress={() => setPickingType(true)} />
                {existing && (
                  <View style={{ flexDirection: 'row', alignItems: 'center' }}>
                    <Text style={[typography.bodyMedium, { flex: 1, color: colors.textPrimary }]}>Active</Text>
                    <Switch
                      value={isActive}
                      onValueChange={setIsActive}
                      trackColor={{ false: colors.surfaceElevated, true: colors.primary }}
                      thumbColor={colors.white}
                    />
                  </View>
                )}
                {errorText && <Text style={[typography.bodySmall, { color: colors.bad }]}>{errorText}</Text>}
              </View>
            </ScrollView>
            <View style={{ flexDirection: 'row', justifyContent: 'flex-end', flexWrap: 'wrap', marginTop: 24, columnGap: dimens.spacingSmall }}>
              {existing && textButton('Delete', colors.bad, onDeleteRequest, isSubmitting)}
              {textButton('Cancel', colors.textMuted, onDismiss)}
              {textButton('Save', colors.primary, save, isSubmitting)}
            </View>
          </Pressable>
        </Pressable>
      </Modal>
      {pickingType && (
        <OptionPickerModal
          title="Type"
          options={CoaAccountTypes.map((option) => ({ key: option, label: option }))}
          selectedKey={type}
          onSelect={(key) => {
            setType(key);
            setPickingType(false);
          }}
          onDismiss={() => setPickingType(false)}
        />
      )}
    </>
  );
}
