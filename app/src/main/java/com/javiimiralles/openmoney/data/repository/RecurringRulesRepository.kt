package com.javiimiralles.openmoney.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.javiimiralles.openmoney.data.db.recurringRule.GetByIdWithDetails as RuleByIdRow
import com.javiimiralles.openmoney.data.db.ListAllWithDetails
import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase
import com.javiimiralles.openmoney.data.db.Recurring_rules
import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import com.javiimiralles.openmoney.data.model.RecurringRule
import com.javiimiralles.openmoney.data.model.RecurringRuleInput
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.data.model.RecurringRuleWithDetails
import com.javiimiralles.openmoney.domain.dayOfIso
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecurringRulesRepository(
    database: OpenMoneyDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val queries = database.recurringRuleQueries

    fun observeAll(): Flow<List<RecurringRuleWithDetails>> =
        queries.listAllWithDetails()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows -> rows.map(::mapListAll) }

    fun listAll(): List<RecurringRuleWithDetails> =
        queries.listAllWithDetails().executeAsList().map(::mapListAll)

    fun getById(id: Long): RecurringRuleWithDetails? =
        queries.getByIdWithDetails(id).executeAsOneOrNull()?.let(::mapById)

    fun listDue(asOfDate: String): List<RecurringRule> =
        queries.listDue(asOfDate).executeAsList().map(::mapRule)

    fun insert(input: RecurringRuleInput): Long {
        queries.insert(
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
        return queries.lastInsertRowId().executeAsOne()
    }

    fun update(id: Long, input: RecurringRuleInput) {
        queries.update(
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
            id = id,
        )
    }

    fun setActive(id: Long, active: Boolean) {
        queries.setActive(active = if (active) 1L else 0L, id = id)
    }

    fun updateSchedule(id: Long, nextExecution: String, lastRunDate: String?) {
        queries.updateSchedule(next_execution = nextExecution, last_run_date = lastRunDate, id = id)
    }

    fun delete(id: Long) {
        queries.deleteById(id)
    }

    private fun mapRule(row: Recurring_rules): RecurringRule = RecurringRule(
        id = row.id,
        type = RecurringRuleType.fromDb(row.type),
        amount = row.amount,
        currency = row.currency,
        accountId = row.account_id,
        destinationAccountId = row.destination_account_id,
        categoryId = row.category_id,
        notes = row.notes,
        frequency = RecurrenceFrequency.fromDb(row.frequency),
        intervalDays = row.interval_days,
        nextExecution = row.next_execution,
        active = row.active == 1L,
        lastRunDate = row.last_run_date,
        fxRate = row.fx_rate,
        anchorDay = row.anchor_day?.toInt(),
        createdAt = row.created_at,
    )

    private fun mapListAll(row: ListAllWithDetails): RecurringRuleWithDetails = RecurringRuleWithDetails(
        id = row.id,
        type = RecurringRuleType.fromDb(row.type),
        amount = row.amount,
        currency = row.currency,
        accountId = row.account_id,
        destinationAccountId = row.destination_account_id,
        categoryId = row.category_id,
        notes = row.notes,
        frequency = RecurrenceFrequency.fromDb(row.frequency),
        intervalDays = row.interval_days,
        nextExecution = row.next_execution,
        active = row.active == 1L,
        lastRunDate = row.last_run_date,
        fxRate = row.fx_rate,
        anchorDay = row.anchor_day?.toInt(),
        createdAt = row.created_at,
        accountName = row.account_name,
        destinationAccountName = row.destination_account_name,
        categoryName = row.category_name,
    )

    private fun mapById(row: RuleByIdRow): RecurringRuleWithDetails = RecurringRuleWithDetails(
        id = row.id,
        type = RecurringRuleType.fromDb(row.type),
        amount = row.amount,
        currency = row.currency,
        accountId = row.account_id,
        destinationAccountId = row.destination_account_id,
        categoryId = row.category_id,
        notes = row.notes,
        frequency = RecurrenceFrequency.fromDb(row.frequency),
        intervalDays = row.interval_days,
        nextExecution = row.next_execution,
        active = row.active == 1L,
        lastRunDate = row.last_run_date,
        fxRate = row.fx_rate,
        anchorDay = row.anchor_day?.toInt(),
        createdAt = row.created_at,
        accountName = row.account_name,
        destinationAccountName = row.destination_account_name,
        categoryName = row.category_name,
    )
}
