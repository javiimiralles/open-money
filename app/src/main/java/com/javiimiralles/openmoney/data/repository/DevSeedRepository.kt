package com.javiimiralles.openmoney.data.repository

import app.cash.sqldelight.db.SqlDriver
import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase
import com.javiimiralles.openmoney.data.db.SeedCategories
import com.javiimiralles.openmoney.data.model.TransactionInput
import com.javiimiralles.openmoney.data.model.TransactionSource
import com.javiimiralles.openmoney.domain.DevDataGenerator
import com.javiimiralles.openmoney.domain.DevSeedOptions
import com.javiimiralles.openmoney.domain.dayOfIso
import java.time.Instant

data class DevSeedSummary(
    val accounts: Int,
    val transactions: Int,
    val recurringRules: Int,
)

class DevSeedRepository(
    private val driver: SqlDriver,
    private val database: OpenMoneyDatabase,
) {
    fun seedDevData(options: DevSeedOptions = DevSeedOptions()): DevSeedSummary {
        val dataset = DevDataGenerator.generateDevDataset(options)
        return database.transactionWithResult {
            clearUserDataInTransaction()

            val accountIds = mutableMapOf<String, Long>()
            dataset.accounts.forEach { spec ->
                database.accountQueries.insert(
                    name = spec.input.name,
                    identifier = spec.input.identifier,
                    currency = spec.input.currency,
                    initial_balance = spec.input.initialBalance,
                    color = spec.input.color,
                    is_primary = if (spec.input.isPrimary) 1L else 0L,
                )
                accountIds[spec.key] = database.accountQueries.lastInsertRowId().executeAsOne()
            }

            DevDataGenerator.toRecurringRuleInputs(dataset, accountIds).forEach { input ->
                database.recurringRuleQueries.insert(
                    type = input.type.dbValue,
                    amount = input.amount,
                    currency = input.currency,
                    account_id = input.accountId,
                    destination_account_id = input.destinationAccountId,
                    category_id = input.categoryId,
                    notes = input.notes,
                    frequency = input.frequency.dbValue,
                    interval_days = input.intervalDays,
                    next_execution = input.nextExecution,
                    active = if (input.active) 1L else 0L,
                    fx_rate = input.fxRate,
                    anchor_day = dayOfIso(input.nextExecution).toLong(),
                )
            }

            val txInputs = DevDataGenerator.toTransactionInputs(dataset, accountIds)
            txInputs.forEach { input ->
                when (input) {
                    is TransactionInput.Transfer -> database.transactionQueries.insert(
                        type = "transfer",
                        date = input.date,
                        amount = input.amount,
                        currency = input.currency,
                        account_id = input.accountId,
                        category_id = null,
                        notes = input.notes,
                        destination_account_id = input.destinationAccountId,
                        destination_amount = input.destinationAmount,
                        fx_rate = input.fxRate,
                        source = TransactionSource.MANUAL.dbValue,
                        recurring_rule_id = null,
                        recurring_batch_id = null,
                    )
                    is TransactionInput.Standard -> database.transactionQueries.insert(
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
                        source = TransactionSource.MANUAL.dbValue,
                        recurring_rule_id = null,
                        recurring_batch_id = null,
                    )
                }
            }

            val fetchedAt = Instant.now().toString()
            dataset.exchangeRates.forEach { rate ->
                database.exchangeRateQueries.insert(
                    currency = rate.currency,
                    rate_to_eur = rate.rateToEur,
                    fetched_at = fetchedAt,
                    is_manual = 1L,
                )
            }

            DevSeedSummary(
                accounts = dataset.accounts.size,
                transactions = txInputs.size,
                recurringRules = dataset.recurringRules.size,
            )
        }
    }

    fun clearAllDevData() {
        database.transaction {
            clearUserDataInTransaction()
        }
    }

    private fun clearUserDataInTransaction() {
        database.transactionQueries.deleteAll()
        database.recurringRuleQueries.deleteAll()
        database.categoryQueries.deleteAll()
        database.accountQueries.deleteAll()
        database.exchangeRateQueries.deleteAll()
        SeedCategories.resetSequences(driver)
        SeedCategories.seedWithQueries(database)
    }
}
