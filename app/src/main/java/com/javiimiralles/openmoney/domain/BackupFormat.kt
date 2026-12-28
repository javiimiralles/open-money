package com.javiimiralles.openmoney.domain

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull

class BackupValidationError(message: String) : IllegalArgumentException(message)

data class BackupFile(
    val app: String = "open-money",
    val backupVersion: Int = 1,
    val schemaVersion: Long,
    val exportedAt: String,
    val data: Map<String, List<JsonObject>>,
)

object BackupFormat {
    const val APP_ID = "open-money"
    const val BACKUP_VERSION = 1

    val BACKUP_TABLES: List<String> = listOf(
        "accounts",
        "categories",
        "transactions",
        "recurring_rules",
        "exchange_rates",
        "settings",
    )

    val OPTIONAL_BACKUP_TABLES: List<String> = listOf(
        "budgets",
        "savings_goals",
    )

    private val LEGACY_INVESTMENT_TABLES = setOf("instruments", "trades")

    private val TABLE_COLUMNS: Map<String, Set<String>> = mapOf(
        "accounts" to setOf(
            "id", "name", "identifier", "currency", "initial_balance",
            "color", "is_primary", "created_at", "updated_at",
        ),
        "categories" to setOf("id", "name", "kind", "icon", "created_at"),
        "transactions" to setOf(
            "id", "type", "date", "amount", "currency", "account_id", "category_id",
            "notes", "destination_account_id", "destination_amount", "fx_rate",
            "source", "recurring_rule_id", "created_at", "updated_at", "recurring_batch_id",
        ),
        "recurring_rules" to setOf(
            "id", "type", "amount", "currency", "account_id", "destination_account_id",
            "category_id", "notes", "frequency", "interval_days", "next_execution",
            "active", "last_run_date", "created_at", "fx_rate", "anchor_day",
        ),
        "exchange_rates" to setOf("id", "currency", "rate_to_eur", "fetched_at", "is_manual"),
        "settings" to setOf("key", "value"),
        "budgets" to setOf(
            "id", "category_id", "monthly_limit", "alert_threshold", "created_at", "updated_at",
        ),
        "savings_goals" to setOf(
            "id", "name", "target_amount", "current_amount", "linked_account_id",
            "target_date", "icon", "color", "notes", "archived", "created_at", "updated_at",
        ),
    )

    private val REFERENCED_TABLES = listOf("accounts", "categories", "recurring_rules")

    private val json = Json {
        ignoreUnknownKeys = false
        encodeDefaults = true
    }

    fun serializeBackup(file: BackupFile): String {
        val tablesToWrite = BACKUP_TABLES + OPTIONAL_BACKUP_TABLES.filter { file.data.containsKey(it) }
        val dataObj = JsonObject(
            tablesToWrite.associateWith { table ->
                JsonArray(file.data[table].orEmpty())
            },
        )
        val root = JsonObject(
            mapOf(
                "app" to JsonPrimitive(file.app),
                "backupVersion" to JsonPrimitive(file.backupVersion),
                "schemaVersion" to JsonPrimitive(file.schemaVersion),
                "exportedAt" to JsonPrimitive(file.exportedAt),
                "data" to dataObj,
            ),
        )
        return json.encodeToString(JsonObject.serializer(), root)
    }

    fun parseBackup(rawJson: String, currentSchemaVersion: Long): BackupFile {
        val element = try {
            json.parseToJsonElement(rawJson)
        } catch (_: Exception) {
            throw BackupValidationError("Archivo no válido: el fichero no es un JSON válido.")
        }
        return validateBackup(element, currentSchemaVersion)
    }

