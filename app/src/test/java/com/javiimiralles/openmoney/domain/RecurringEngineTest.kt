package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.createTestDatabase
import com.javiimiralles.openmoney.data.model.AccountInput
import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import com.javiimiralles.openmoney.data.model.RecurringRuleInput
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.data.model.TransactionSource
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.data.repository.RecurringRulesRepository
import com.javiimiralles.openmoney.data.repository.SettingsRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecurringEngineTest {
    private fun setup(): TestEnv {
        val holder = createTestDatabase()
        val accounts = AccountsRepository(holder.database)
        val rules = RecurringRulesRepository(holder.database)
        val txs = TransactionsRepository(holder.database)
        val settings = SettingsRepository(holder.database)
        val engine = RecurringEngine(holder.database, rules, txs, settings)
        return TestEnv(accounts, rules, txs, engine)
    }

    private data class TestEnv(
        val accounts: AccountsRepository,
        val rules: RecurringRulesRepository,
        val txs: TransactionsRepository,
        val engine: RecurringEngine,
    )

    @Test
    fun processesOverdueWeeklyWithCatchUpAndIdempotency() {
        val env = setup()
        val accountId = env.accounts.insert(AccountInput("Banco", null, "EUR", 100.0))
        val ruleId = env.rules.insert(
            RecurringRuleInput(
                type = RecurringRuleType.EXPENSE,
                amount = 20.0,
                currency = "EUR",
                accountId = accountId,
                destinationAccountId = null,
                categoryId = null,
                notes = "Alquiler",
                frequency = RecurrenceFrequency.WEEKLY,
                intervalDays = null,
                nextExecution = "2026-09-01",
                active = true,
                fxRate = null,
            ),
        )

        val result = env.engine.processRecurringOnOpen("2026-09-15")
        assertNotNull(result)
        assertEquals(3, result!!.appliedCount)
        val list = env.txs.listFiltered()
        assertEquals(3, list.size)
        assertTrue(list.all { it.source == TransactionSource.RECURRING })
        assertTrue(list.all { it.recurringBatchId == result.batchId })
        assertEquals("2026-09-22", env.rules.getById(ruleId)!!.nextExecution)
        assertEquals("2026-09-15", env.rules.getById(ruleId)!!.lastRunDate)

        // Idempotent second run
        assertNull(env.engine.processRecurringOnOpen("2026-09-15"))
        assertEquals(3, env.txs.listFiltered().size)
    }

    @Test
    fun monthlyCatchUpKeepsAnchorDay() {
        val env = setup()
        val accountId = env.accounts.insert(AccountInput("Banco", null, "EUR", 100.0))
        val ruleId = env.rules.insert(
            RecurringRuleInput(
                RecurringRuleType.EXPENSE, 30.0, "EUR", accountId, null, null, null,
                RecurrenceFrequency.MONTHLY, null, "2026-01-31", true, null,
            ),
        )

        env.engine.processRecurringOnOpen("2026-03-31")
        val dates = env.txs.listFiltered().map { it.date }.sorted()
        assertEquals(listOf("2026-01-31", "2026-02-28", "2026-03-31"), dates)
        assertEquals("2026-04-30", env.rules.getById(ruleId)!!.nextExecution)
    }

    @Test
    fun handlesTransferWithFxRate() {
        val env = setup()
        val origin = env.accounts.insert(AccountInput("Banco", null, "EUR", 200.0))
        val dest = env.accounts.insert(AccountInput("Dólares", null, "USD", 0.0))
        env.rules.insert(
            RecurringRuleInput(
                RecurringRuleType.TRANSFER, 100.0, "EUR", origin, dest, null, null,
                RecurrenceFrequency.WEEKLY, null, "2026-09-01", true, 1.1,
            ),
        )

        env.engine.processRecurringOnOpen("2026-09-01")
        val tx = env.txs.listFiltered().single()
        assertEquals(TransactionType.TRANSFER, tx.type)
        assertEquals(110.0, tx.destinationAmount!!, 1e-9)
        assertEquals(1.1, tx.fxRate!!, 1e-9)

        val balances = env.accounts.listWithBalances().associateBy { it.id }
        assertEquals(100.0, balances.getValue(origin).balance, 1e-9)
        assertEquals(110.0, balances.getValue(dest).balance, 1e-9)
    }

    @Test
    fun undoDeletesBatchKeepsScheduleAdvancedAndClearsStale() {
        val env = setup()
        val accountId = env.accounts.insert(AccountInput("Banco", null, "EUR", 100.0))
        val ruleId = env.rules.insert(
            RecurringRuleInput(
                RecurringRuleType.EXPENSE, 10.0, "EUR", accountId, null, null, null,
                RecurrenceFrequency.WEEKLY, null, "2026-09-01", true, null,
            ),
        )

        val result = env.engine.processRecurringOnOpen("2026-09-08")!!
        assertEquals(2, env.engine.loadActiveRecurringBatch()!!.count)
        assertEquals(2, env.engine.undoLastRecurringBatch())
        assertEquals(0, env.txs.listFiltered().size)
        assertEquals("2026-09-15", env.rules.getById(ruleId)!!.nextExecution)
        assertNull(env.engine.loadActiveRecurringBatch())

        // Stale batch cleared when transactions deleted externally
        env.rules.updateSchedule(ruleId, "2026-09-01", null)
        val result2 = env.engine.processRecurringOnOpen("2026-09-01")!!
        env.txs.deleteByBatch(result2.batchId)
        assertNull(env.engine.loadActiveRecurringBatch())
        assertNull(env.engine.getLastRecurringBatch())
        assertTrue(result.batchId != result2.batchId)
    }
}
