package com.javiimiralles.openmoney.data.repository

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.javiimiralles.openmoney.createTestDatabase
import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase
import com.javiimiralles.openmoney.data.model.AccountInput
import com.javiimiralles.openmoney.data.model.AppearanceMode
import com.javiimiralles.openmoney.data.model.BudgetInput
import com.javiimiralles.openmoney.data.model.CategoryInput
import com.javiimiralles.openmoney.data.model.CategoryKind
import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import com.javiimiralles.openmoney.data.model.RecurringRuleInput
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.data.model.SavingsGoalInput
import com.javiimiralles.openmoney.data.model.TransactionFilters
import com.javiimiralles.openmoney.data.model.TransactionInput
import com.javiimiralles.openmoney.data.model.TransactionSortOrder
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
import java.util.Properties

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
        assertEquals(5, summary.budgets)
        assertEquals(3, summary.savingsGoals)
        assertTrue(summary.transactions > 150)
        assertEquals("yes", settings.get("keep_me"))

        devSeed.clearAllDevData()
        assertEquals(0, AccountsRepository(holder.database).listWithBalances().size)
        assertEquals(0, TransactionsRepository(holder.database).listFiltered().size)
        assertEquals(0, BudgetsRepository(holder.database).listAll().size)
        assertEquals(0, SavingsGoalsRepository(holder.database).listAll().size)
        assertEquals(32L, CategoriesRepository(holder.database).countAll())
        assertEquals("yes", settings.get("keep_me"))
    }

    @Test
    fun budgets_goals_rates_settings_andEnhancedTransactionFilters() {
        val holder = createTestDatabase()
        val accounts = AccountsRepository(holder.database)
        val budgets = BudgetsRepository(holder.database)
        val goals = SavingsGoalsRepository(holder.database)
        val rates = ExchangeRatesRepository(holder.database)
        val settings = SettingsRepository(holder.database)
        val txs = TransactionsRepository(holder.database)
        val backup = BackupRepository(holder.database)

        val a1 = accounts.insert(AccountInput("Banco Principal", null, "EUR", 500.0, isPrimary = true))
        val a2 = accounts.insert(AccountInput("Ahorro Viaje", null, "USD", 200.0))

        val bId = budgets.insert(BudgetInput(categoryId = 8L, monthlyLimit = 300.0, alertThreshold = 0.8))
        budgets.update(bId, 350.0, 0.75)
        assertEquals(350.0, budgets.getById(bId)!!.monthlyLimit, 1e-9)

        val gId = goals.insert(SavingsGoalInput("Fondo", 5000.0, currentAmount = 100.0, linkedAccountId = a2))
        assertEquals(a2, goals.getById(gId)!!.linkedAccountId)
        goals.updateCurrentAmount(gId, 250.0)
        assertEquals(250.0, goals.getById(gId)!!.currentAmount, 1e-9)

        rates.insertRate("USD", 0.91, fetchedAt = "2026-09-01 10:00:00")
        rates.insertRate("USD", 0.93, fetchedAt = "2026-09-02 10:00:00")
        assertEquals(1, rates.getLatestRatesDetailed().size)
        assertEquals(0.93, rates.getLatestRatesDetailed().first().rateToEur, 1e-9)

        settings.setAppearanceMode(AppearanceMode.DARK)
        settings.setBalancesHidden(true)
        assertEquals(AppearanceMode.DARK, settings.getAppearanceMode())
        assertTrue(settings.getBalancesHidden())

        txs.insert(TransactionInput.Standard(TransactionType.EXPENSE, "2026-09-01", 15.0, "EUR", a1, 8L, "Café"))
        txs.insert(TransactionInput.Standard(TransactionType.EXPENSE, "2026-09-02", 80.0, "EUR", a1, 18L, "Cena"))
        txs.insert(TransactionInput.Standard(TransactionType.INCOME, "2026-09-03", 500.0, "EUR", a1, 1L, "Pago"))

        // Search matches category name and account name
        assertEquals(1, txs.listFiltered(TransactionFilters(search = "Restaurantes")).size)
        assertEquals(1, txs.countFiltered(TransactionFilters(search = "Restaurantes")))
        assertEquals(3, txs.listFiltered(TransactionFilters(search = "Banco Principal")).size)

        // Amount filters and sorting
        val range = txs.listFiltered(TransactionFilters(minAmount = 20.0, maxAmount = 100.0))
        assertEquals(1, range.size)
        assertEquals(80.0, range[0].amount, 1e-9)
        assertEquals(500.0, txs.listFiltered(TransactionFilters(sortOrder = TransactionSortOrder.AMOUNT_DESC)).first().amount, 1e-9)
        assertEquals(15.0, txs.listFiltered(TransactionFilters(sortOrder = TransactionSortOrder.AMOUNT_ASC)).first().amount, 1e-9)
        assertEquals("2026-09-01", txs.listFiltered(TransactionFilters(sortOrder = TransactionSortOrder.DATE_ASC)).first().date)

        // Backup round-trips budgets and goals
        val json = BackupFormat.serializeBackup(backup.dumpAllTables())
        val restored = createTestDatabase()
        BackupRepository(restored.database).replaceAllTablesFromJson(json)
        assertEquals(1, BudgetsRepository(restored.database).listAll().size)
        assertEquals(1, SavingsGoalsRepository(restored.database).listAll().size)

        // Deleting linked account sets goal.linked_account_id to null (ON DELETE SET NULL)
        accounts.delete(a2)
        assertNull(goals.getById(gId)!!.linkedAccountId)
    }

    @Test
    fun schemaMigration_v1ToV2_preservesExistingDataAndCreatesNewTables() {
        val props = Properties().apply { put("foreign_keys", "true") }
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY, properties = props)
        listOf(
            "CREATE TABLE accounts (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, identifier TEXT, currency TEXT NOT NULL DEFAULT 'EUR', initial_balance REAL NOT NULL DEFAULT 0, color TEXT, is_primary INTEGER NOT NULL DEFAULT 0, created_at TEXT NOT NULL DEFAULT (datetime('now')), updated_at TEXT NOT NULL DEFAULT (datetime('now')))",
            "CREATE TABLE categories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, kind TEXT NOT NULL CHECK (kind IN ('income', 'expense', 'investment')), created_at TEXT NOT NULL DEFAULT (datetime('now')), icon TEXT)",
            "CREATE TABLE recurring_rules (id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT NOT NULL CHECK (type IN ('income', 'expense', 'transfer')), amount REAL NOT NULL, currency TEXT NOT NULL DEFAULT 'EUR', account_id INTEGER NOT NULL REFERENCES accounts(id) ON DELETE CASCADE, destination_account_id INTEGER REFERENCES accounts(id) ON DELETE CASCADE, category_id INTEGER REFERENCES categories(id) ON DELETE SET NULL, notes TEXT, frequency TEXT NOT NULL CHECK (frequency IN ('weekly', 'monthly', 'yearly', 'every_n_days')), interval_days INTEGER, next_execution TEXT NOT NULL, active INTEGER NOT NULL DEFAULT 1, last_run_date TEXT, fx_rate REAL, created_at TEXT NOT NULL DEFAULT (datetime('now')), anchor_day INTEGER)",
            "CREATE TABLE transactions (id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT NOT NULL CHECK (type IN ('income', 'expense', 'transfer', 'investment')), date TEXT NOT NULL, amount REAL NOT NULL, currency TEXT NOT NULL DEFAULT 'EUR', account_id INTEGER NOT NULL REFERENCES accounts(id) ON DELETE CASCADE, category_id INTEGER REFERENCES categories(id) ON DELETE SET NULL, notes TEXT, destination_account_id INTEGER REFERENCES accounts(id) ON DELETE CASCADE, destination_amount REAL, fx_rate REAL, source TEXT NOT NULL DEFAULT 'manual' CHECK (source IN ('manual', 'recurring')), recurring_rule_id INTEGER REFERENCES recurring_rules(id) ON DELETE SET NULL, created_at TEXT NOT NULL DEFAULT (datetime('now')), updated_at TEXT NOT NULL DEFAULT (datetime('now')), recurring_batch_id TEXT)",
            "CREATE TABLE exchange_rates (id INTEGER PRIMARY KEY AUTOINCREMENT, currency TEXT NOT NULL, rate_to_eur REAL NOT NULL, fetched_at TEXT NOT NULL DEFAULT (datetime('now')), is_manual INTEGER NOT NULL DEFAULT 0, UNIQUE (currency, fetched_at))",
            "CREATE TABLE settings (key TEXT PRIMARY KEY, value TEXT NOT NULL)",
            "INSERT INTO accounts (id, name, currency, initial_balance) VALUES (1, 'Legacy', 'EUR', 250)",
            "INSERT INTO categories (id, name, kind) VALUES (1, 'Alimentación', 'expense')",
        ).forEach { driver.execute(null, it, 0) }

        OpenMoneyDatabase.Schema.migrate(driver, 1, 2)
        val db = OpenMoneyDatabase(driver)

        assertEquals(1, AccountsRepository(db).listWithBalances().size)
        assertEquals(250.0, AccountsRepository(db).listWithBalances().first().balance, 1e-9)

        val bId = BudgetsRepository(db).insert(BudgetInput(categoryId = 1L, monthlyLimit = 200.0))
        val gId = SavingsGoalsRepository(db).insert(SavingsGoalInput("Meta", 1000.0, linkedAccountId = 1L))
        assertTrue(bId > 0L)
        assertTrue(gId > 0L)
    }
}
