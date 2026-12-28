package com.javiimiralles.openmoney.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object DashboardRoute

@Serializable
data object TransactionsRoute

@Serializable
data object StatsRoute

@Serializable
data object SettingsRoute

@Serializable
data class AccountDetailRoute(val accountId: Long)

@Serializable
data class AccountFormRoute(val accountId: Long? = null)

@Serializable
data class TransactionFormRoute(
    val transactionId: Long? = null,
    val initialType: String? = null,
    val initialAccountId: Long? = null,
    val duplicateFromId: Long? = null,
)

@Serializable
data object CategoriesRoute

@Serializable
data class CategoryFormRoute(val categoryId: Long? = null)

@Serializable
data object RecurringRoute

@Serializable
data class RecurringFormRoute(
    val ruleId: Long? = null,
    val prefillFromTransactionId: Long? = null,
)

@Serializable
data object BudgetsRoute

@Serializable
data object GoalsRoute

@Serializable
data class GoalFormRoute(val goalId: Long? = null)

@Serializable
data object ExchangeRatesRoute
