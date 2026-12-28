package com.javiimiralles.openmoney.data.model

enum class TransactionType(val dbValue: String) {
    INCOME("income"),
    EXPENSE("expense"),
    TRANSFER("transfer"),
    INVESTMENT("investment");

    companion object {
        fun fromDb(value: String): TransactionType =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown transaction type: $value")
    }
}

enum class CategoryKind(val dbValue: String) {
    INCOME("income"),
    EXPENSE("expense"),
    INVESTMENT("investment");

    companion object {
        fun fromDb(value: String): CategoryKind =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown category kind: $value")
    }
}

enum class RecurringRuleType(val dbValue: String) {
    INCOME("income"),
    EXPENSE("expense"),
    TRANSFER("transfer");

    companion object {
        fun fromDb(value: String): RecurringRuleType =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown recurring rule type: $value")
    }
}

enum class RecurrenceFrequency(val dbValue: String) {
    WEEKLY("weekly"),
    MONTHLY("monthly"),
    YEARLY("yearly"),
    EVERY_N_DAYS("every_n_days");

    companion object {
        fun fromDb(value: String): RecurrenceFrequency =
            entries.firstOrNull { it.dbValue == value }
                ?: throw IllegalArgumentException("Unknown recurrence frequency: $value")
    }
}

enum class TransactionSource(val dbValue: String) {
    MANUAL("manual"),
    RECURRING("recurring");

    companion object {
        fun fromDb(value: String): TransactionSource =
            entries.firstOrNull { it.dbValue == value } ?: MANUAL
    }
}

data class Account(
    val id: Long,
    val name: String,
    val identifier: String?,
    val currency: String,
    val initialBalance: Double,
    val color: String?,
    val isPrimary: Boolean,
    val createdAt: String,
    val updatedAt: String,
)

data class AccountWithBalance(
    val id: Long,
    val name: String,
    val identifier: String?,
    val currency: String,
    val initialBalance: Double,
    val color: String?,
    val isPrimary: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val balance: Double,
)

data class AccountListItem(
    val id: Long,
    val name: String,
    val identifier: String?,
    val currency: String,
    val initialBalance: Double,
    val color: String?,
    val isPrimary: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val balance: Double,
    val eurEquivalent: Double,
    val rateMissing: Boolean,
)

data class AccountInput(
    val name: String,
    val identifier: String?,
    val currency: String,
    val initialBalance: Double,
    val color: String? = null,
    val isPrimary: Boolean = false,
)

data class Category(
    val id: Long,
    val name: String,
    val kind: CategoryKind,
    val icon: String?,
)

data class CategoryInput(
    val name: String,
    val kind: CategoryKind,
    val icon: String? = null,
)

data class TransactionWithDetails(
    val id: Long,
    val type: TransactionType,
    val date: String,
    val amount: Double,
    val currency: String,
    val accountId: Long,
    val categoryId: Long?,
    val notes: String?,
    val destinationAccountId: Long?,
    val destinationAmount: Double?,
    val fxRate: Double?,
    val source: TransactionSource,
    val recurringRuleId: Long?,
    val recurringBatchId: String?,
    val createdAt: String,
    val updatedAt: String,
    val accountName: String,
    val categoryName: String?,
    val destinationAccountName: String?,
    val destinationCurrency: String?,
    val categoryIcon: String? = null,
)

sealed interface TransactionInput {
    val date: String
    val amount: Double
    val currency: String
    val accountId: Long
    val notes: String?
    val source: TransactionSource
    val recurringRuleId: Long?
    val recurringBatchId: String?

    data class Standard(
        val type: TransactionType,
        override val date: String,
        override val amount: Double,
        override val currency: String,
        override val accountId: Long,
        val categoryId: Long?,
        override val notes: String?,
        override val source: TransactionSource = TransactionSource.MANUAL,
        override val recurringRuleId: Long? = null,
        override val recurringBatchId: String? = null,
    ) : TransactionInput {
        init {
            require(type != TransactionType.TRANSFER) {
                "Use TransactionInput.Transfer for transfers."
            }
        }
    }

    data class Transfer(
        override val date: String,
        override val amount: Double,
        override val currency: String,
        override val accountId: Long,
        val destinationAccountId: Long,
        val destinationAmount: Double,
        val fxRate: Double?,
        override val notes: String?,
        override val source: TransactionSource = TransactionSource.MANUAL,
        override val recurringRuleId: Long? = null,
        override val recurringBatchId: String? = null,
    ) : TransactionInput
}

data class TransactionFilters(
    val type: TransactionType? = null,
    val accountId: Long? = null,
    val categoryId: Long? = null,
    val fromDate: String? = null,
    val toDate: String? = null,
    val search: String? = null,
)

data class TransactionSummary(
    val count: Int,
    val net: Double,
    val currency: String?,
    val mixedCurrencies: Boolean,
)

data class TransactionDayGroup(
    val date: String,
    val signedTotal: Double,
    val currency: String?,
    val items: List<TransactionWithDetails>,
)

data class TypeCurrencyTotal(
    val type: TransactionType,
    val currency: String,
    val total: Double,
)

data class MonthTypeCurrencyTotal(
    val month: String,
    val type: TransactionType,
    val currency: String,
    val total: Double,
)

data class CategoryExpenseTotal(
    val categoryId: Long?,
    val categoryName: String?,
    val currency: String,
    val total: Double,
)

data class RecurringRule(
    val id: Long,
    val type: RecurringRuleType,
    val amount: Double,
    val currency: String,
    val accountId: Long,
    val destinationAccountId: Long?,
    val categoryId: Long?,
    val notes: String?,
    val frequency: RecurrenceFrequency,
    val intervalDays: Long?,
    val nextExecution: String,
    val active: Boolean,
    val lastRunDate: String?,
    val fxRate: Double?,
    val anchorDay: Int?,
    val createdAt: String,
)

data class RecurringRuleWithDetails(
    val id: Long,
    val type: RecurringRuleType,
    val amount: Double,
    val currency: String,
    val accountId: Long,
    val destinationAccountId: Long?,
    val categoryId: Long?,
    val notes: String?,
    val frequency: RecurrenceFrequency,
    val intervalDays: Long?,
    val nextExecution: String,
    val active: Boolean,
    val lastRunDate: String?,
    val fxRate: Double?,
    val anchorDay: Int?,
    val createdAt: String,
    val accountName: String,
    val destinationAccountName: String?,
    val categoryName: String?,
)

data class RecurringRuleInput(
    val type: RecurringRuleType,
    val amount: Double,
    val currency: String,
    val accountId: Long,
    val destinationAccountId: Long?,
    val categoryId: Long?,
    val notes: String?,
    val frequency: RecurrenceFrequency,
    val intervalDays: Long?,
    val nextExecution: String,
    val active: Boolean,
    val fxRate: Double?,
)
