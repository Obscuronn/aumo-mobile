import { useCallback, useEffect, useRef, useState } from 'react';
import { AppLogger } from '../crashlog/appLogger';
import { safeBody } from '../network/safeBody';
import { SessionExpiredError } from '../network/sessionExpiredHandler';
import { SnackbarDuration, useSnackbar } from '../ui/components/SnackbarHost';
import { formatShortDate, toDateOnlyIso, toDateTimeIso } from '../core/dateFormat';
import { coaApi, type Account, type AccountsResponse } from '../coa/coaApi';
import { amountOf, formatAmount, JOURNAL_TYPES, newLine, type JournalLineDraft } from './journalDraft';
import {
  journalApi,
  type CreateJournalEntryResponse,
  type JournalEntryDetail,
  type JournalEntryDetailResponse,
  type JournalLine,
  type NextTransactionNumberResponse,
  type SimpleApiResponse,
} from './journalApi';

// Nomor entri koreksi (awalan CE) baru diberikan backend saat disimpan.
const CORRECTING_NUMBER_PLACEHOLDER = 'CE (dibuat saat disimpan)';
const MAX_REASON_LENGTH = 100;
// Jeda agar snackbar konfirmasi sempat terbaca sebelum layar ditutup.
const CLOSE_DELAY_MS = 1_200;

const typeOrDefault = (type: string): string => JOURNAL_TYPES.find((t) => t === type) ?? JOURNAL_TYPES[0];

