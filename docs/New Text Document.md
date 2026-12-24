```text
.
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/
│   └── libs.versions.toml           # Manajemen versi (Ktor, Compose, Serialization, dll.)
├── gradle.properties
└── composeApp/
    ├── build.gradle.kts
    └── src/
        ├── commonMain/              # 100% Kotlin murni (UI, Logika, API, Validasi)
        │   ├── composeResources/    # Pengganti folder public/
        │   │   ├── drawable/
        │   │   │   └── favicon.png
        │   │   └── font/
        │   │       ├── inter_bold.ttf
        │   │       ├── inter_italic.ttf
        │   │       ├── inter_medium.ttf
        │   │       ├── inter_regular.ttf
        │   │       └── inter_semibold.ttf
        │   └── kotlin/com/app/
        │       ├── App.kt           # Entry UI utama & Navigation Host
        │       ├── core/            # Pengganti lib/ & hooks/
        │       │   ├── network/
        │       │   │   ├── ApiClient.kt         # Ktor HttpClient (pengganti apiClient.ts & RTK)
        │       │   │   └── ApiError.kt          # Pengganti rtk-error.ts
        │       │   ├── bridge/
        │       │   │   └── DesktopBridge.kt     # expect class/interface untuk interop
        │       │   ├── state/
        │       │   │   └── AppStore.kt          # StateFlow global (pengganti redux/store.ts)
        │       │   ├── utils/
        │       │   │   ├── Formatters.kt        # Format mata uang & tanggal
        │       │   │   └── WindowSize.kt        # Pengganti use-mobile.ts
        │       │   └── validation/
        │       │       ├── AuthValidation.kt
        │       │       ├── ChartOfAccountsValidation.kt
        │       │       ├── JournalEntryValidation.kt
        │       │       └── PeriodValidation.kt
        │       ├── navigation/      # Pengganti router.tsx & routes/
        │       │   ├── AppRoute.kt              # Sealed class/interface rute (type-safe)
        │       │   ├── AppRouter.kt
        │       │   └── SessionGuard.kt          # Pengganti protected.tsx / public.tsx
        │       ├── theme/           # Pengganti folder styles/ (13 file CSS dilebur ke sini)
        │       │   ├── Color.kt                 # tokens.css, dark-elements.css, theme.css
        │       │   ├── Type.kt                  # fonts.css (Inter)
        │       │   ├── Shape.kt
        │       │   └── AppTheme.kt
        │       ├── ui/              # Pengganti components/
        │       │   ├── layout/
        │       │   │   ├── AuthenticatedLayout.kt
        │       │   │   ├── AppFooter.kt
        │       │   │   ├── sidebar/
        │       │   │   │   ├── AppSidebar.kt
        │       │   │   │   ├── AppSidebarHeader.kt
        │       │   │   │   ├── AppSidebarNav.kt
        │       │   │   │   ├── SidebarNavConfig.kt
        │       │   │   │   ├── SidebarNavUser.kt
        │       │   │   │   └── SidebarUserViewModel.kt
        │       │   │   └── topbar/
        │       │   │       ├── AppTopbar.kt
        │       │   │       ├── NotificationPopover.kt
        │       │   │       └── TopBarStatus.kt
        │       │   ├── about/
        │       │   │   ├── AboutModal.kt
        │       │   │   ├── AboutModalHeader.kt
        │       │   │   ├── AboutReleaseStatusCard.kt
        │       │   │   └── ReleaseUpdaterViewModel.kt
        │       │   └── components/  # Pengganti components/ui/ (di atas Material 3)
        │       │       ├── AppAlertDialog.kt
        │       │       ├── AppAvatar.kt
        │       │       ├── AppBadge.kt
        │       │       ├── AppBreadcrumb.kt
        │       │       ├── AppButton.kt
        │       │       ├── AppCard.kt
        │       │       ├── AppDataTable.kt      # Pengganti table.tsx
        │       │       ├── AppDialog.kt
        │       │       ├── AppDropdownMenu.kt
        │       │       ├── AppInput.kt
        │       │       ├── AppPopover.kt
        │       │       ├── AppSelect.kt
        │       │       ├── AppSkeleton.kt
        │       │       ├── AppSnackbar.kt       # Pengganti sonner.tsx
        │       │       ├── AppTabs.kt
        │       │       └── AppTooltip.kt
        │       └── features/
        │           ├── auth/
        │           │   ├── data/
        │           │   │   ├── AuthApi.kt
        │           │   │   └── AuthModels.kt
        │           │   ├── state/
        │           │   │   ├── AuthViewModel.kt       # Gabungan hook controller, submit, throttle
        │           │   │   └── AuthUiState.kt
        │           │   └── ui/
        │           │       ├── LoginScreen.kt
        │           │       ├── RegisterScreen.kt
        │           │       └── components/
        │           │           ├── AuthCredentialsForm.kt
        │           │           ├── AuthFormHeader.kt
        │           │           ├── AuthPasswordField.kt
        │           │           ├── AuthStatusAlert.kt
        │           │           └── GoogleAuthButton.kt
        │           ├── chartofaccounts/
        │           │   ├── data/
        │           │   │   ├── ChartOfAccountsApi.kt
        │           │   │   └── AccountModels.kt
        │           │   ├── state/
        │           │   │   └── ChartOfAccountsViewModel.kt
        │           │   └── ui/
        │           │       ├── ChartOfAccountsScreen.kt
        │           │       └── components/
        │           │           ├── AccountsTable.kt
        │           │           ├── AddAccountDialog.kt
        │           │           ├── EditAccountDialog.kt
        │           │           └── DeleteAccountAlertDialog.kt
        │           ├── dashboard/
        │           │   ├── data/
        │           │   │   └── DashboardApi.kt
        │           │   ├── state/
        │           │   │   └── DashboardViewModel.kt
        │           │   └── ui/
        │           │       ├── DashboardScreen.kt
        │           │       └── components/
        │           │           ├── AiSummaryCard.kt
        │           │           ├── DashboardTables.kt
        │           │           └── charts/            # Gambar pakai Compose Canvas / library chart KMP
        │           │               ├── ExpenseDonutChart.kt
        │           │               ├── ExpenseRevenueBarChart.kt
        │           │               └── RevenueLineChart.kt
        │           ├── home/
        │           │   ├── data/HomeApi.kt
        │           │   ├── state/MarketIndicatorsViewModel.kt
        │           │   └── ui/
        │           │       ├── HomeScreen.kt
        │           │       └── MarketIndicatorsCard.kt
        │           ├── journalentry/
        │           │   ├── data/JournalEntryApi.kt
        │           │   ├── state/JournalEntryViewModel.kt
        │           │   └── ui/
        │           │       ├── JournalEntryScreen.kt
        │           │       └── components/
        │           │           ├── JournalAlerts.kt
        │           │           ├── JournalEntryHeader.kt
        │           │           ├── JournalEntryFooter.kt
        │           │           ├── JournalFormActions.kt
        │           │           ├── JournalLinesTable.kt
        │           │           └── TransactionInfoCard.kt
        │           ├── landing/
        │           │   └── ui/
        │           │       ├── LandingScreen.kt
        │           │       ├── LandingLeft.kt
        │           │       ├── LandingRight.kt
        │           │       └── AuthDialog.kt
        │           ├── periods/
        │           │   ├── data/PeriodsApi.kt
        │           │   ├── state/PeriodsViewModel.kt
        │           │   └── ui/
        │           │       ├── PeriodsScreen.kt
        │           │       └── components/
        │           │           ├── CreatePeriodForm.kt
        │           │           ├── PeriodSelectionCard.kt
        │           │           ├── PeriodsTable.kt
        │           │           └── PermanentAccountsSetupCard.kt
        │           ├── reports/
        │           │   ├── data/ReportsApi.kt
        │           │   ├── common/                    # State kosong / loading / error yang dipakai bareng
        │           │   │   ├── NoPeriodCard.kt
        │           │   │   ├── ReportErrorAlert.kt
        │           │   │   └── ReportLoadingState.kt
        │           │   ├── financialstatements/
        │           │   │   ├── IncomeStatementScreen.kt
        │           │   │   ├── RetainedEarningsScreen.kt
        │           │   │   ├── StatementOfCashFlowScreen.kt
        │           │   │   ├── StatementOfFinancialPositionScreen.kt
        │           │   │   └── components/
        │           │   ├── generalledgers/
        │           │   │   ├── PermanentLedgerScreen.kt
        │           │   │   ├── TemporaryLedgerScreen.kt
        │           │   │   └── components/
        │           │   ├── journals/
        │           │   │   ├── AdjustingJournalScreen.kt
        │           │   │   ├── ClosingJournalScreen.kt
        │           │   │   ├── GeneralJournalScreen.kt
        │           │   │   └── components/
        │           │   ├── trialbalances/
        │           │   │   ├── AdjustedTrialBalanceScreen.kt
        │           │   │   ├── PostClosingTrialBalanceScreen.kt
        │           │   │   ├── UnadjustedTrialBalanceScreen.kt
        │           │   │   └── components/
        │           │   ├── worksheet/
        │           │   │   ├── WorksheetModels.kt
        │           │   │   ├── WorksheetUtils.kt
        │           │   │   ├── WorksheetScreen.kt
        │           │   │   └── WorksheetTable.kt
        │           │   └── ReportsHubScreen.kt        # Pengganti reports-page/
        │           └── settings/
        │               ├── data/SettingsApi.kt
        │               ├── state/SettingsViewModel.kt
        │               └── ui/
        │                   ├── SettingsScreen.kt
        │                   └── components/
        │                       ├── AccountSettingsTab.kt
        │                       ├── AppearanceSettingsTab.kt
        │                       └── SecuritySettingsTab.kt
        └── wasmJsMain/              # Khusus target browser (Wasm)
            ├── kotlin/com/app/
            │   ├── main.kt                  # Entry point ComposeViewport(document.body!!)
            │   └── core/bridge/
            │       └── DesktopBridge.wasmJs.kt  # actual implementation untuk window.external / JS bridge
            └── resources/
                ├── index.html               # HTML shell pemuat file .wasm
                └── favicon.ico
```
