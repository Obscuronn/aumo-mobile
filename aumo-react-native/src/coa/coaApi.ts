import { apiClient } from '../network/apiClient';

// Type: salah satu dari CoaAccountTypes. Nomor referensi harus masuk rentang yang sesuai:
// Assets 100-199, Liabilities 200-299, Equity 300-399, OperatingIncome 400-499,
// OperatingExpenses 500-599, OtherIncome 600-799, OtherExpenses 800-999.
// Role: peran khusus opsional (mis. "CashAndEquivalents", "RetainedEarnings"), bawaan "Default".
export const CoaAccountTypes = [
  'Assets',
  'Liabilities',
  'Equity',
  'OperatingIncome',
  'OperatingExpenses',
  'OtherIncome',
  'OtherExpenses',
] as const;

export type Account = {
  id: number;
  referenceNumber: number;
  accountName: string;
  type: string;
  role: string;
  isActive: boolean;
  balance: number;
};

// Nullable: pada respons galat backend hanya mengirim success + message.
export type AccountsResponse = {
  success: boolean;
  selectedPeriodName: string | null;
  accounts: Account[] | null;
  message?: string | null;
};

export type AccountRequest = {
  referenceNumber: number;
  accountName: string;
  type: string;
  role?: string;
};

export type UpdateAccountRequest = AccountRequest & { isActive: boolean };

export type SimpleApiResponse = { success: boolean; message: string };

// Padanan CoaApi.kt. Dipakai juga oleh form jurnal untuk daftar pilihan akun.
export const coaApi = {
  list: (search?: string | null, category?: string | null) =>
    apiClient.get('/api/v1/chart-of-accounts', { search, category }),
  create: (request: AccountRequest) =>
    apiClient.post('/api/v1/chart-of-accounts', { role: 'Default', ...request }),
  update: (id: number, request: UpdateAccountRequest) =>
    apiClient.put(`/api/v1/chart-of-accounts/${id}`, { role: 'Default', ...request }),
  remove: (id: number) => apiClient.delete(`/api/v1/chart-of-accounts/${id}`),
};
