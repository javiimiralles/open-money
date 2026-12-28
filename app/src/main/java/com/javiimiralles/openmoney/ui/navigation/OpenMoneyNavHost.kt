package com.javiimiralles.openmoney.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.javiimiralles.openmoney.AppContainer
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.ui.components.RecurringNotice
import com.javiimiralles.openmoney.ui.screens.account.AccountDetailScreen
import com.javiimiralles.openmoney.ui.screens.account.AccountDetailViewModel
import com.javiimiralles.openmoney.ui.screens.account.AccountFormScreen
import com.javiimiralles.openmoney.ui.screens.account.AccountFormViewModel
import com.javiimiralles.openmoney.ui.screens.budgets.BudgetsScreen
import com.javiimiralles.openmoney.ui.screens.budgets.BudgetsViewModel
import com.javiimiralles.openmoney.ui.screens.category.CategoriesScreen
import com.javiimiralles.openmoney.ui.screens.category.CategoriesViewModel
import com.javiimiralles.openmoney.ui.screens.category.CategoryFormScreen
import com.javiimiralles.openmoney.ui.screens.category.CategoryFormViewModel
import com.javiimiralles.openmoney.ui.screens.dashboard.DashboardScreen
import com.javiimiralles.openmoney.ui.screens.dashboard.DashboardViewModel
import com.javiimiralles.openmoney.ui.screens.goals.GoalFormScreen
import com.javiimiralles.openmoney.ui.screens.goals.GoalFormViewModel
import com.javiimiralles.openmoney.ui.screens.goals.GoalsScreen
import com.javiimiralles.openmoney.ui.screens.goals.GoalsViewModel
import com.javiimiralles.openmoney.ui.screens.rates.ExchangeRatesScreen
import com.javiimiralles.openmoney.ui.screens.rates.ExchangeRatesViewModel
import com.javiimiralles.openmoney.ui.screens.recurring.RecurringFormScreen
import com.javiimiralles.openmoney.ui.screens.recurring.RecurringFormViewModel
import com.javiimiralles.openmoney.ui.screens.recurring.RecurringHostViewModel
import com.javiimiralles.openmoney.ui.screens.recurring.RecurringScreen
import com.javiimiralles.openmoney.ui.screens.recurring.RecurringViewModel
import com.javiimiralles.openmoney.ui.screens.settings.SettingsScreen
import com.javiimiralles.openmoney.ui.screens.settings.SettingsViewModel
import com.javiimiralles.openmoney.ui.screens.stats.StatsScreen
import com.javiimiralles.openmoney.ui.screens.stats.StatsViewModel
import com.javiimiralles.openmoney.ui.screens.transaction.TransactionFormScreen
import com.javiimiralles.openmoney.ui.screens.transaction.TransactionFormViewModel
import com.javiimiralles.openmoney.ui.screens.transactions.TransactionsScreen
import com.javiimiralles.openmoney.ui.screens.transactions.TransactionsViewModel
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Spacing

private data class TopLevelTab(
    val route: Any,
    val label: String,
    val icon: ImageVector,
    val matches: (androidx.navigation.NavDestination?) -> Boolean,
)

private val TOP_LEVEL_TABS = listOf(
    TopLevelTab(DashboardRoute, "Panel", Icons.Rounded.AccountBalanceWallet) { it?.hasRoute<DashboardRoute>() == true },
    TopLevelTab(TransactionsRoute, "Movimientos", Icons.AutoMirrored.Rounded.ReceiptLong) { it?.hasRoute<TransactionsRoute>() == true },
    TopLevelTab(StatsRoute, "Estadísticas", Icons.Rounded.BarChart) { it?.hasRoute<StatsRoute>() == true },
    TopLevelTab(SettingsRoute, "Ajustes", Icons.Rounded.Settings) { it?.hasRoute<SettingsRoute>() == true },
)

