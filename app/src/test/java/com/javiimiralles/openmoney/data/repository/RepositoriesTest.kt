package com.javiimiralles.openmoney.data.repository

import com.javiimiralles.openmoney.createTestDatabase
import com.javiimiralles.openmoney.data.model.AccountInput
import com.javiimiralles.openmoney.data.model.CategoryInput
import com.javiimiralles.openmoney.data.model.CategoryKind
import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import com.javiimiralles.openmoney.data.model.RecurringRuleInput
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.data.model.TransactionFilters
import com.javiimiralles.openmoney.data.model.TransactionInput
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.domain.BackupFormat
import com.javiimiralles.openmoney.domain.DevSeedOptions
import com.javiimiralles.openmoney.domain.convertToEur
import com.javiimiralles.openmoney.domain.toAccountListItems
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoriesTest {
    @Test
    fun accounts_balancePrimaryAndDeletionGuards() {
        val holder = createTestDatabase()
        val accounts = AccountsRepository(holder.database)
        val txs = TransactionsRepository(holder.database)
        val rules = RecurringRulesRepository(holder.database)

        val a1 = accounts.insert(AccountInput("Banco", "ES91", "EUR", 100.0, "#4f9cf9", isPrimary = true))
        val a2 = accounts.insert(AccountInput("Ahorro", null, "EUR", 50.0, isPrimary = true))
        assertFalse(accounts.getById(a1)!!.isPrimary)
        assertTrue(accounts.getById(a2)!!.isPrimary)

        txs.insert(TransactionInput.Standard(TransactionType.INCOME, "2026-09-01", 200.0, "EUR", a1, 1, "Nómina"))
        txs.insert(TransactionInput.Standard(TransactionType.EXPENSE, "2026-09-02", 40.0, "EUR", a1, 8, "Compra"))
        txs.insert(TransactionInput.Standard(TransactionType.INVESTMENT, "2026-09-03", 50.0, "EUR", a1, 27, "Fondo"))
        txs.insert(TransactionInput.Transfer("2026-09-04", 30.0, "EUR", a1, a2, 30.0, null, "Ahorro"))

        val byId = accounts.listWithBalances().associateBy { it.id }
        assertEquals(180.0, byId.getValue(a1).balance, 1e-9)
        assertEquals(80.0, byId.getValue(a2).balance, 1e-9)
        assertEquals(4L, accounts.countTransactions(a1))
        assertEquals(1L, accounts.countTransactions(a2))

        rules.insert(
            RecurringRuleInput(
                RecurringRuleType.EXPENSE, 10.0, "EUR", a1, null, null, null,
                RecurrenceFrequency.MONTHLY, null, "2026-10-01", true, null,
            ),
        )
        assertEquals(1L, accounts.countActiveRecurringRules(a1))

        // Deleting primary promotes remaining account alphabetically
        accounts.delete(a2)
        assertTrue(accounts.getById(a1)!!.isPrimary)
    }

    @Test
    fun categories_seedCountsUniquenessAndSetNullOnDelete() {
        val holder = createTestDatabase()
        val categories = CategoriesRepository(holder.database)
        val accounts = AccountsRepository(holder.database)
        val txs = TransactionsRepository(holder.database)

        assertEquals(32L, categories.countAll())
        assertEquals(6L, categories.countByKind(CategoryKind.INCOME))
        assertEquals(20L, categories.countByKind(CategoryKind.EXPENSE))
        assertEquals(6L, categories.countByKind(CategoryKind.INVESTMENT))
        assertTrue(categories.nameExists("nómina", CategoryKind.INCOME))
        assertFalse(categories.nameExists("nómina", CategoryKind.EXPENSE))

        val customId = categories.insert(CategoryInput("Caprichos", CategoryKind.EXPENSE, "gift"))
        assertFalse(categories.nameExists("Caprichos", CategoryKind.EXPENSE, excludeId = customId))
        val accountId = accounts.insert(AccountInput("Banco", null, "EUR", 0.0))
        val txId = txs.insert(
            TransactionInput.Standard(TransactionType.EXPENSE, "2026-09-01", 15.0, "EUR", accountId, customId, "Helado"),
        )
        assertEquals(1L, categories.countTransactions(customId))
        categories.delete(customId)
        assertNull(txs.getById(txId)!!.categoryId)
    }

    @Test
    fun transactions_filtersLikeEscapingAndAggregates() {
        val holder = createTestDatabase()
        val accounts = AccountsRepository(holder.database)
        val txs = TransactionsRepository(holder.database)

        val a1 = accounts.insert(AccountInput("Banco", null, "EUR", 0.0))
        val a2 = accounts.insert(AccountInput("USD", null, "USD", 0.0))

        txs.insert(TransactionInput.Standard(TransactionType.INCOME, "2026-09-01", 1000.0, "EUR", a1, 1, "100% bonus"))
        txs.insert(TransactionInput.Standard(TransactionType.EXPENSE, "2026-09-02", 25.0, "EUR", a1, 8, "Super_market"))
        txs.insert(TransactionInput.Transfer("2026-09-03", 100.0, "EUR", a1, a2, 110.0, 1.1, "Cambio"))

        // Literal % and _ must not act as wildcards
        assertEquals(1, txs.listFiltered(TransactionFilters(search = "100%")).size)
        assertEquals(1, txs.listFiltered(TransactionFilters(search = "Super_market")).size)
        assertEquals(0, txs.listFiltered(TransactionFilters(search = "SuperXmarket")).size)

        // Transfers match either origin or destination account
        assertEquals(1, txs.listFiltered(TransactionFilters(accountId = a2)).size)
        assertEquals(3, txs.listFiltered(TransactionFilters(accountId = a1)).size)

        val summary = txs.summarizeFiltered()
        assertEquals(3, summary.count)
        assertEquals(975.0, summary.net, 1e-9)
        assertEquals("EUR", summary.currency)

        assertEquals(2, txs.sumTotalsByTypeAndCurrency("2026-09-01", "2026-09-30").size)
        assertEquals(2, txs.sumMonthlyTotalsByTypeAndCurrency("2026-09-01", "2026-09-30").size)
        assertEquals(1, txs.sumExpenseTotalsByCategory("2026-09-01", "2026-09-30").size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun transactions_rejectSameAccountTransfer() {
        val holder = createTestDatabase()
        val accounts = AccountsRepository(holder.database)
        val txs = TransactionsRepository(holder.database)
        val a1 = accounts.insert(AccountInput("Banco", null, "EUR", 100.0))
        txs.insert(TransactionInput.Transfer("2026-09-01", 10.0, "EUR", a1, a1, 10.0, null, null))
    }

    @Test
    fun backup_dumpAndReplaceRoundTripsWithRates() {
        val holder = createTestDatabase()
        val accounts = AccountsRepository(holder.database)
        val rates = ExchangeRatesRepository(holder.database)
        val txs = TransactionsRepository(holder.database)
        val settings = SettingsRepository(holder.database)
        val backup = BackupRepository(holder.database)

        val a1 = accounts.insert(AccountInput("Banco", "ES91", "EUR", 500.0, "#4f9cf9", isPrimary = true))
        val a2 = accounts.insert(AccountInput("Dólares", null, "USD", 100.0))
        rates.insertRate("USD", 0.9, fetchedAt = "2026-09-01 10:00:00")
        rates.insertRate("USD", 0.92, fetchedAt = "2026-09-02 10:00:00")
        txs.insert(TransactionInput.Standard(TransactionType.EXPENSE, "2026-09-02", 20.0, "EUR", a1, 8, "Café"))
        settings.put("custom_key", "custom_value")

        val json = BackupFormat.serializeBackup(backup.dumpAllTables())

        // Replace into a fresh database
        val holder2 = createTestDatabase()
        val backup2 = BackupRepository(holder2.database)
        backup2.replaceAllTablesFromJson(json)

        val restoredAccounts = AccountsRepository(holder2.database).listWithBalances()
        assertEquals(2, restoredAccounts.size)
        val latestRates = ExchangeRatesRepository(holder2.database).getLatestRatesToEur()
        assertEquals(0.92, latestRates.getValue("USD"), 1e-9)
        assertEquals("custom_value", SettingsRepository(holder2.database).get("custom_key"))

        val listItems = toAccountListItems(restoredAccounts, latestRates)
        assertEquals(92.0, listItems.first { it.id == a2 }.eurEquivalent, 1e-9)
        assertTrue(convertToEur(10.0, "JPY", latestRates).rateMissing)
    }

    @Test
    fun devSeed_seedsAndClearsWhilePreservingSettings() {
        val holder = createTestDatabase()
        val settings = SettingsRepository(holder.database)
        settings.put("keep_me", "yes")
        val devSeed = DevSeedRepository(holder.driver, holder.database)

        val summary = devSeed.seedDevData(DevSeedOptions(seed = 20260904, today = "2026-09-04", monthsOfHistory = 3))
        assertEquals(6, summary.accounts)
        assertEquals(8, summary.recurringRules)
        assertTrue(summary.transactions > 150)
        assertEquals("yes", settings.get("keep_me"))

        devSeed.clearAllDevData()
        assertEquals(0, AccountsRepository(holder.database).listWithBalances().size)
        assertEquals(0, TransactionsRepository(holder.database).listFiltered().size)
        assertEquals(32L, CategoriesRepository(holder.database).countAll())
        assertEquals("yes", settings.get("keep_me"))
    }
}
