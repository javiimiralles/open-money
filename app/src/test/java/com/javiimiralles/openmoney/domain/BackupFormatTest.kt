package com.javiimiralles.openmoney.domain

import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupFormatTest {
    private val schemaVersion = 12L

    private fun validFile(): BackupFile = BackupFile(
        schemaVersion = 7L,
        exportedAt = "2026-09-03T00:00:00.000Z",
        data = linkedMapOf(
            "accounts" to listOf(
                JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(1),
                        "name" to JsonPrimitive("Cash"),
                        "identifier" to JsonNull,
                        "currency" to JsonPrimitive("EUR"),
                        "initial_balance" to JsonPrimitive(100),
                        "created_at" to JsonPrimitive("2026-01-01"),
                        "updated_at" to JsonPrimitive("2026-01-01"),
                    ),
                ),
            ),
            "categories" to listOf(
                JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(1),
                        "name" to JsonPrimitive("Food"),
                        "kind" to JsonPrimitive("expense"),
                        "created_at" to JsonPrimitive("2026-01-01"),
                    ),
                ),
            ),
            "transactions" to listOf(
                JsonObject(
                    mapOf(
                        "id" to JsonPrimitive(1),
                        "type" to JsonPrimitive("expense"),
                        "date" to JsonPrimitive("2026-02-01"),
                        "amount" to JsonPrimitive(12.5),
                        "currency" to JsonPrimitive("EUR"),
                        "account_id" to JsonPrimitive(1),
                        "category_id" to JsonPrimitive(1),
                        "notes" to JsonPrimitive("Lunch"),
                        "destination_account_id" to JsonNull,
                        "destination_amount" to JsonNull,
                        "fx_rate" to JsonNull,
                        "source" to JsonPrimitive("manual"),
                        "recurring_rule_id" to JsonNull,
                        "created_at" to JsonPrimitive("2026-02-01"),
                        "updated_at" to JsonPrimitive("2026-02-01"),
                        "recurring_batch_id" to JsonNull,
                    ),
                ),
            ),
            "recurring_rules" to emptyList(),
            "exchange_rates" to emptyList(),
            "settings" to listOf(
                JsonObject(
                    mapOf(
                        "key" to JsonPrimitive("recurring_last_batch"),
                        "value" to JsonPrimitive("{}"),
                    ),
                ),
            ),
        ),
    )

    @Test
    fun roundTripsValidBackup() {
        val file = validFile()
        val parsed = BackupFormat.parseBackup(BackupFormat.serializeBackup(file), schemaVersion)
        assertEquals(file, parsed)
    }

    @Test
    fun rejectsInvalidJsonAndForeignPayloads() {
        assertErrorContains("no es un JSON válido") {
            BackupFormat.parseBackup("not json{", schemaVersion)
        }
        assertErrorContains("no contiene una copia") {
            BackupFormat.parseBackup("[1,2]", schemaVersion)
        }
        assertErrorContains("no es una copia de seguridad de Open Money") {
            BackupFormat.parseBackup("""{"app":"other","backupVersion":1}""", schemaVersion)
        }
        assertErrorContains("versión más reciente") {
            BackupFormat.parseBackup(
                BackupFormat.serializeBackup(validFile().copy(schemaVersion = 99)),
                schemaVersion,
            )
        }
    }

    @Test
    fun rejectsDanglingReferences() {
        val brokenJson = BackupFormat.serializeBackup(validFile()).replace("\"account_id\":1", "\"account_id\":99")
        assertErrorContains("transactions.account_id referencia una fila inexistente de accounts") {
            BackupFormat.parseBackup(brokenJson, schemaVersion)
        }
    }

    @Test
    fun stripsLegacyInvestmentTablesAndRules() {
        val legacyJson = """
            {
              "app": "open-money",
              "backupVersion": 1,
              "schemaVersion": 7,
              "exportedAt": "2026-09-03T00:00:00.000Z",
              "data": {
                "accounts": [{"id": 1, "name": "Cash", "currency": "EUR", "initial_balance": 100}],
                "categories": [{"id": 1, "name": "Food", "kind": "expense"}],
                "transactions": [
                  {"id": 1, "type": "expense", "date": "2026-02-01", "amount": 10, "currency": "EUR", "account_id": 1, "recurring_rule_id": 10},
                  {"id": 2, "type": "expense", "date": "2026-02-02", "amount": 5, "currency": "EUR", "account_id": 1, "recurring_rule_id": 11}
                ],
                "recurring_rules": [
                  {"id": 10, "type": "investment", "amount": 100, "currency": "EUR", "account_id": 1, "instrument_id": 1, "frequency": "monthly", "next_execution": "2026-10-01", "active": 1},
                  {"id": 11, "type": "expense", "amount": 10, "currency": "EUR", "account_id": 1, "instrument_id": null, "frequency": "monthly", "next_execution": "2026-10-01", "active": 1}
                ],
                "instruments": [{"id": 1, "symbol": "SAN.MC"}],
                "trades": [{"id": 1, "instrument_id": 1}],
                "exchange_rates": [],
                "settings": []
              }
            }
        """.trimIndent()
        val parsed = BackupFormat.parseBackup(legacyJson, schemaVersion)
        assertFalse(parsed.data.containsKey("instruments"))
        assertFalse(parsed.data.containsKey("trades"))
        assertEquals(1, parsed.data.getValue("recurring_rules").size)
        assertFalse(parsed.data.getValue("recurring_rules")[0].containsKey("instrument_id"))
        assertEquals(JsonNull, parsed.data.getValue("transactions")[0]["recurring_rule_id"])
        assertEquals(JsonPrimitive(11), parsed.data.getValue("transactions")[1]["recurring_rule_id"])
    }

    @Test
    fun roundTripsOptionalBudgetsAndSavingsGoals() {
        val base = validFile()
        val withExtras = base.copy(
            data = linkedMapOf<String, List<JsonObject>>().apply {
                putAll(base.data)
                put(
                    "budgets",
                    listOf(
                        JsonObject(
                            mapOf(
                                "id" to JsonPrimitive(1),
                                "category_id" to JsonPrimitive(1),
                                "monthly_limit" to JsonPrimitive(300),
                                "alert_threshold" to JsonPrimitive(0.8),
                                "created_at" to JsonPrimitive("2026-09-01"),
                                "updated_at" to JsonPrimitive("2026-09-01"),
                            ),
                        ),
                    ),
                )
                put(
                    "savings_goals",
                    listOf(
                        JsonObject(
                            mapOf(
                                "id" to JsonPrimitive(1),
                                "name" to JsonPrimitive("Viaje"),
                                "target_amount" to JsonPrimitive(2000),
                                "current_amount" to JsonPrimitive(500),
                                "linked_account_id" to JsonPrimitive(1),
                                "target_date" to JsonPrimitive("2027-06-01"),
                                "icon" to JsonPrimitive("airplane"),
                                "color" to JsonPrimitive("#2563eb"),
                                "notes" to JsonNull,
                                "archived" to JsonPrimitive(0),
                                "created_at" to JsonPrimitive("2026-09-01"),
                                "updated_at" to JsonPrimitive("2026-09-01"),
                            ),
                        ),
                    ),
                )
            },
        )
        val parsed = BackupFormat.parseBackup(BackupFormat.serializeBackup(withExtras), schemaVersion)
        assertEquals(withExtras, parsed)
    }

    @Test
    fun rejectsDanglingBudgetAndGoalReferences() {
        val base = validFile()
        val badBudget = base.copy(
            data = base.data + (
                "budgets" to listOf(
                    JsonObject(
                        mapOf(
                            "id" to JsonPrimitive(1),
                            "category_id" to JsonPrimitive(999),
                            "monthly_limit" to JsonPrimitive(100),
                        ),
                    ),
                )
                ),
        )
        assertErrorContains("budgets.category_id referencia una fila inexistente de categories") {
            BackupFormat.parseBackup(BackupFormat.serializeBackup(badBudget), schemaVersion)
        }

        val badGoal = base.copy(
            data = base.data + (
                "savings_goals" to listOf(
                    JsonObject(
                        mapOf(
                            "id" to JsonPrimitive(1),
                            "name" to JsonPrimitive("Meta"),
                            "target_amount" to JsonPrimitive(500),
                            "linked_account_id" to JsonPrimitive(999),
                        ),
                    ),
                )
                ),
        )
        assertErrorContains("savings_goals.linked_account_id referencia una fila inexistente de accounts") {
            BackupFormat.parseBackup(BackupFormat.serializeBackup(badGoal), schemaVersion)
        }
    }

    private fun assertErrorContains(expected: String, block: () -> Unit) {
        try {
            block()
            throw AssertionError("Expected BackupValidationError containing '$expected'")
        } catch (error: BackupValidationError) {
            assertTrue(
                "Expected '${error.message}' to contain '$expected'",
                error.message?.contains(expected) == true,
            )
        }
    }
}