    fun validateBackup(value: JsonElement, currentSchemaVersion: Long): BackupFile {
        val root = value as? JsonObject
            ?: throw BackupValidationError("Archivo no válido: no contiene una copia de seguridad.")

        val app = (root["app"] as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull
        val backupVersion = numericValue(root["backupVersion"])
        if (app != APP_ID || backupVersion != BACKUP_VERSION.toDouble()) {
            throw BackupValidationError("Archivo no válido: no es una copia de seguridad de Open Money.")
        }

        val schemaVersionNum = numericValue(root["schemaVersion"])
        val exportedAt = (root["exportedAt"] as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull
        if (schemaVersionNum == null || exportedAt == null) {
            throw BackupValidationError("Archivo no válido: faltan los metadatos de la copia.")
        }
        val schemaVersion = schemaVersionNum.toLong()
        if (schemaVersion > currentSchemaVersion) {
            throw BackupValidationError(
                "Archivo no válido: fue creado por una versión más reciente de la app. Actualiza la app e inténtalo de nuevo.",
            )
        }

        val rawData = root["data"] as? JsonObject
            ?: throw BackupValidationError("Archivo no válido: faltan las tablas de datos.")

        val cleanedData = stripLegacyInvestmentData(rawData)
        validateDataShape(cleanedData)
        val parsedTables = validateRows(cleanedData)
        validateReferences(parsedTables)

        return BackupFile(
            app = APP_ID,
            backupVersion = BACKUP_VERSION,
            schemaVersion = schemaVersion,
            exportedAt = exportedAt,
            data = parsedTables,
        )
    }

    private fun stripLegacyInvestmentData(data: JsonObject): Map<String, JsonElement> {
        val mutable = data.filterKeys { it !in LEGACY_INVESTMENT_TABLES }.toMutableMap()
        val removedRuleIds = mutableSetOf<JsonPrimitive>()

        val rulesElement = mutable["recurring_rules"]
        if (rulesElement is JsonArray) {
            val kept = mutableListOf<JsonElement>()
            for (item in rulesElement) {
                if (item is JsonObject) {
                    val stripped = item.filterKeys { it != "instrument_id" }
                    val type = (stripped["type"] as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull
                    if (type == "investment") {
                        val id = stripped["id"] as? JsonPrimitive
                        if (id != null && id !is JsonNull) {
                            removedRuleIds.add(id)
                        }
                        continue
                    }
                    kept.add(JsonObject(stripped))
                } else {
                    kept.add(item)
                }
            }
            mutable["recurring_rules"] = JsonArray(kept)
        }

        if (removedRuleIds.isNotEmpty()) {
            val txsElement = mutable["transactions"]
            if (txsElement is JsonArray) {
                val updated = txsElement.map { item ->
                    if (item is JsonObject) {
                        val ruleRef = item["recurring_rule_id"] as? JsonPrimitive
                        if (ruleRef != null && ruleRef in removedRuleIds) {
                            JsonObject(item + ("recurring_rule_id" to JsonNull))
                        } else {
                            item
                        }
                    } else {
                        item
                    }
                }
                mutable["transactions"] = JsonArray(updated)
            }
        }

        return mutable
    }

    private fun validateDataShape(data: Map<String, JsonElement>) {
        for (table in BACKUP_TABLES) {
            if (data[table] !is JsonArray) {
                throw BackupValidationError(
                    "Archivo no válido: falta la tabla \"$table\" o no es una lista.",
                )
            }
        }
        for (table in OPTIONAL_BACKUP_TABLES) {
            val value = data[table]
            if (value != null && value !is JsonArray) {
                throw BackupValidationError(
                    "Archivo no válido: la tabla \"$table\" no es una lista.",
                )
            }
        }
        val knownTables = (BACKUP_TABLES + OPTIONAL_BACKUP_TABLES).toSet()
        for (key in data.keys) {
            if (key !in knownTables) {
                throw BackupValidationError("Archivo no válido: tabla desconocida \"$key\".")
            }
        }
    }

    private fun validateRows(data: Map<String, JsonElement>): Map<String, List<JsonObject>> {
        val result = linkedMapOf<String, List<JsonObject>>()
        val presentTables = BACKUP_TABLES + OPTIONAL_BACKUP_TABLES.filter { data.containsKey(it) }
        for (table in presentTables) {
            val array = data[table] as JsonArray
            val allowed = TABLE_COLUMNS.getValue(table)
            val rows = mutableListOf<JsonObject>()
            for (item in array) {
                val row = item as? JsonObject
                    ?: throw BackupValidationError(
                        "Archivo no válido: la tabla \"$table\" contiene una fila no válida.",
                    )
                for (key in row.keys) {
                    if (key !in allowed) {
                        throw BackupValidationError(
                            "Archivo no válido: la tabla \"$table\" tiene una columna desconocida \"$key\".",
                        )
                    }
                }
                rows.add(row)
            }
            result[table] = rows
        }

        val tablesRequiringId = REFERENCED_TABLES + OPTIONAL_BACKUP_TABLES.filter { result.containsKey(it) }
        for (table in tablesRequiringId) {
            for (row in result.getValue(table)) {
                if (numericValue(row["id"]) == null) {
                    throw BackupValidationError(
                        "Archivo no válido: la tabla \"$table\" tiene una fila sin id numérico.",
                    )
                }
            }
        }

        for (row in result.getValue("settings")) {
            val key = (row["key"] as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull
            if (key == null) {
                throw BackupValidationError(
                    "Archivo no válido: la tabla \"settings\" tiene una fila sin clave de texto.",
                )
            }
        }

        return result
    }

    private fun validateReferences(data: Map<String, List<JsonObject>>) {
        val accounts = idSet(data.getValue("accounts"))
        val categories = idSet(data.getValue("categories"))
        val recurringRules = idSet(data.getValue("recurring_rules"))

        for (row in data.getValue("recurring_rules")) {
            assertReference("recurring_rules", "account_id", row["account_id"], accounts, "accounts")
            assertReference(
                "recurring_rules",
                "destination_account_id",
                row["destination_account_id"],
                accounts,
                "accounts",
            )
            assertReference("recurring_rules", "category_id", row["category_id"], categories, "categories")
        }

        for (row in data.getValue("transactions")) {
            assertReference("transactions", "account_id", row["account_id"], accounts, "accounts")
            assertReference("transactions", "category_id", row["category_id"], categories, "categories")
            assertReference(
                "transactions",
                "destination_account_id",
                row["destination_account_id"],
                accounts,
                "accounts",
            )
            assertReference(
                "transactions",
                "recurring_rule_id",
                row["recurring_rule_id"],
                recurringRules,
                "recurring_rules",
            )
        }

        for (row in data["budgets"].orEmpty()) {
            assertReference("budgets", "category_id", row["category_id"], categories, "categories")
        }

        for (row in data["savings_goals"].orEmpty()) {
            assertReference(
                "savings_goals",
                "linked_account_id",
                row["linked_account_id"],
                accounts,
                "accounts",
            )
        }
    }

    private fun idSet(rows: List<JsonObject>): Set<Double> =
        rows.mapNotNullTo(mutableSetOf()) { numericValue(it["id"]) }

    private fun assertReference(
        table: String,
        column: String,
        value: JsonElement?,
        targets: Set<Double>,
        targetTable: String,
    ) {
        if (value == null || value is JsonNull) return
        val numeric = numericValue(value)
        if (numeric == null || numeric !in targets) {
            throw BackupValidationError(
                "Archivo no válido: $table.$column referencia una fila inexistente de $targetTable.",
            )
        }
    }

    internal fun numericValue(element: JsonElement?): Double? {
        val primitive = element as? JsonPrimitive ?: return null
        if (primitive is JsonNull || primitive.isString) return null
        val value = primitive.doubleOrNull ?: return null
        return if (value.isFinite()) value else null
    }
}