// Padanan JournalEntryViewModel.kt: satu form Journal Entry (buat atau koreksi) beserta
// statenya. Ubah dan hapus entri tidak ada (entri dikoreksi lewat Correcting Entry).
// Daftar entri ada di reports/journals, bukan di sini.
export function useJournalEntry(correctingSourceId: number | null, onClose: () => void) {
  const { showSnackbar } = useSnackbar();
  const [journalType, setJournalTypeState] = useState<string>(JOURNAL_TYPES[0]);
  const [entryDate, setEntryDateState] = useState(() => new Date());
  const [transactionNumber, setTransactionNumber] = useState('');
  const [lines, setLines] = useState<JournalLineDraft[]>(() => [newLine(), newLine()]);
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [correctingSourceNumber, setCorrectingSourceNumber] = useState('');
  const [correctionReason, setCorrectionReasonState] = useState('');
  // true selama menyimpan dan menunggu layar ditutup: menolak submit ganda (entri duplikat).
  const [isBusy, setIsBusy] = useState(false);
  const numberRequest = useRef(0);
  const closeTimer = useRef<ReturnType<typeof setTimeout> | null>(null);
  const isCorrecting = correctingSourceId !== null;

  const fail = useCallback(
    (error: unknown, fallback: string) => {
      if (error instanceof SessionExpiredError) return;
      AppLogger.error('JournalEntryViewModel', 'Error tertangkap', error);
      showSnackbar(error instanceof Error && error.message ? error.message : fallback);
    },
    [showSnackbar],
  );

  const refreshNextNumber = useCallback(async (type: string, date: Date) => {
    const request = ++numberRequest.current;
    try {
      const body = await safeBody<NextTransactionNumberResponse>(await journalApi.nextTransactionNumber(type, toDateOnlyIso(date)));
      // Hasil basi (jenis atau tanggal sudah berganti) diabaikan.
      if (request === numberRequest.current) setTransactionNumber(body.transactionNumber);
    } catch (error) {
      AppLogger.error('JournalEntryViewModel', 'Error tertangkap', error);
      // Kegagalan tidak ditampilkan ke pengguna (sama seperti Kotlin).
    }
  }, []);

  // Entri sumber dibalik (debit dan kredit ditukar) sebagai baris awal. Pengguna
  // menyesuaikan lalu menyimpan lewat POST /journal-entry/{id}/correcting-entry.
  const bindCorrectionSource = (source: JournalEntryDetail) => {
    setJournalTypeState(typeOrDefault(source.journalType));
    setEntryDateState(new Date());
    setCorrectingSourceNumber(source.transactionNumber);
    setTransactionNumber(CORRECTING_NUMBER_PLACEHOLDER);
    setCorrectionReasonState(`To correct entry of ${formatShortDate(source.entryDate)}`.slice(0, MAX_REASON_LENGTH));
    const next = [...source.lines]
      .sort((a, b) => a.lineOrder - b.lineOrder)
      .map((l) => newLine({ accountId: l.accountId, debit: formatAmount(l.credit), credit: formatAmount(l.debit) }));
    setLines(next.length > 0 ? next : [newLine()]);
  };

  useEffect(() => {
    (async () => {
      try {
        const body = await safeBody<AccountsResponse>(await coaApi.list());
        setAccounts((body.accounts ?? []).filter((a) => a.isActive));
      } catch (error) {
        AppLogger.error('JournalEntryViewModel', 'Error tertangkap', error);
        // Kegagalan tidak ditampilkan ke pengguna.
      }
    })();
    if (correctingSourceId === null) {
      refreshNextNumber(JOURNAL_TYPES[0], new Date());
      return;
    }
    (async () => {
      try {
        const entry = (await safeBody<JournalEntryDetailResponse>(await journalApi.getById(correctingSourceId))).entry;
        if (entry === null) {
          showSnackbar('Entri yang akan dikoreksi tidak ditemukan.');
          return;
        }
        bindCorrectionSource(entry);
      } catch (error) {
        fail(error, 'Koneksi gagal');
      }
    })();
    // Dimuat sekali per pemasangan layar.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => () => { if (closeTimer.current) clearTimeout(closeTimer.current); }, []);

  const setJournalType = (type: string) => {
    setJournalTypeState(type);
    if (!isCorrecting) refreshNextNumber(type, entryDate);
  };
  const setEntryDate = (date: Date) => {
    setEntryDateState(date);
    if (!isCorrecting) refreshNextNumber(journalType, date);
  };
  const updateLine = (key: number, patch: Partial<Omit<JournalLineDraft, 'key'>>) =>
    setLines((current) => current.map((line) => (line.key === key ? { ...line, ...patch } : line)));
  const addLine = () => setLines((current) => [...current, newLine()]);
  const removeLine = (key: number) => setLines((current) => (current.length > 1 ? current.filter((l) => l.key !== key) : current));

  const finish = (message: string) => {
    showSnackbar(message, SnackbarDuration.short);
    closeTimer.current = setTimeout(onClose, CLOSE_DELAY_MS);
  };

  // Keseimbangan debit/kredit dan aturan jurnal lain divalidasi backend; pesan penolakannya
  // ditampilkan lewat snackbar. Pemeriksaan akun di sini hanya penjaga pembentukan payload.
  const save = async () => {
    if (isBusy) return;
    if (lines.some((l) => l.accountId === null)) {
      showSnackbar('Setiap baris harus memilih akun.');
      return;
    }
    const reason = correctionReason.trim();
    if (isCorrecting && reason.length === 0) {
      showSnackbar('Keterangan koreksi wajib diisi.');
      return;
    }
    const apiLines: JournalLine[] = lines.map((l, index) => ({
      accountId: l.accountId as number,
      lineDescription: l.description.trim() ? l.description : null,
      debit: amountOf(l.debit),
      credit: amountOf(l.credit),
      lineOrder: index,
    }));
    const date = toDateOnlyIso(entryDate);
    const now = toDateTimeIso(new Date());
    setIsBusy(true);
    try {
      let response: Response;
      if (correctingSourceId !== null) response = await journalApi.createCorrecting(correctingSourceId, { entryDate: date, reason, lines: apiLines });
      else response = await journalApi.create({ journalType, entryDate: date, createdAt: now, lines: apiLines });

      const body = await safeBody<CreateJournalEntryResponse | SimpleApiResponse>(response);
      if (response.ok && body.success) {
        const created = body as CreateJournalEntryResponse;
        finish(isCorrecting ? `Correcting entry ${created.transactionNumber ?? ''} saved` : 'Entry saved');
        return; // tetap sibuk sampai layar ditutup
      }
      const label = isCorrecting ? 'menyimpan correcting entry' : 'menyimpan entri';
      showSnackbar(body.message?.trim() ? body.message : `Gagal ${label} (${response.status})`);
    } catch (error) {
      fail(error, 'Koneksi gagal');
    }
    setIsBusy(false);
  };

  return {
    journalType, setJournalType, entryDate, setEntryDate, transactionNumber, lines, accounts,
    updateLine, addLine, removeLine, isCorrecting, correctingSourceNumber, isBusy, save,
    correctionReason, setCorrectionReason: (value: string) => setCorrectionReasonState(value.slice(0, MAX_REASON_LENGTH)),
  };
}
