package com.javiimiralles.openmoney.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.javiimiralles.openmoney.data.db.transaction.GetByIdWithDetails
import com.javiimiralles.openmoney.data.db.ListFiltered
import com.javiimiralles.openmoney.data.db.ListFilteredPaged
import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase
import com.javiimiralles.openmoney.data.db.SummarizeFiltered
import com.javiimiralles.openmoney.data.model.CategoryExpenseTotal
import com.javiimiralles.openmoney.data.model.CategoryTypeTotal
import com.javiimiralles.openmoney.data.model.DailyExpenseTotal
import com.javiimiralles.openmoney.data.model.ExpenseInsightRow
import com.javiimiralles.openmoney.data.model.MonthTypeCurrencyTotal
import com.javiimiralles.openmoney.data.model.MonthlyCategoryTotal
import com.javiimiralles.openmoney.data.model.SourceCurrencyTotal
import com.javiimiralles.openmoney.data.model.TransactionFilters
import com.javiimiralles.openmoney.data.model.TransactionFlowEntry
import com.javiimiralles.openmoney.data.model.TransactionInput
import com.javiimiralles.openmoney.data.model.TransactionSource
import com.javiimiralles.openmoney.data.model.TransactionSummary
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.model.TransactionWithDetails
import com.javiimiralles.openmoney.data.model.TypeCurrencyTotal
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionsRepository(
    private val database: OpenMoneyDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val queries = database.transactionQueries

    fun insert(input: TransactionInput): Long =
        database.transactionWithResult {
            when (input) {
                is TransactionInput.Transfer -> {
                    require(input.destinationAccountId != input.accountId) {
                        "Transfer origin and destination must be different accounts."
                    }
                    queries.insert(
                        type = TransactionType.TRANSFER.dbValue,
                        date = input.date,
                        amount = input.amount,
                        currency = input.currency,
                        account_id = input.accountId,
                        category_id = null,
                        notes = input.notes,
                        destination_account_id = input.destinationAccountId,
                        destination_amount = input.destinationAmount,
                        fx_rate = input.fxRate,
                        source = input.source.dbValue,
                        recurring_rule_id = input.recurringRuleId,
                        recurring_batch_id = input.recurringBatchId,
                    )
                }
                is TransactionInput.Standard -> {
                    queries.insert(
                        type = input.type.dbValue,
                        date = input.date,
                        amount = input.amount,
                        currency = input.currency,
                        account_id = input.accountId,
                        category_id = input.categoryId,
                        notes = input.notes,
                        destination_account_id = null,
                        destination_amount = null,
                        fx_rate = null,
                        source = input.source.dbValue,
                        recurring_rule_id = input.recurringRuleId,
                        recurring_batch_id = input.recurringBatchId,
                    )
                }
            }
            queries.lastInsertRowId().executeAsOne()
        }

    fun update(id: Long, input: TransactionInput) {
        when (input) {
            is TransactionInput.Transfer -> {
                require(input.destinationAccountId != input.accountId) {
                    "Transfer origin and destination must be different accounts."
                }
                queries.update(
                    type = TransactionType.TRANSFER.dbValue,
                    date = input.date,
                    amount = input.amount,
                    currency = input.currency,
                    account_id = input.accountId,
                    category_id = null,
                    notes = input.notes,
                    destination_account_id = input.destinationAccountId,
                    destination_amount = input.destinationAmount,
                    fx_rate = input.fxRate,
                    id = id,
                )
            }
            is TransactionInput.Standard -> {
                queries.update(
                    type = input.type.dbValue,
                    date = input.date,
                    amount = input.amount,
                    currency = input.currency,
                    account_id = input.accountId,
                    category_id = input.categoryId,
                    notes = input.notes,
                    destination_account_id = null,
                    destination_amount = null,
                    fx_rate = null,
                    id = id,
                )
            }
        }
    }

    fun delete(id: Long) {
        queries.deleteById(id)
    }

    fun deleteByBatch(batchId: String): Int =
        database.transactionWithResult {
            queries.deleteByBatch(batchId)
            queries.selectChanges().executeAsOne().toInt()
        }

    fun countByBatch(batchId: String): Long = queries.countByBatch(batchId).executeAsOne()

    fun existsForRuleAndDate(ruleId: Long, date: String): Boolean =
        queries.existsForRuleAndDate(ruleId, date).executeAsOneOrNull() != null

    fun getById(id: Long): TransactionWithDetails? =
        queries.getByIdWithDetails(id).executeAsOneOrNull()?.let(::mapGetById)

    fun listFiltered(filters: TransactionFilters = TransactionFilters()): List<TransactionWithDetails> =
        queries.listFiltered(
            type = filters.type?.dbValue,
            accountId = filters.accountId,
            categoryId = filters.categoryId,
            fromDate = filters.fromDate,
            toDate = filters.toDate,
            minAmount = filters.minAmount,
            maxAmount = filters.maxAmount,
            search = normalizeSearch(filters.search),
            sortOrder = filters.sortOrder.dbValue,
        ).executeAsList().map(::mapListFiltered)

    fun listFilteredPaged(
        filters: TransactionFilters = TransactionFilters(),
        limit: Long,
        offset: Long,
    ): List<TransactionWithDetails> =
        queries.listFilteredPaged(
            type = filters.type?.dbValue,
            accountId = filters.accountId,
            categoryId = filters.categoryId,
            fromDate = filters.fromDate,
            toDate = filters.toDate,
            minAmount = filters.minAmount,
            maxAmount = filters.maxAmount,
            search = normalizeSearch(filters.search),
            sortOrder = filters.sortOrder.dbValue,
            limit = limit,
            offset = offset,
        ).executeAsList().map(::mapListFilteredPaged)

    fun observeRecent(limit: Long): Flow<List<TransactionWithDetails>> =
        queries.listFilteredPaged(
            type = null,
            accountId = null,
            categoryId = null,
            fromDate = null,
            toDate = null,
            minAmount = null,
            maxAmount = null,
            search = null,
            sortOrder = "date_desc",
            limit = limit,
            offset = 0L,
        ).asFlow().mapToList(ioDispatcher).map { rows -> rows.map(::mapListFilteredPaged) }

    fun observeFilteredPaged(
        filters: TransactionFilters,
        limit: Long,
    ): Flow<List<TransactionWithDetails>> =
        queries.listFilteredPaged(
            type = filters.type?.dbValue,
            accountId = filters.accountId,
            categoryId = filters.categoryId,
            fromDate = filters.fromDate,
            toDate = filters.toDate,
            minAmount = filters.minAmount,
            maxAmount = filters.maxAmount,
            search = normalizeSearch(filters.search),
            sortOrder = filters.sortOrder.dbValue,
            limit = limit,
            offset = 0L,
        ).asFlow().mapToList(ioDispatcher).map { rows -> rows.map(::mapListFilteredPaged) }

    fun countFiltered(filters: TransactionFilters = TransactionFilters()): Long =
        queries.countFiltered(
            type = filters.type?.dbValue,
            accountId = filters.accountId,
            categoryId = filters.categoryId,
            fromDate = filters.fromDate,
            toDate = filters.toDate,
            minAmount = filters.minAmount,
            maxAmount = filters.maxAmount,
            search = normalizeSearch(filters.search),
        ).executeAsOne()

    fun summarizeFiltered(filters: TransactionFilters = TransactionFilters()): TransactionSummary =
        reduceSummary(
            queries.summarizeFiltered(
                type = filters.type?.dbValue,
                accountId = filters.accountId,
                categoryId = filters.categoryId,
                fromDate = filters.fromDate,
                toDate = filters.toDate,
                minAmount = filters.minAmount,
                maxAmount = filters.maxAmount,
                search = normalizeSearch(filters.search),
            ).executeAsList(),
        )

    fun observeSummaryFiltered(filters: TransactionFilters): Flow<TransactionSummary> =
        queries.summarizeFiltered(
            type = filters.type?.dbValue,
            accountId = filters.accountId,
            categoryId = filters.categoryId,
            fromDate = filters.fromDate,
            toDate = filters.toDate,
            minAmount = filters.minAmount,
            maxAmount = filters.maxAmount,
            search = normalizeSearch(filters.search),
        ).asFlow().mapToList(ioDispatcher).map(::reduceSummary)

    fun sumTotalsByTypeAndCurrency(fromDate: String, toDate: String): List<TypeCurrencyTotal> =
        queries.sumTotalsByTypeAndCurrency(fromDate, toDate).executeAsList().map { row ->
            TypeCurrencyTotal(
                type = TransactionType.fromDb(row.type),
                currency = row.currency,
                total = row.total,
            )
        }

    fun observeTotalsByTypeAndCurrency(fromDate: String, toDate: String): Flow<List<TypeCurrencyTotal>> =
        queries.sumTotalsByTypeAndCurrency(fromDate, toDate)
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.map { row ->
                    TypeCurrencyTotal(
                        type = TransactionType.fromDb(row.type),
                        currency = row.currency,
                        total = row.total,
                    )
                }
            }

    fun sumMonthlyTotalsByTypeAndCurrency(fromDate: String, toDate: String): List<MonthTypeCurrencyTotal> =
        queries.sumMonthlyTotalsByTypeAndCurrency(fromDate, toDate).executeAsList().map { row ->
            MonthTypeCurrencyTotal(
                month = row.month,
                type = TransactionType.fromDb(row.type),
                currency = row.currency,
                total = row.total,
            )
        }

    fun observeMonthlyTotalsByTypeAndCurrency(
        fromDate: String,
        toDate: String,
    ): Flow<List<MonthTypeCurrencyTotal>> =
        queries.sumMonthlyTotalsByTypeAndCurrency(fromDate, toDate)
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.map { row ->
                    MonthTypeCurrencyTotal(
                        month = row.month,
                        type = TransactionType.fromDb(row.type),
                        currency = row.currency,
                        total = row.total,
                    )
                }
            }

    fun sumExpenseTotalsByCategory(fromDate: String, toDate: String): List<CategoryExpenseTotal> =
        queries.sumExpenseTotalsByCategory(fromDate, toDate).executeAsList().map { row ->
            CategoryExpenseTotal(
                categoryId = row.category_id,
                categoryName = row.category_name,
                currency = row.currency,
                total = row.total,
            )
        }

    fun observeExpenseTotalsByCategory(fromDate: String, toDate: String): Flow<List<CategoryExpenseTotal>> =
        queries.sumExpenseTotalsByCategory(fromDate, toDate)
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.map { row ->
                    CategoryExpenseTotal(
                        categoryId = row.category_id,
                        categoryName = row.category_name,
                        currency = row.currency,
                        total = row.total,
                    )
                }
            }

    fun sumTotalsByCategoryAndType(
        type: TransactionType,
        fromDate: String,
        toDate: String,
    ): List<CategoryTypeTotal> =
        queries.sumTotalsByCategoryAndType(type.dbValue, fromDate, toDate).executeAsList().map { row ->
            CategoryTypeTotal(
                categoryId = row.category_id,
                categoryName = row.category_name,
                categoryIcon = row.category_icon,
                currency = row.currency,
                total = row.total,
                txCount = row.tx_count.toInt(),
            )
        }

    fun observeTotalsByCategoryAndType(
        type: TransactionType,
        fromDate: String,
        toDate: String,
    ): Flow<List<CategoryTypeTotal>> =
        queries.sumTotalsByCategoryAndType(type.dbValue, fromDate, toDate)
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.map { row ->
                    CategoryTypeTotal(
                        categoryId = row.category_id,
                        categoryName = row.category_name,
                        categoryIcon = row.category_icon,
                        currency = row.currency,
                        total = row.total,
                        txCount = row.tx_count.toInt(),
                    )
                }
            }

    fun observeMonthlyTotalsForCategory(
        type: TransactionType,
        categoryId: Long?,
        fromDate: String,
        toDate: String,
    ): Flow<List<MonthlyCategoryTotal>> =
        queries.sumMonthlyTotalsForCategory(
            type = type.dbValue,
            isUncategorized = if (categoryId == null) 1L else 0L,
            categoryId = categoryId,
            fromDate = fromDate,
            toDate = toDate,
        )
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.map { row ->
                    MonthlyCategoryTotal(
                        month = row.month,
                        currency = row.currency,
                        total = row.total,
                    )
                }
            }

    fun observeDailyExpenseTotals(fromDate: String, toDate: String): Flow<List<DailyExpenseTotal>> =
        queries.sumDailyExpenseTotals(fromDate, toDate)
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.map { row ->
                    DailyExpenseTotal(
                        date = row.date,
                        currency = row.currency,
                        total = row.total,
                        txCount = row.tx_count.toInt(),
                    )
                }
            }

    fun observeExpenseBySourceAndCurrency(fromDate: String, toDate: String): Flow<List<SourceCurrencyTotal>> =
        queries.sumExpenseBySourceAndCurrency(fromDate, toDate)
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.map { row ->
                    SourceCurrencyTotal(
                        source = TransactionSource.fromDb(row.source),
                        currency = row.currency,
                        total = row.total,
                        txCount = row.tx_count.toInt(),
                    )
                }
            }

    fun observeFlowEntriesFromDate(fromDate: String): Flow<List<TransactionFlowEntry>> =
        queries.listFlowEntriesFromDate(fromDate)
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.map { row ->
                    TransactionFlowEntry(
                        type = TransactionType.fromDb(row.type),
                        date = row.date,
                        amount = row.amount,
                        currency = row.currency,
                        accountId = row.account_id,
                        destinationAccountId = row.destination_account_id,
                        destinationAmount = row.destination_amount,
                        destinationCurrency = row.destination_currency,
                    )
                }
            }

    fun observeExpenseInsightsInRange(fromDate: String, toDate: String): Flow<List<ExpenseInsightRow>> =
        queries.listExpenseInsightsInRange(fromDate, toDate)
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.map { row ->
                    ExpenseInsightRow(
                        id = row.id,
                        date = row.date,
                        amount = row.amount,
                        currency = row.currency,
                        categoryId = row.category_id,
                        categoryName = row.category_name,
                        categoryIcon = row.category_icon,
                        accountName = row.account_name,
                        notes = row.notes,
                    )
                }
            }

    private fun reduceSummary(rows: List<SummarizeFiltered>): TransactionSummary {
        var count = 0
        var net = 0.0
        val currencies = mutableSetOf<String>()
        rows.forEach { row ->
            count += row.count.toInt()
            currencies.add(row.currency)
            when (TransactionType.fromDb(row.type)) {
                TransactionType.INCOME -> net += row.total
                TransactionType.EXPENSE, TransactionType.INVESTMENT -> net -= row.total
                TransactionType.TRANSFER -> Unit
            }
        }
        val mixed = currencies.size > 1
        return TransactionSummary(
            count = count,
            net = net,
            currency = if (mixed || currencies.isEmpty()) null else currencies.single(),
            mixedCurrencies = mixed,
        )
    }

    private fun normalizeSearch(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        return trimmed
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
    }

    private fun mapGetById(row: GetByIdWithDetails) = TransactionWithDetails(
        id = row.id,
        type = TransactionType.fromDb(row.type),
        date = row.date,
        amount = row.amount,
        currency = row.currency,
        accountId = row.account_id,
        categoryId = row.category_id,
        notes = row.notes,
        destinationAccountId = row.destination_account_id,
        destinationAmount = row.destination_amount,
        fxRate = row.fx_rate,
        source = TransactionSource.fromDb(row.source),
        recurringRuleId = row.recurring_rule_id,
        recurringBatchId = row.recurring_batch_id,
        createdAt = row.created_at,
        updatedAt = row.updated_at,
        accountName = row.account_name,
        categoryName = row.category_name,
        destinationAccountName = row.destination_account_name,
        destinationCurrency = row.destination_currency,
        categoryIcon = row.category_icon,
    )

    private fun mapListFiltered(row: ListFiltered) = TransactionWithDetails(
        id = row.id,
        type = TransactionType.fromDb(row.type),
        date = row.date,
        amount = row.amount,
        currency = row.currency,
        accountId = row.account_id,
        categoryId = row.category_id,
        notes = row.notes,
        destinationAccountId = row.destination_account_id,
        destinationAmount = row.destination_amount,
        fxRate = row.fx_rate,
        source = TransactionSource.fromDb(row.source),
        recurringRuleId = row.recurring_rule_id,
        recurringBatchId = row.recurring_batch_id,
        createdAt = row.created_at,
        updatedAt = row.updated_at,
        accountName = row.account_name,
        categoryName = row.category_name,
        destinationAccountName = row.destination_account_name,
        destinationCurrency = row.destination_currency,
        categoryIcon = row.category_icon,
    )

    private fun mapListFilteredPaged(row: ListFilteredPaged) = TransactionWithDetails(
        id = row.id,
        type = TransactionType.fromDb(row.type),
        date = row.date,
        amount = row.amount,
        currency = row.currency,
        accountId = row.account_id,
        categoryId = row.category_id,
        notes = row.notes,
        destinationAccountId = row.destination_account_id,
        destinationAmount = row.destination_amount,
        fxRate = row.fx_rate,
        source = TransactionSource.fromDb(row.source),
        recurringRuleId = row.recurring_rule_id,
        recurringBatchId = row.recurring_batch_id,
        createdAt = row.created_at,
        updatedAt = row.updated_at,
        accountName = row.account_name,
        categoryName = row.category_name,
        destinationAccountName = row.destination_account_name,
        destinationCurrency = row.destination_currency,
        categoryIcon = row.category_icon,
    )
}
