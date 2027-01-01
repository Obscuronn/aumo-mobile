package com.aumomobile.app.reports.financials

data class AccountAmount(
    val referenceNumber: Int,
    val accountName: String,
    val amount: Double,
)

data class IncomeStatementReport(
    val success: Boolean,
    val hasPeriodSelected: Boolean,
    val selectedPeriodName: String?,
    val asOfDate: String?,
    val revenueAccounts: List<AccountAmount>,
    val totalRevenue: Double,
    val expenseAccounts: List<AccountAmount>,
    val totalExpenses: Double,
    val operatingIncome: Double,
    val otherIncomeAccounts: List<AccountAmount>,
    val otherExpenseAccounts: List<AccountAmount>,
    val totalOtherIncome: Double,
    val totalOtherExpenses: Double,
    val netIncome: Double,
)

data class RetainedEarningsReport(
    val success: Boolean,
    val hasPeriodSelected: Boolean,
    val selectedPeriodName: String?,
    val beginningRetainedEarnings: Double,
    val netIncome: Double,
    val dividendsOrDraws: Double,
    val endingRetainedEarnings: Double,
)
