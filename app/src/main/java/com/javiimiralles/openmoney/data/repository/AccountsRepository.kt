package com.javiimiralles.openmoney.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.javiimiralles.openmoney.data.db.Accounts
import com.javiimiralles.openmoney.data.db.ListWithBalances
import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase
import com.javiimiralles.openmoney.data.model.Account
import com.javiimiralles.openmoney.data.model.AccountInput
import com.javiimiralles.openmoney.data.model.AccountWithBalance
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AccountsRepository(
    private val database: OpenMoneyDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val queries = database.accountQueries

    fun observeWithBalances(): Flow<List<AccountWithBalance>> =
        queries.listWithBalances()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows -> rows.map(::mapAccountWithBalance) }

    fun listWithBalances(): List<AccountWithBalance> =
        queries.listWithBalances().executeAsList().map(::mapAccountWithBalance)

    fun getById(id: Long): Account? =
        queries.getById(id).executeAsOneOrNull()?.let(::mapAccount)

    fun insert(input: AccountInput): Long =
        database.transactionWithResult {
            if (input.isPrimary) {
                queries.clearPrimary()
            }
            queries.insert(
                name = input.name,
                identifier = input.identifier,
                currency = input.currency,
                initial_balance = input.initialBalance,
                color = input.color,
                is_primary = if (input.isPrimary) 1L else 0L,
            )
            queries.lastInsertRowId().executeAsOne()
        }

    fun update(id: Long, input: AccountInput) {
        database.transaction {
            if (input.isPrimary) {
                queries.clearPrimary()
            }
            queries.update(
                name = input.name,
                identifier = input.identifier,
                currency = input.currency,
                initial_balance = input.initialBalance,
                color = input.color,
                is_primary = if (input.isPrimary) 1L else 0L,
                id = id,
            )
        }
    }

    fun delete(id: Long) {
        database.transaction {
            queries.deleteById(id)
            if (queries.countPrimary().executeAsOne() == 0L) {
                queries.promoteFirstAlphabeticalToPrimary()
            }
        }
    }

    fun countTransactions(id: Long): Long =
        queries.countTransactionsForAccount(id, id).executeAsOne()

    fun countActiveRecurringRules(id: Long): Long =
        queries.countActiveRecurringRulesForAccount(id, id).executeAsOne()

    private fun mapAccount(row: Accounts): Account = Account(
        id = row.id,
        name = row.name,
        identifier = row.identifier,
        currency = row.currency,
        initialBalance = row.initial_balance,
        color = row.color,
        isPrimary = row.is_primary == 1L,
        createdAt = row.created_at,
        updatedAt = row.updated_at,
    )

    private fun mapAccountWithBalance(row: ListWithBalances): AccountWithBalance = AccountWithBalance(
        id = row.id,
        name = row.name,
        identifier = row.identifier,
        currency = row.currency,
        initialBalance = row.initial_balance,
        color = row.color,
        isPrimary = row.is_primary == 1L,
        createdAt = row.created_at,
        updatedAt = row.updated_at,
        balance = row.balance,
    )
}
