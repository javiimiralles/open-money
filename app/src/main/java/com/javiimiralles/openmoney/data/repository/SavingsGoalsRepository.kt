package com.javiimiralles.openmoney.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.javiimiralles.openmoney.data.db.GetGoalByIdWithAccount
import com.javiimiralles.openmoney.data.db.ListAllGoalsWithAccount
import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase
import com.javiimiralles.openmoney.data.model.SavingsGoalInput
import com.javiimiralles.openmoney.data.model.SavingsGoalWithAccount
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SavingsGoalsRepository(
    database: OpenMoneyDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val queries = database.savingsGoalQueries

    fun observeAll(): Flow<List<SavingsGoalWithAccount>> =
        queries.listAllGoalsWithAccount()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows -> rows.map(::mapListAll) }

    fun listAll(): List<SavingsGoalWithAccount> =
        queries.listAllGoalsWithAccount().executeAsList().map(::mapListAll)

    fun getById(id: Long): SavingsGoalWithAccount? =
        queries.getGoalByIdWithAccount(id).executeAsOneOrNull()?.let(::mapById)

    fun insert(input: SavingsGoalInput): Long {
        queries.insert(
            name = input.name,
            target_amount = input.targetAmount,
            current_amount = input.currentAmount,
            linked_account_id = input.linkedAccountId,
            target_date = input.targetDate,
            icon = input.icon,
            color = input.color,
            notes = input.notes,
            archived = if (input.archived) 1L else 0L,
        )
        return queries.lastInsertRowId().executeAsOne()
    }

    fun update(id: Long, input: SavingsGoalInput) {
        queries.update(
            name = input.name,
            target_amount = input.targetAmount,
            current_amount = input.currentAmount,
            linked_account_id = input.linkedAccountId,
            target_date = input.targetDate,
            icon = input.icon,
            color = input.color,
            notes = input.notes,
            archived = if (input.archived) 1L else 0L,
            id = id,
        )
    }

    fun updateCurrentAmount(id: Long, currentAmount: Double) {
        queries.updateCurrentAmount(current_amount = currentAmount, id = id)
    }

    fun setArchived(id: Long, archived: Boolean) {
        queries.setArchived(archived = if (archived) 1L else 0L, id = id)
    }

    fun delete(id: Long) {
        queries.deleteById(id)
    }

    private fun mapListAll(row: ListAllGoalsWithAccount) = SavingsGoalWithAccount(
        id = row.id,
        name = row.name,
        targetAmount = row.target_amount,
        currentAmount = row.current_amount,
        linkedAccountId = row.linked_account_id,
        targetDate = row.target_date,
        icon = row.icon,
        color = row.color,
        notes = row.notes,
        archived = row.archived == 1L,
        createdAt = row.created_at,
        updatedAt = row.updated_at,
        linkedAccountName = row.linked_account_name,
        linkedAccountCurrency = row.linked_account_currency,
    )

    private fun mapById(row: GetGoalByIdWithAccount) = SavingsGoalWithAccount(
        id = row.id,
        name = row.name,
        targetAmount = row.target_amount,
        currentAmount = row.current_amount,
        linkedAccountId = row.linked_account_id,
        targetDate = row.target_date,
        icon = row.icon,
        color = row.color,
        notes = row.notes,
        archived = row.archived == 1L,
        createdAt = row.created_at,
        updatedAt = row.updated_at,
        linkedAccountName = row.linked_account_name,
        linkedAccountCurrency = row.linked_account_currency,
    )
}