@Composable
fun OpenMoneyNavHost(
    container: AppContainer,
    recurringHostViewModel: RecurringHostViewModel,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevel = TOP_LEVEL_TABS.any { it.matches(currentDestination) }
    val notice by recurringHostViewModel.notice.collectAsStateWithLifecycle()

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateToFilteredTransactions(preset: TransactionFilterPreset) {
        container.transactionFilterPresetBus.emit(preset)
        navigateTopLevel(TransactionsRoute)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Box(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (isTopLevel && useRail) {
                    NavigationRail(
                        containerColor = colors.surfaceElevated,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        TOP_LEVEL_TABS.forEach { tab ->
                            val selected = tab.matches(currentDestination)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(tab.route) },
                                icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = if (selected) typography.captionStrong else typography.caption,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.onInk,
                                    selectedTextColor = colors.ink,
                                    unselectedIconColor = colors.textMuted,
                                    unselectedTextColor = colors.textMuted,
                                    indicatorColor = colors.ink,
                                ),
                            )
                        }
                    }
                    VerticalDivider(thickness = Hairline.width, color = colors.border)
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = colors.canvas,
                    bottomBar = {
                        if (isTopLevel && !useRail) {
                            Column {
                                HorizontalDivider(thickness = Hairline.width, color = colors.border)
                                NavigationBar(
                                    containerColor = colors.surfaceElevated,
                                    tonalElevation = 0.dp,
                                ) {
                                    TOP_LEVEL_TABS.forEach { tab ->
                                        val selected = tab.matches(currentDestination)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTopLevel(tab.route) },
                                            icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
                                            label = {
                                                Text(
                                                    text = tab.label,
                                                    style = (if (selected) typography.captionStrong else typography.caption)
                                                        .copy(fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = (-0.2).sp),
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = colors.onInk,
                                                selectedTextColor = colors.ink,
                                                unselectedIconColor = colors.textMuted,
                                                unselectedTextColor = colors.textMuted,
                                                indicatorColor = colors.ink,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = DashboardRoute,
                        enterTransition = { fadeIn(animationSpec = tween(180)) },
                        exitTransition = { fadeOut(animationSpec = tween(140)) },
                        popEnterTransition = { fadeIn(animationSpec = tween(180)) },
                        popExitTransition = { fadeOut(animationSpec = tween(140)) },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        composable<DashboardRoute> {
                            val vm: DashboardViewModel = viewModel(
                                factory = DashboardViewModel.factory(
                                    container.accountsRepository,
                                    container.exchangeRatesRepository,
                                    container.transactionsRepository,
                                    container.budgetsRepository,
                                    container.savingsGoalsRepository,
                                    container.recurringRulesRepository,
                                    container.settingsRepository,
                                ),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            DashboardScreen(
                                uiState = uiState,
                                onToggleBalancesHidden = vm::toggleBalancesHidden,
                                onAccountClick = { id -> navController.navigate(AccountDetailRoute(accountId = id)) },
                                onAddAccountClick = { navController.navigate(AccountFormRoute()) },
                                onTransactionClick = { id -> navController.navigate(TransactionFormRoute(transactionId = id)) },
                                onQuickAction = { type -> navController.navigate(TransactionFormRoute(initialType = type.dbValue)) },
                                onViewAllTransactions = { navigateTopLevel(TransactionsRoute) },
                                onOpenStats = { navigateTopLevel(StatsRoute) },
                                onOpenBudgets = { navController.navigate(BudgetsRoute) },
                                onOpenGoals = { navController.navigate(GoalsRoute) },
                                onOpenRecurring = { navController.navigate(RecurringRoute) },
                                onOpenExchangeRates = { navController.navigate(ExchangeRatesRoute) },
                            )
                        }

                        composable<TransactionsRoute> {
                            val context = LocalContext.current
                            val vm: TransactionsViewModel = viewModel(
                                factory = TransactionsViewModel.factory(
                                    container.accountsRepository,
                                    container.categoriesRepository,
                                    container.transactionsRepository,
                                    container.transactionFilterPresetBus,
                                ),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            TransactionsScreen(
                                uiState = uiState,
                                onSearchChange = vm::setSearch,
                                onTypeChange = vm::setType,
                                onToggleType = vm::toggleType,
                                onToggleMonth = vm::toggleMonthRange,
                                onAccountChange = vm::setAccountId,
                                onCategoryChange = vm::setCategoryId,
                                onFromDateChange = vm::setFromDate,
                                onToDateChange = vm::setToDate,
                                onMinAmountChange = vm::setMinAmount,
                                onMaxAmountChange = vm::setMaxAmount,
                                onSortOrderChange = vm::setSortOrder,
                                onResetFilters = vm::resetFilters,
                                onLoadMore = vm::loadMore,
                                onTransactionClick = { id -> navController.navigate(TransactionFormRoute(transactionId = id)) },
                                onAddTransaction = { navController.navigate(TransactionFormRoute(initialType = TransactionType.EXPENSE.dbValue)) },
                                onExportFilteredCsv = { vm.exportFilteredCsv(context) },
                                onDismissCsvMessage = vm::dismissCsvMessage,
                            )
                        }

                        composable<StatsRoute> {
                            val vm: StatsViewModel = viewModel(
                                factory = StatsViewModel.factory(
                                    container.transactionsRepository,
                                    container.accountsRepository,
                                    container.budgetsRepository,
                                    container.exchangeRatesRepository,
                                ),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            StatsScreen(
                                uiState = uiState,
                                onTabChange = vm::setTab,
                                onPeriodChange = vm::setPeriod,
                                onPreviousMonth = vm::previousMonth,
                                onNextMonth = vm::nextMonth,
                                onCustomRangeChange = vm::setCustomRange,
                                onCategoryTypeChange = vm::setCategoryType,
                                onSelectCategoryIndex = vm::setSelectedCategoryIndex,
                                onViewCategoryMovements = { segment ->
                                    navigateToFilteredTransactions(
                                        TransactionFilterPreset(
                                            type = uiState.categoryType,
                                            categoryId = segment.categoryId,
                                            fromDate = uiState.activeRange.fromDate,
                                            toDate = uiState.activeRange.toDate,
                                        ),
                                    )
                                },
                                onViewDayMovements = { date ->
                                    navigateToFilteredTransactions(
                                        TransactionFilterPreset(
                                            type = TransactionType.EXPENSE,
                                            fromDate = date,
                                            toDate = date,
                                        ),
                                    )
                                },
                                onViewMerchantMovements = { note ->
                                    navigateToFilteredTransactions(
                                        TransactionFilterPreset(
                                            type = TransactionType.EXPENSE,
                                            fromDate = uiState.activeRange.fromDate,
                                            toDate = uiState.activeRange.toDate,
                                            search = note,
                                        ),
                                    )
                                },
                                onOpenTransaction = { id -> navController.navigate(TransactionFormRoute(transactionId = id)) },
                                onOpenExchangeRates = { navController.navigate(ExchangeRatesRoute) },
                            )
                        }

                        composable<SettingsRoute> {
                            val context = LocalContext.current
                            val vm: SettingsViewModel = viewModel(
                                factory = SettingsViewModel.factory(
                                    container.backupRepository,
                                    container.transactionsRepository,
                                    container.devSeedRepository,
                                    container.settingsRepository,
                                ),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            SettingsScreen(
                                uiState = uiState,
                                onManageRecurring = { navController.navigate(RecurringRoute) },
                                onManageBudgets = { navController.navigate(BudgetsRoute) },
                                onManageGoals = { navController.navigate(GoalsRoute) },
                                onManageCategories = { navController.navigate(CategoriesRoute) },
                                onManageExchangeRates = { navController.navigate(ExchangeRatesRoute) },
                                onAppearanceModeChange = vm::setAppearanceMode,
                                onBalancesHiddenChange = vm::setBalancesHidden,
                                onExportBackup = { vm.exportBackup(context) },
                                onImportBackupUri = { uri -> vm.importBackup(context, uri) },
                                onExportCsv = { vm.exportCsv(context) },
                                onSeedDevData = vm::seedDevData,
                                onClearDevData = vm::clearAllDevData,
                            )
                        }

                        composable<AccountDetailRoute> { entry ->
                            val route = entry.toRoute<AccountDetailRoute>()
                            val vm: AccountDetailViewModel = viewModel(
                                factory = AccountDetailViewModel.factory(
                                    route.accountId,
                                    container.accountsRepository,
                                    container.exchangeRatesRepository,
                                    container.transactionsRepository,
                                    container.settingsRepository,
                                ),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            SecondaryScreenScaffold(
                                title = uiState.account?.name ?: "Cuenta",
                                onBack = { navController.popBackStack() },
                                actionIcon = Icons.Rounded.Edit,
                                actionContentDescription = "Editar cuenta",
                                onAction = { navController.navigate(AccountFormRoute(accountId = route.accountId)) },
                            ) {
                                AccountDetailScreen(
                                    uiState = uiState,
                                    onQuickAction = { type ->
                                        navController.navigate(
                                            TransactionFormRoute(
                                                initialType = type.dbValue,
                                                initialAccountId = route.accountId,
                                            ),
                                        )
                                    },
                                    onTransactionClick = { id -> navController.navigate(TransactionFormRoute(transactionId = id)) },
                                    onViewAllTransactions = {
                                        navigateToFilteredTransactions(TransactionFilterPreset(accountId = route.accountId))
                                    },
                                    onReconcile = vm::reconcileBalance,
                                    onClearReconcileError = vm::clearReconcileError,
                                    onAccountMissing = { navController.popBackStack() },
                                )
                            }
                        }

                        composable<AccountFormRoute> { entry ->
                            val route = entry.toRoute<AccountFormRoute>()
                            val vm: AccountFormViewModel = viewModel(
                                factory = AccountFormViewModel.factory(route.accountId, container.accountsRepository),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            SecondaryScreenScaffold(
                                title = if (uiState.isEditing) "Editar cuenta" else "Nueva cuenta",
                                onBack = { navController.popBackStack() },
                            ) {
                                AccountFormScreen(
                                    uiState = uiState,
                                    onNameChange = vm::setName,
                                    onIdentifierChange = vm::setIdentifier,
                                    onCurrencyChange = vm::setCurrency,
                                    onInitialBalanceChange = vm::setInitialBalance,
                                    onColorChange = vm::setColor,
                                    onIsPrimaryChange = vm::setIsPrimary,
                                    onSave = { vm.save { navController.popBackStack() } },
                                    onRequestDelete = vm::checkDelete,
                                    onConfirmDelete = { vm.performDelete { navController.popBackStack() } },
                                )
                            }
                        }

                        composable<TransactionFormRoute> { entry ->
                            val route = entry.toRoute<TransactionFormRoute>()
                            val initialType = runCatching {
                                route.initialType?.let(TransactionType::fromDb)
                            }.getOrNull() ?: TransactionType.EXPENSE
                            val vm: TransactionFormViewModel = viewModel(
                                factory = TransactionFormViewModel.factory(
                                    route.transactionId,
                                    initialType,
                                    route.initialAccountId,
                                    route.duplicateFromId,
                                    container.accountsRepository,
                                    container.categoriesRepository,
                                    container.exchangeRatesRepository,
                                    container.transactionsRepository,
                                ),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            SecondaryScreenScaffold(
                                title = if (uiState.isEditing) "Editar movimiento" else "Nuevo movimiento",
                                onBack = { navController.popBackStack() },
                            ) {
                                TransactionFormScreen(
                                    uiState = uiState,
                                    onTypeChange = vm::setType,
                                    onDateChange = vm::setDate,
                                    onAmountChange = vm::setAmount,
                                    onAppendOperator = vm::appendOperator,
                                    onAccountChange = vm::setAccountId,
                                    onDestinationAccountChange = vm::setDestinationAccountId,
                                    onFxRateChange = vm::setFxRate,
                                    onDestinationAmountChange = vm::setDestinationAmount,
                                    onCategoryChange = vm::setCategoryId,
                                    onNotesChange = vm::setNotes,
                                    onSave = { vm.save { navController.popBackStack() } },
                                    onDuplicate = { sourceId ->
                                        navController.navigate(TransactionFormRoute(duplicateFromId = sourceId))
                                    },
                                    onMakeRecurring = { sourceId ->
                                        navController.navigate(RecurringFormRoute(prefillFromTransactionId = sourceId))
                                    },
                                    onConfirmDelete = { vm.delete { navController.popBackStack() } },
                                )
                            }
                        }

                        composable<CategoriesRoute> {
                            val vm: CategoriesViewModel = viewModel(
                                factory = CategoriesViewModel.factory(container.categoriesRepository),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            SecondaryScreenScaffold(
                                title = "Categorías",
                                onBack = { navController.popBackStack() },
                                actionIcon = Icons.Rounded.Add,
                                actionContentDescription = "Nueva categoría",
                                onAction = { navController.navigate(CategoryFormRoute()) },
                            ) {
                                CategoriesScreen(
                                    uiState = uiState,
                                    onCategoryClick = { id -> navController.navigate(CategoryFormRoute(categoryId = id)) },
                                )
                            }
                        }

                        composable<CategoryFormRoute> { entry ->
                            val route = entry.toRoute<CategoryFormRoute>()
                            val vm: CategoryFormViewModel = viewModel(
                                factory = CategoryFormViewModel.factory(route.categoryId, container.categoriesRepository),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            SecondaryScreenScaffold(
                                title = if (uiState.isEditing) "Editar categoría" else "Nueva categoría",
                                onBack = { navController.popBackStack() },
                            ) {
                                CategoryFormScreen(
                                    uiState = uiState,
                                    onNameChange = vm::setName,
                                    onIconChange = vm::setIcon,
                                    onKindChange = vm::setKind,
                                    onSave = { vm.save { navController.popBackStack() } },
                                    onRequestDelete = vm::checkDelete,
                                    onConfirmDelete = { vm.performDelete { navController.popBackStack() } },
                                )
                            }
                        }

                        composable<RecurringRoute> {
                            val vm: RecurringViewModel = viewModel(
                                factory = RecurringViewModel.factory(
                                    container.recurringRulesRepository,
                                    container.exchangeRatesRepository,
                                ),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            SecondaryScreenScaffold(
                                title = "Pagos recurrentes",
                                onBack = { navController.popBackStack() },
                                actionIcon = Icons.Rounded.Add,
                                actionContentDescription = "Nueva regla",
                                onAction = { navController.navigate(RecurringFormRoute()) },
                            ) {
                                RecurringScreen(
                                    uiState = uiState,
                                    onRuleClick = { id -> navController.navigate(RecurringFormRoute(ruleId = id)) },
                                    onToggleActive = vm::toggleActive,
                                )
                            }
                        }

                        composable<RecurringFormRoute> { entry ->
                            val route = entry.toRoute<RecurringFormRoute>()
                            val vm: RecurringFormViewModel = viewModel(
                                factory = RecurringFormViewModel.factory(
                                    route.ruleId,
                                    route.prefillFromTransactionId,
                                    container.accountsRepository,
                                    container.categoriesRepository,
                                    container.exchangeRatesRepository,
                                    container.recurringRulesRepository,
                                    container.transactionsRepository,
                                ),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            SecondaryScreenScaffold(
                                title = if (uiState.isEditing) "Editar regla" else "Nueva regla",
                                onBack = { navController.popBackStack() },
                            ) {
                                RecurringFormScreen(
                                    uiState = uiState,
                                    onTypeChange = vm::setType,
                                    onAmountChange = vm::setAmount,
                                    onAccountChange = vm::setAccountId,
                                    onDestinationAccountChange = vm::setDestinationAccountId,
                                    onFxRateChange = vm::setFxRate,
                                    onDestinationAmountChange = vm::setDestinationAmount,
                                    onCategoryChange = vm::setCategoryId,
                                    onFrequencyChange = vm::setFrequency,
                                    onIntervalDaysChange = vm::setIntervalDays,
                                    onNextExecutionChange = vm::setNextExecution,
                                    onActiveChange = vm::setActive,
                                    onNotesChange = vm::setNotes,
                                    onSave = { vm.save { navController.popBackStack() } },
                                    onToggleActive = vm::toggleActive,
                                    onConfirmDelete = { vm.delete { navController.popBackStack() } },
                                )
                            }
                        }

                        composable<BudgetsRoute> {
                            val vm: BudgetsViewModel = viewModel(
                                factory = BudgetsViewModel.factory(
                                    container.budgetsRepository,
                                    container.categoriesRepository,
                                    container.transactionsRepository,
                                    container.exchangeRatesRepository,
                                ),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            var showAddSheet by remember { mutableStateOf(false) }
                            SecondaryScreenScaffold(
                                title = "Presupuestos",
                                onBack = { navController.popBackStack() },
                                actionIcon = Icons.Rounded.Add,
                                actionContentDescription = "Nuevo presupuesto",
                                onAction = {
                                    vm.clearError()
                                    showAddSheet = true
                                },
                            ) {
                                BudgetsScreen(
                                    uiState = uiState,
                                    showAddSheet = showAddSheet,
                                    onDismissAddSheet = { showAddSheet = false },
                                    onRequestAddSheet = { showAddSheet = true },
                                    onPreviousMonth = vm::previousMonth,
                                    onNextMonth = vm::nextMonth,
                                    onAddBudget = vm::addBudget,
                                    onUpdateBudget = vm::updateBudget,
                                    onDeleteBudget = vm::deleteBudget,
                                    onClearError = vm::clearError,
                                    onViewCategoryMovements = { categoryId, ym ->
                                        navigateToFilteredTransactions(
                                            TransactionFilterPreset(
                                                type = TransactionType.EXPENSE,
                                                categoryId = categoryId,
                                                fromDate = ym.atDay(1).toString(),
                                                toDate = ym.atEndOfMonth().toString(),
                                            ),
                                        )
                                    },
                                )
                            }
                        }

                        composable<GoalsRoute> {
                            val vm: GoalsViewModel = viewModel(
                                factory = GoalsViewModel.factory(
                                    container.savingsGoalsRepository,
                                    container.accountsRepository,
                                    container.exchangeRatesRepository,
                                ),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            SecondaryScreenScaffold(
                                title = "Metas de ahorro",
                                onBack = { navController.popBackStack() },
                                actionIcon = Icons.Rounded.Add,
                                actionContentDescription = "Nueva meta",
                                onAction = { navController.navigate(GoalFormRoute()) },
                            ) {
                                GoalsScreen(
                                    uiState = uiState,
                                    onTabChange = vm::setTab,
                                    onGoalClick = { id -> navController.navigate(GoalFormRoute(goalId = id)) },
                                    onAddGoal = { navController.navigate(GoalFormRoute()) },
                                    onTransferClick = {
                                        navController.navigate(TransactionFormRoute(initialType = TransactionType.TRANSFER.dbValue))
                                    },
                                    onAdjustGoal = vm::adjustGoalAmount,
                                    onClearError = vm::clearError,
                                )
                            }
                        }

                        composable<GoalFormRoute> { entry ->
                            val route = entry.toRoute<GoalFormRoute>()
                            val vm: GoalFormViewModel = viewModel(
                                factory = GoalFormViewModel.factory(
                                    route.goalId,
                                    container.savingsGoalsRepository,
                                    container.accountsRepository,
                                ),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            SecondaryScreenScaffold(
                                title = if (uiState.isEditing) "Editar meta" else "Nueva meta",
                                onBack = { navController.popBackStack() },
                            ) {
                                GoalFormScreen(
                                    uiState = uiState,
                                    onNameChange = vm::setName,
                                    onTargetAmountChange = vm::setTargetAmount,
                                    onCurrentAmountChange = vm::setCurrentAmount,
                                    onLinkedAccountChange = vm::setLinkedAccountId,
                                    onTargetDateChange = vm::setTargetDate,
                                    onIconChange = vm::setIcon,
                                    onColorChange = vm::setColor,
                                    onNotesChange = vm::setNotes,
                                    onSave = { vm.save { navController.popBackStack() } },
                                    onToggleArchived = { vm.toggleArchived { navController.popBackStack() } },
                                    onConfirmDelete = { vm.delete { navController.popBackStack() } },
                                )
                            }
                        }

                        composable<ExchangeRatesRoute> {
                            val vm: ExchangeRatesViewModel = viewModel(
                                factory = ExchangeRatesViewModel.factory(
                                    container.accountsRepository,
                                    container.exchangeRatesRepository,
                                ),
                            )
                            val uiState by vm.uiState.collectAsStateWithLifecycle()
                            var showAddSheet by remember { mutableStateOf(false) }
                            SecondaryScreenScaffold(
                                title = "Tipos de cambio",
                                onBack = { navController.popBackStack() },
                                actionIcon = if (uiState.availableToAdd.isNotEmpty()) Icons.Rounded.Add else null,
                                actionContentDescription = "Añadir divisa",
                                onAction = if (uiState.availableToAdd.isNotEmpty()) {
                                    {
                                        vm.clearError()
                                        showAddSheet = true
                                    }
                                } else {
                                    null
                                },
                            ) {
                                ExchangeRatesScreen(
                                    uiState = uiState,
                                    showAddSheet = showAddSheet,
                                    onDismissAddSheet = { showAddSheet = false },
                                    onSaveRate = vm::saveRate,
                                    onClearError = vm::clearError,
                                )
                            }
                        }
                    }
                }
            }

            notice?.let { activeBatch ->
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(
                            bottom = if (isTopLevel && !useRail) 96.dp else Spacing.xl,
                            start = Spacing.screen,
                            end = Spacing.screen,
                        ),
                ) {
                    RecurringNotice(
                        count = activeBatch.count,
                        onUndo = recurringHostViewModel::undo,
                        onDismiss = recurringHostViewModel::dismiss,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SecondaryScreenScaffold(
    title: String,
    onBack: () -> Unit,
    actionIcon: ImageVector? = null,
    actionContentDescription: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            windowInsets = WindowInsets(0, 0, 0, 0),
            title = { Text(text = title, style = typography.topBarTitle, color = colors.ink) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = colors.ink,
                    )
                }
            },
            actions = {
                if (actionIcon != null && onAction != null) {
                    IconButton(onClick = onAction) {
                        Icon(
                            imageVector = actionIcon,
                            contentDescription = actionContentDescription,
                            tint = colors.ink,
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.canvas,
                titleContentColor = colors.ink,
                navigationIconContentColor = colors.ink,
            ),
        )
        HorizontalDivider(thickness = Hairline.width, color = colors.border)
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}
