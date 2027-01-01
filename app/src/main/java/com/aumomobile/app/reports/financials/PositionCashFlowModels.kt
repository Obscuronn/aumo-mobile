package com.aumomobile.app.reports.financials

// accountId di sini SELALU 0 (backend belum mengirim id akun sungguhan untuk
// baris Neraca, hanya referenceNumber+accountName+amount) — jangan dipakai
// sebagai kunci navigasi/edit.
data class FinancialPositionLine(
    val accountId: Int,
    val referenceNumber: Int,
    val accountName: String,
    val amount: Double,
)

data class FinancialPositionReport(
    val success: Boolean,
    val hasPeriodSelected: Boolean,
    val selectedPeriodName: String?,
    val assetAccounts: List<FinancialPositionLine>,
    val totalAssets: Double,
    val liabilityAccounts: List<FinancialPositionLine>,
    val totalLiabilities: Double,
    val equityAccounts: List<FinancialPositionLine>,
    val totalEquity: Double,
    val totalLiabilitiesAndEquity: Double,
    val isBalanced: Boolean,
)

data class CashFlowLine(
    val description: String,
    val amount: Double,
)

data class CashFlowReport(
    val success: Boolean,
    val hasPeriodSelected: Boolean,
    val selectedPeriodName: String?,
    val operatingActivities: List<CashFlowLine>,
    val netCashFromOperating: Double,
    val investingActivities: List<CashFlowLine>,
    val netCashFromInvesting: Double,
    val financingActivities: List<CashFlowLine>,
    val netCashFromFinancing: Double,
    val netChangeInCash: Double,
    val beginningCash: Double,
    val endingCash: Double,
)
