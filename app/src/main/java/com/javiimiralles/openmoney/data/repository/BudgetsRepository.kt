package com.javiimiralles.openmoney.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.javiimiralles.openmoney.data.db.GetBudgetByCategoryId
import com.javiimiralles.openmoney.data.db.GetBudgetById
import com.javiimiralles.openmoney.data.db.ListAllBudgetsWithCategory
import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase
import com.javiimiralles.openmoney.data.model.BudgetInput
import com.javiimiralles.openmoney.data.model.BudgetWithCategory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BudgetsRepository(
    database: OpenMoneyDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val queries = database.budgetQueries

    fun observeAll(): Flow<List<BudgetWithCategory>> =
        queries.listAllBudgetsWithCategory()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows -> rows.map(::mapListAll) }

    fun listAll(): List<BudgetWithCategory> =
        queries.listAllBudgetsWithCategory().executeAsList().map(::mapListAll)

    fun getById(id: Long): BudgetWithCategory? =
        queries.getBudgetById(id).executeAsOneOrNull()?.let(::mapById)

    fun getByCategoryId(categoryId: Long): BudgetWithCategory? =
        queries.getBudgetByCategoryId(categoryId).executeAsOneOrNull()?.let(::mapByCategory)

    fun insert(input: BudgetInput): Long {
        queries.insert(
            category_id = input.categoryId,
            monthly_limit = input.monthlyLimit,
            alert_threshold = input.alertThreshold,
        )
        return queries.lastInsertRowId().executeAsOne()
    }

    fun update(id: Long, monthlyLimit: Double, alertThreshold: Double) {
        queries.update(
            monthly_limit = monthlyLimit,
            alert_threshold = alertThreshold,
            id = id,
        )
    }

    fun delete(id: Long) {
        queries.deleteById(id)
    }

    private fun mapListAll(row: ListAllBudgetsWithCategory) = BudgetWithCategory(
        id = row.id,
        categoryId = row.category_id,
        monthlyLimit = row.monthly_limit,
        alertThreshold = row.alert_threshold,
        createdAt = row.created_at,
        updatedAt = row.updated_at,
        categoryName = row.category_name,
        categoryIcon = row.category_icon,
    )

    private fun mapById(row: GetBudgetById) = BudgetWithCategory(
        id = row.id,
        categoryId = row.category_id,
        monthlyLimit = row.monthly_limit,
        alertThreshold = row.alert_threshold,
        createdAt = row.created_at,
        updatedAt = row.updated_at,
        categoryName = row.category_name,
        categoryIcon = row.category_icon,
    )

    private fun mapByCategory(row: GetBudgetByCategoryId) = BudgetWithCategory(
        id = row.id,
        categoryId = row.category_id,
        monthlyLimit = row.monthly_limit,
        alertThreshold = row.alert_threshold,
        createdAt = row.created_at,
        updatedAt = row.updated_at,
        categoryName = row.category_name,
        categoryIcon = row.category_icon,
    )
}
