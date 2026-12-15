import { apiClient } from '../network/apiClient';

export type Period = {
  id: number;
  periodName: string;
  startDate: string;
  endDate: string;
  isClosed: boolean;
};

export type PeriodsResponse = {
  success: boolean;
  selectedPeriodId: number | null;
  periods: Period[] | null;
};

// Akun Cash/Bank (Role "CashAndEquivalents") atau Retained Earnings (Role "RetainedEarnings")
// yang dapat dipilih saat membuka periode dalam mode LoadExisting. Saldo carry-forward tidak
// dikirim backend: saldo berjalan otomatis mengikuti saldo ledger akun yang dipilih.
export type AvailableAccount = {
  id: number;
  referenceNumber: number;
  accountName: string;
  displayLabel: string;
};

// Respons GET /periods/open-info. hasExistingPermanentAccounts menentukan formulir:
// false berarti belum ada akun permanen (mode CreateNew, daftar akun baru); true berarti
// pengguna memilih akun yang dilanjutkan (mode LoadExisting).
export type OpenPeriodInfoResponse = {
  success: boolean;
  hasExistingPermanentAccounts: boolean;
  availableCashAndBankAccounts: AvailableAccount[] | null;
  availableRetainedEarningsAccounts: AvailableAccount[] | null;
};

export const SetupMode = { loadExisting: 'LoadExisting', createNew: 'CreateNew' } as const;

export type CreatePeriodRequest = {
  month: number;
  year: number;
  setupMode: (typeof SetupMode)[keyof typeof SetupMode];
  // Mode LoadExisting
  cashAccountId?: number;
  bankAccountId?: number;
  retainedEarningsAccountId?: number;
  // Mode CreateNew
  cashAccountCode?: string;
  cashAccountName?: string;
  cashBalance?: number | null;
  bankAccountCode?: string;
  bankAccountName?: string;
  bankBalance?: number | null;
  retainedEarningsAccountCode?: string;
  retainedEarningsAccountName?: string;
};

export type SimpleApiResponse = { success: boolean; message: string };

// Padanan PeriodsApi.kt.
export const periodsApi = {
  list: () => apiClient.get('/api/v1/periods'),
  openInfo: () => apiClient.get('/api/v1/periods/open-info'),
  open: (request: CreatePeriodRequest) => apiClient.post('/api/v1/periods', request),
  select: (id: number) => apiClient.post(`/api/v1/periods/select/${id}`),
  clearSelection: () => apiClient.post('/api/v1/periods/clear-selection'),
  close: (id: number) => apiClient.post(`/api/v1/periods/close/${id}`),
};
