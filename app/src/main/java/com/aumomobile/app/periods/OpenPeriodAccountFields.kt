package com.aumomobile.app.periods

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.aumomobile.app.ui.theme.AumoColors

@Composable
internal fun ExistingAccountFields(
    info: OpenPeriodInfoResponse,
    form: OpenPeriodFormState,
) {
    Text(
        text = "Select which existing accounts to carry forward into this period:",
        color = AumoColors.TextSecondary,
        fontSize = MaterialTheme.typography.bodySmall.fontSize,
    )
    AccountPickerField(
        label = "Cash Account",
        options = info.availableCashAndBankAccounts,
        selected = form.selectedCashAccount,
        onSelect = { form.selectedCashAccount = it },
    )
    AccountPickerField(
        label = "Bank Account",
        options = info.availableCashAndBankAccounts,
        selected = form.selectedBankAccount,
        onSelect = { form.selectedBankAccount = it },
    )
    AccountPickerField(
        label = "Retained Earnings Account",
        options = info.availableRetainedEarningsAccounts,
        selected = form.selectedRetainedAccount,
        onSelect = { form.selectedRetainedAccount = it },
    )
}

@Composable
internal fun NewPermanentAccountFields(form: OpenPeriodFormState) {
    Text(
        text = "No period has been closed yet. Register your permanent accounts and opening balances:",
        color = AumoColors.TextSecondary,
        fontSize = MaterialTheme.typography.bodySmall.fontSize,
    )
    NewAccountFields(
        title = "Cash Account",
        code = form.cashCode,
        onCodeChange = { form.cashCode = it.filter(Char::isDigit) },
        name = form.cashName,
        onNameChange = { form.cashName = it },
        balance = form.cashBalance,
        onBalanceChange = { form.cashBalance = it.filter { c -> c.isDigit() || c == '.' } },
    )
    NewAccountFields(
        title = "Bank Account",
        code = form.bankCode,
        onCodeChange = { form.bankCode = it.filter(Char::isDigit) },
        name = form.bankName,
        onNameChange = { form.bankName = it },
        balance = form.bankBalance,
        onBalanceChange = { form.bankBalance = it.filter { c -> c.isDigit() || c == '.' } },
    )
    NewAccountFields(
        title = "Retained Earnings Account",
        code = form.retainedCode,
        onCodeChange = { form.retainedCode = it.filter(Char::isDigit) },
        name = form.retainedName,
        onNameChange = { form.retainedName = it },
        balance = null,
        onBalanceChange = null,
    )
}
