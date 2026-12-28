package com.javiimiralles.openmoney.data.repository

import com.javiimiralles.openmoney.data.db.BACKUP_SCHEMA_VERSION
import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase
import com.javiimiralles.openmoney.domain.BackupFile
import com.javiimiralles.openmoney.domain.BackupFormat
import com.javiimiralles.openmoney.domain.dayOfIso
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull
import java.time.Instant

class BackupRepository(
    private val database: OpenMoneyDatabase,
    private val schemaVersion: Long = BACKUP_SCHEMA_VERSION,
) {
    fun dumpAllTables(): BackupFile {
        val accounts = database.accountQueries.selectAllRaw().executeAsList().map { row ->
            JsonObject(
                mapOf(
                    "id" to JsonPrimitive(row.id),
                    "name" to JsonPrimitive(row.name),
                    "identifier" to row.identifier.toJson(),
                    "currency" to JsonPrimitive(row.currency),
                    "initial_balance" to JsonPrimitive(row.initial_balance),
                    "color" to row.color.toJson(),
                    "is_primary" to JsonPrimitive(row.is_primary),
                    "created_at" to JsonPrimitive(row.created_at),
                    "updated_at" to JsonPrimitive(row.updated_at),
                ),
            )
        }
        val categories = database.categoryQueries.selectAllRaw().executeAsList().map { row ->
            JsonObject(
                mapOf(
                    "id" to JsonPrimitive(row.id),
                    "name" to JsonPrimitive(row.name),
                    "kind" to JsonPrimitive(row.kind),
                    "icon" to row.icon.toJson(),
                    "created_at" to JsonPrimitive(row.created_at),
                ),
            )
        }
        val transactions = database.transactionQueries.selectAllRaw().executeAsList().map { row ->
            JsonObject(
                mapOf(
                    "id" to JsonPrimitive(row.id),
                    "type" to JsonPrimitive(row.type),
                    "date" to JsonPrimitive(row.date),
                    "amount" to JsonPrimitive(row.amount),
                    "currency" to JsonPrimitive(row.currency),
                    "account_id" to JsonPrimitive(row.account_id),
                    "category_id" to row.category_id.toJson(),
                    "notes" to row.notes.toJson(),
                    "destination_account_id" to row.destination_account_id.toJson(),
                    "destination_amount" to row.destination_amount.toJson(),
                    "fx_rate" to row.fx_rate.toJson(),
                    "source" to JsonPrimitive(row.source),
                    "recurring_rule_id" to row.recurring_rule_id.toJson(),
                    "created_at" to JsonPrimitive(row.created_at),
                    "updated_at" to JsonPrimitive(row.updated_at),
                    "recurring_batch_id" to row.recurring_batch_id.toJson(),
                ),
            )
        }
        val recurringRules = database.recurringRuleQueries.selectAllRaw().executeAsList().map { row ->
            JsonObject(
                mapOf(
                    "id" to JsonPrimitive(row.id),
                    "type" to JsonPrimitive(row.type),
                    "amount" to JsonPrimitive(row.amount),
                    "currency" to JsonPrimitive(row.currency),
                    "account_id" to JsonPrimitive(row.account_id),
                    "destination_account_id" to row.destination_account_id.toJson(),
                    "category_id" to row.category_id.toJson(),
                    "notes" to row.notes.toJson(),
                    "frequency" to JsonPrimitive(row.frequency),
                    "interval_days" to row.interval_days.toJson(),
                    "next_execution" to JsonPrimitive(row.next_execution),
                    "active" to JsonPrimitive(row.active),
                    "last_run_date" to row.last_run_date.toJson(),
                    "fx_rate" to row.fx_rate.toJson(),
                    "anchor_day" to row.anchor_day.toJson(),
                    "created_at" to JsonPrimitive(row.created_at),
                ),
            )
        }
        val exchangeRates = database.exchangeRateQueries.selectAllRaw().executeAsList().map { row ->
            JsonObject(
                mapOf(
                    "id" to JsonPrimitive(row.id),
                    "currency" to JsonPrimitive(row.currency),
                    "rate_to_eur" to JsonPrimitive(row.rate_to_eur),
                    "fetched_at" to JsonPrimitive(row.fetched_at),
                    "is_manual" to JsonPrimitive(row.is_manual),
                ),
            )
        }
        val settings = database.settingQueries.selectAllRaw().executeAsList().map { row ->
            JsonObject(
                mapOf(
                    "key" to JsonPrimitive(row.key),
                    "value" to JsonPrimitive(row.value_),
                ),
            )
        }
        val budgets = database.budgetQueries.selectAllRaw().executeAsList().map { row ->
            JsonObject(
                mapOf(
                    "id" to JsonPrimitive(row.id),
                    "category_id" to JsonPrimitive(row.category_id),
                    "monthly_limit" to JsonPrimitive(row.monthly_limit),
                    "alert_threshold" to JsonPrimitive(row.alert_threshold),
                    "created_at" to JsonPrimitive(row.created_at),
                    "updated_at" to JsonPrimitive(row.updated_at),
                ),
            )
        }
        val savingsGoals = database.savingsGoalQueries.selectAllRaw().executeAsList().map { row ->
            JsonObject(
                mapOf(
                    "id" to JsonPrimitive(row.id),
                    "name" to JsonPrimitive(row.name),
                    "target_amount" to JsonPrimitive(row.target_amount),
                    "current_amount" to JsonPrimitive(row.current_amount),
                    "linked_account_id" to row.linked_account_id.toJson(),
                    "target_date" to row.target_date.toJson(),
                    "icon" to row.icon.toJson(),
                    "color" to row.color.toJson(),
                    "notes" to row.notes.toJson(),
                    "archived" to JsonPrimitive(row.archived),
                    "created_at" to JsonPrimitive(row.created_at),
                    "updated_at" to JsonPrimitive(row.updated_at),
                ),
            )
        }

        return BackupFile(
            app = BackupFormat.APP_ID,
            backupVersion = BackupFormat.BACKUP_VERSION,
            schemaVersion = schemaVersion,
            exportedAt = Instant.now().toString(),
            data = linkedMapOf(
                "accounts" to accounts,
                "categories" to categories,
                "transactions" to transactions,
                "recurring_rules" to recurringRules,
                "exchange_rates" to exchangeRates,
                "settings" to settings,
                "budgets" to budgets,
                "savings_goals" to savingsGoals,
            ),
        )
    }

    fun replaceAllTablesFromJson(rawJson: String) {
        val validated = BackupFormat.parseBackup(rawJson, schemaVersion)
        replaceValidated(validated)
    }

    fun replaceAllTables(file: BackupFile) {
        val serialized = BackupFormat.serializeBackup(file)
        val validated = BackupFormat.parseBackup(serialized, schemaVersion)
        replaceValidated(validated)
    }

    private fun replaceValidated(validated: BackupFile) {
        val now = Instant.now().toString()
        database.transaction {
            // Delete in FK-safe order
            database.transactionQueries.deleteAll()
            database.recurringRuleQueries.deleteAll()
            database.budgetQueries.deleteAll()
            database.savingsGoalQueries.deleteAll()
            database.categoryQueries.deleteAll()
            database.accountQueries.deleteAll()
            database.exchangeRateQueries.deleteAll()
            database.settingQueries.deleteAll()

            // Insert in FK-safe order
            validated.data["accounts"].orEmpty().forEach { row ->
                database.accountQueries.insertRaw(
                    id = row.requiredLong("id"),
                    name = row.optionalString("name") ?: "",
                    identifier = row.optionalString("identifier"),
                    currency = row.optionalString("currency") ?: "EUR",
                    initial_balance = row.optionalDouble("initial_balance") ?: 0.0,
                    color = row.optionalString("color"),
                    is_primary = row.optionalLong("is_primary") ?: 0L,
                    created_at = row.optionalString("created_at") ?: now,
                    updated_at = row.optionalString("updated_at") ?: now,
                )
            }

            validated.data["categories"].orEmpty().forEach { row ->
                database.categoryQueries.insertRaw(
                    id = row.requiredLong("id"),
                    name = row.optionalString("name") ?: "",
                    kind = row.optionalString("kind") ?: "expense",
                    icon = row.optionalString("icon"),
                    created_at = row.optionalString("created_at") ?: now,
                )
            }

            validated.data["recurring_rules"].orEmpty().forEach { row ->
                val nextExecution = row.optionalString("next_execution") ?: now.substring(0, 10)
                val anchorDay = row.optionalLong("anchor_day")
                    ?: runCatching { dayOfIso(nextExecution).toLong() }.getOrNull()
                database.recurringRuleQueries.insertRaw(
                    id = row.requiredLong("id"),
                    type = row.optionalString("type") ?: "expense",
                    amount = row.optionalDouble("amount") ?: 0.0,
                    currency = row.optionalString("currency") ?: "EUR",
                    account_id = row.requiredLong("account_id"),
                    destination_account_id = row.optionalLong("destination_account_id"),
                    category_id = row.optionalLong("category_id"),
                    notes = row.optionalString("notes"),
                    frequency = row.optionalString("frequency") ?: "monthly",
                    interval_days = row.optionalLong("interval_days"),
                    next_execution = nextExecution,
                    active = row.optionalLong("active") ?: 1L,
                    last_run_date = row.optionalString("last_run_date"),
                    fx_rate = row.optionalDouble("fx_rate"),
                    anchor_day = anchorDay,
                    created_at = row.optionalString("created_at") ?: now,
                )
            }

            validated.data["transactions"].orEmpty().forEach { row ->
                database.transactionQueries.insertRaw(
                    id = row.optionalLong("id"),
                    type = row.optionalString("type") ?: "expense",
                    date = row.optionalString("date") ?: now.substring(0, 10),
                    amount = row.optionalDouble("amount") ?: 0.0,
                    currency = row.optionalString("currency") ?: "EUR",
                    account_id = row.requiredLong("account_id"),
                    category_id = row.optionalLong("category_id"),
                    notes = row.optionalString("notes"),
                    destination_account_id = row.optionalLong("destination_account_id"),
                    destination_amount = row.optionalDouble("destination_amount"),
                    fx_rate = row.optionalDouble("fx_rate"),
                    source = row.optionalString("source") ?: "manual",
                    recurring_rule_id = row.optionalLong("recurring_rule_id"),
                    created_at = row.optionalString("created_at") ?: now,
                    updated_at = row.optionalString("updated_at") ?: now,
                    recurring_batch_id = row.optionalString("recurring_batch_id"),
                )
            }

            validated.data["exchange_rates"].orEmpty().forEach { row ->
                database.exchangeRateQueries.insertRaw(
                    id = row.optionalLong("id"),
                    currency = row.optionalString("currency") ?: "EUR",
                    rate_to_eur = row.optionalDouble("rate_to_eur") ?: 1.0,
                    fetched_at = row.optionalString("fetched_at") ?: now,
                    is_manual = row.optionalLong("is_manual") ?: 0L,
                )
            }

            validated.data["settings"].orEmpty().forEach { row ->
                val key = row.optionalString("key") ?: return@forEach
                val value = row.optionalString("value") ?: ""
                database.settingQueries.upsert(key = key, value_ = value)
            }

            validated.data["budgets"].orEmpty().forEach { row ->
                database.budgetQueries.insertRaw(
                    id = row.requiredLong("id"),
                    category_id = row.requiredLong("category_id"),
                    monthly_limit = row.optionalDouble("monthly_limit") ?: 0.0,
                    alert_threshold = row.optionalDouble("alert_threshold") ?: 0.8,
                    created_at = row.optionalString("created_at") ?: now,
                    updated_at = row.optionalString("updated_at") ?: now,
                )
            }

            validated.data["savings_goals"].orEmpty().forEach { row ->
                database.savingsGoalQueries.insertRaw(
                    id = row.requiredLong("id"),
                    name = row.optionalString("name") ?: "",
                    target_amount = row.optionalDouble("target_amount") ?: 0.0,
                    current_amount = row.optionalDouble("current_amount") ?: 0.0,
                    linked_account_id = row.optionalLong("linked_account_id"),
                    target_date = row.optionalString("target_date"),
                    icon = row.optionalString("icon"),
                    color = row.optionalString("color"),
                    notes = row.optionalString("notes"),
                    archived = row.optionalLong("archived") ?: 0L,
                    created_at = row.optionalString("created_at") ?: now,
                    updated_at = row.optionalString("updated_at") ?: now,
                )
            }
        }
    }

    private fun String?.toJson(): JsonElement = if (this == null) JsonNull else JsonPrimitive(this)
    private fun Long?.toJson(): JsonElement = if (this == null) JsonNull else JsonPrimitive(this)
    private fun Double?.toJson(): JsonElement = if (this == null) JsonNull else JsonPrimitive(this)

    private fun JsonObject.optionalString(key: String): String? {
        val primitive = this[key] as? JsonPrimitive ?: return null
        return if (primitive is JsonNull) null else primitive.contentOrNull
    }

    private fun JsonObject.optionalDouble(key: String): Double? {
        val primitive = this[key] as? JsonPrimitive ?: return null
        return if (primitive is JsonNull || primitive.isString) null else primitive.doubleOrNull
    }

    private fun JsonObject.optionalLong(key: String): Long? {
        val primitive = this[key] as? JsonPrimitive ?: return null
        if (primitive is JsonNull || primitive.isString) return null
        return primitive.longOrNull ?: primitive.doubleOrNull?.toLong()
    }

    private fun JsonObject.requiredLong(key: String): Long =
        optionalLong(key) ?: throw IllegalStateException("Missing numeric field '$key' in backup row.")
}
