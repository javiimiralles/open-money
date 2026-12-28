package com.javiimiralles.openmoney.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase
import com.javiimiralles.openmoney.data.model.ExchangeRateDetail
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant

class ExchangeRatesRepository(
    database: OpenMoneyDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val queries = database.exchangeRateQueries

    fun getLatestRatesToEur(): Map<String, Double> =
        queries.getLatestRatesToEur().executeAsList().associate { it.currency to it.rate_to_eur }

    fun observeLatestRatesToEur(): Flow<Map<String, Double>> =
        queries.getLatestRatesToEur()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows -> rows.associate { it.currency to it.rate_to_eur } }

    fun getLatestRatesDetailed(): List<ExchangeRateDetail> =
        queries.getLatestRatesDetailed().executeAsList().map { row ->
            ExchangeRateDetail(
                id = row.id,
                currency = row.currency,
                rateToEur = row.rate_to_eur,
                fetchedAt = row.fetched_at,
                isManual = row.is_manual == 1L,
            )
        }

    fun observeLatestRatesDetailed(): Flow<List<ExchangeRateDetail>> =
        queries.getLatestRatesDetailed()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.map { row ->
                    ExchangeRateDetail(
                        id = row.id,
                        currency = row.currency,
                        rateToEur = row.rate_to_eur,
                        fetchedAt = row.fetched_at,
                        isManual = row.is_manual == 1L,
                    )
                }
            }

    fun insertRate(currency: String, rateToEur: Double, isManual: Boolean = true, fetchedAt: String = Instant.now().toString()) {
        queries.insert(
            currency = currency,
            rate_to_eur = rateToEur,
            fetched_at = fetchedAt,
            is_manual = if (isManual) 1L else 0L,
        )
    }
}
