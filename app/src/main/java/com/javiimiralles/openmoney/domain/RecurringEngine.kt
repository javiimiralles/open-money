package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.data.model.TransactionInput
import com.javiimiralles.openmoney.data.model.TransactionSource
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.repository.RecurringRulesRepository
import com.javiimiralles.openmoney.data.repository.SettingsRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.Instant
import java.util.UUID

const val RECURRING_LAST_BATCH_KEY = "recurring_last_batch"

@Serializable
data class RecurringLastBatch(
    val batchId: String,
    val appliedAt: String,
    val count: Int,
)

data class RecurringProcessResult(
    val batchId: String,
    val appliedCount: Int,
)

class RecurringEngine(
    private val database: OpenMoneyDatabase,
    private val recurringRulesRepository: RecurringRulesRepository,
    private val transactionsRepository: TransactionsRepository,
    private val settingsRepository: SettingsRepository,
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun processRecurringOnOpen(asOfDate: String): RecurringProcessResult? {
        val applicable = recurringRulesRepository.listDue(asOfDate)
        if (applicable.isEmpty()) return null

        val batchId = "${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(8)}"
        var appliedCount = 0

        database.transaction {
            for (rule in applicable) {
                if (rule.type == RecurringRuleType.TRANSFER && rule.destinationAccountId == null) {
                    continue
                }
                val anchorDay = rule.anchorDay ?: dayOfIso(rule.nextExecution)
                val dates = computeCatchUpDates(
                    nextExecutionIso = rule.nextExecution,
                    asOfIso = asOfDate,
                    frequency = rule.frequency,
                    intervalDays = rule.intervalDays,
                    anchorDay = anchorDay,
                )
                if (dates.isEmpty()) continue

                for (date in dates) {
                    if (transactionsRepository.existsForRuleAndDate(rule.id, date)) {
                        continue
                    }
                    when (rule.type) {
                        RecurringRuleType.TRANSFER -> {
                            val destinationAmount = if (rule.fxRate != null && rule.fxRate > 0.0) {
                                destinationAmountFromRate(rule.amount, rule.fxRate)
                            } else {
                                rule.amount
                            }
                            transactionsRepository.insert(
                                TransactionInput.Transfer(
                                    date = date,
                                    amount = rule.amount,
                                    currency = rule.currency,
                                    accountId = rule.accountId,
                                    destinationAccountId = rule.destinationAccountId!!,
                                    destinationAmount = destinationAmount,
                                    fxRate = rule.fxRate,
                                    notes = rule.notes,
                                    source = TransactionSource.RECURRING,
                                    recurringRuleId = rule.id,
                                    recurringBatchId = batchId,
                                ),
                            )
                        }
                        RecurringRuleType.INCOME, RecurringRuleType.EXPENSE -> {
                            val txType = if (rule.type == RecurringRuleType.INCOME) {
                                TransactionType.INCOME
                            } else {
                                TransactionType.EXPENSE
                            }
                            transactionsRepository.insert(
                                TransactionInput.Standard(
                                    type = txType,
                                    date = date,
                                    amount = rule.amount,
                                    currency = rule.currency,
                                    accountId = rule.accountId,
                                    categoryId = rule.categoryId,
                                    notes = rule.notes,
                                    source = TransactionSource.RECURRING,
                                    recurringRuleId = rule.id,
                                    recurringBatchId = batchId,
                                ),
                            )
                        }
                    }
                    appliedCount += 1
                }

                val lastDate = dates.last()
                var advancedNext = nextOccurrence(lastDate, rule.frequency, rule.intervalDays, anchorDay)
                var guard = 0
                while (advancedNext <= asOfDate && guard < 1000) {
                    advancedNext = nextOccurrence(advancedNext, rule.frequency, rule.intervalDays, anchorDay)
                    guard += 1
                }
                recurringRulesRepository.updateSchedule(rule.id, advancedNext, lastDate)
            }

            if (appliedCount > 0) {
                val payload = RecurringLastBatch(
                    batchId = batchId,
                    appliedAt = Instant.now().toString(),
                    count = appliedCount,
                )
                settingsRepository.put(
                    RECURRING_LAST_BATCH_KEY,
                    json.encodeToString(RecurringLastBatch.serializer(), payload),
                )
            }
        }

        return if (appliedCount == 0) null else RecurringProcessResult(batchId, appliedCount)
    }

    fun getLastRecurringBatch(): RecurringLastBatch? {
        val raw = settingsRepository.get(RECURRING_LAST_BATCH_KEY) ?: return null
        return try {
            json.decodeFromString(RecurringLastBatch.serializer(), raw)
        } catch (_: Exception) {
            null
        }
    }

    fun clearLastRecurringBatch() {
        settingsRepository.delete(RECURRING_LAST_BATCH_KEY)
    }

    fun loadActiveRecurringBatch(): RecurringLastBatch? {
        val batch = getLastRecurringBatch() ?: return null
        val remaining = transactionsRepository.countByBatch(batch.batchId)
        if (remaining == 0L) {
            clearLastRecurringBatch()
            return null
        }
        return batch
    }

    fun undoLastRecurringBatch(): Int {
        val batch = getLastRecurringBatch() ?: return 0
        return database.transactionWithResult {
            var deleted = transactionsRepository.deleteByBatch(batch.batchId)
            if (deleted == 0 && batch.count > 0) {
                deleted = batch.count
            }
            settingsRepository.delete(RECURRING_LAST_BATCH_KEY)
            deleted
        }
    }
}
