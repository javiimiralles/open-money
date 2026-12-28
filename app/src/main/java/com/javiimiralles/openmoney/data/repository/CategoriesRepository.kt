package com.javiimiralles.openmoney.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.javiimiralles.openmoney.data.db.GetAll
import com.javiimiralles.openmoney.data.db.GetById
import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase
import com.javiimiralles.openmoney.data.model.Category
import com.javiimiralles.openmoney.data.model.CategoryInput
import com.javiimiralles.openmoney.data.model.CategoryKind
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoriesRepository(
    database: OpenMoneyDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val queries = database.categoryQueries

    fun observeAll(): Flow<List<Category>> =
        queries.getAll()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows -> rows.map(::mapGetAll) }

    fun getAll(): List<Category> =
        queries.getAll().executeAsList().map(::mapGetAll)

    fun getById(id: Long): Category? =
        queries.getById(id).executeAsOneOrNull()?.let(::mapGetById)

    fun insert(input: CategoryInput): Long {
        queries.insert(
            name = input.name,
            kind = input.kind.dbValue,
            icon = input.icon,
        )
        return queries.lastInsertRowId().executeAsOne()
    }

    fun update(id: Long, input: CategoryInput) {
        queries.update(
            name = input.name,
            kind = input.kind.dbValue,
            icon = input.icon,
            id = id,
        )
    }

    fun delete(id: Long) {
        queries.deleteById(id)
    }

    fun nameExists(name: String, kind: CategoryKind, excludeId: Long? = null): Boolean {
        val count = if (excludeId != null) {
            queries.countByKindAndNameExcludingId(kind.dbValue, name, excludeId).executeAsOne()
        } else {
            queries.countByKindAndName(kind.dbValue, name).executeAsOne()
        }
        return count > 0L
    }

    fun countAll(): Long = queries.countAll().executeAsOne()

    fun countByKind(kind: CategoryKind): Long = queries.countByKind(kind.dbValue).executeAsOne()

    fun countTransactions(id: Long): Long = queries.countTransactionsForCategory(id).executeAsOne()

    fun countActiveRecurringRules(id: Long): Long = queries.countActiveRecurringRulesForCategory(id).executeAsOne()

    private fun mapGetAll(row: GetAll): Category = Category(
        id = row.id,
        name = row.name,
        kind = CategoryKind.fromDb(row.kind),
        icon = row.icon,
    )

    private fun mapGetById(row: GetById): Category = Category(
        id = row.id,
        name = row.name,
        kind = CategoryKind.fromDb(row.kind),
        icon = row.icon,
    )
}
