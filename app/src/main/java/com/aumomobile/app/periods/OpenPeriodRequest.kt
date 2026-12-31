package com.aumomobile.app.periods

// Validasi lokal; mengembalikan null dan mengisi errorText bila isian tidak sah.
internal fun OpenPeriodFormState.buildRequest(): CreatePeriodRequest? {
    errorText = null
    val monthInt = month.toIntOrNull()
    val yearInt = year.toIntOrNull()
    if (monthInt == null || monthInt !in 1..12) return fail("Month must be between 1 and 12.")
    if (yearInt == null || yearInt !in 2000..2100) return fail("Year must be between 2000 and 2100.")
    return if (hasExisting) existingRequest(monthInt, yearInt) else newRequest(monthInt, yearInt)
}

private fun OpenPeriodFormState.fail(message: String): CreatePeriodRequest? {
    errorText = message
    return null
}

private fun OpenPeriodFormState.existingRequest(
    monthInt: Int,
    yearInt: Int,
): CreatePeriodRequest? {
    val cashId = selectedCashAccount?.id
    val bankId = selectedBankAccount?.id
    val retainedId = selectedRetainedAccount?.id
    if (cashId == null || bankId == null || retainedId == null) {
        return fail("Select the Cash, Bank, and Retained Earnings accounts.")
    }
    if (cashId == bankId) return fail("Cash Account and Bank Account cannot be the same.")
    return CreatePeriodRequest(
        month = monthInt,
        year = yearInt,
        setupMode = CreatePeriodRequest.MODE_LOAD_EXISTING,
        cashAccountId = cashId,
        bankAccountId = bankId,
        retainedEarningsAccountId = retainedId,
    )
}

private fun OpenPeriodFormState.newRequest(
    monthInt: Int,
    yearInt: Int,
): CreatePeriodRequest? {
    val required = listOf(cashCode, cashName, bankCode, bankName, retainedCode, retainedName)
    if (required.any { it.isBlank() }) return fail("Complete all account fields (code and name).")
    if (setOf(cashCode, bankCode, retainedCode).size < 3) {
        return fail("Account codes must be different from each other.")
    }
    return CreatePeriodRequest(
        month = monthInt,
        year = yearInt,
        setupMode = CreatePeriodRequest.MODE_CREATE_NEW,
        cashAccountCode = cashCode,
        cashAccountName = cashName.trim(),
        cashBalance = cashBalance.toDoubleOrNull(),
        bankAccountCode = bankCode,
        bankAccountName = bankName.trim(),
        bankBalance = bankBalance.toDoubleOrNull(),
        retainedEarningsAccountCode = retainedCode,
        retainedEarningsAccountName = retainedName.trim(),
    )
}
