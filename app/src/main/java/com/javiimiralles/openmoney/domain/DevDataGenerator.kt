package com.javiimiralles.openmoney.domain

import com.javiimiralles.openmoney.data.model.AccountInput
import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import com.javiimiralles.openmoney.data.model.RecurringRuleInput
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.data.model.TransactionInput
import com.javiimiralles.openmoney.data.model.TransactionType
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.floor

const val DEV_SEED_DEFAULT = 20260904
const val MONTHS_OF_HISTORY = 12
const val MIN_DAILY_SPENDS_PER_MONTH = 50
const val MAX_DAILY_SPENDS_PER_MONTH = 90

val DEV_RATES_TO_EUR: Map<String, Double> = mapOf(
    "USD" to 0.92,
    "GBP" to 1.17,
)

data class DevSeedOptions(
    val seed: Int = DEV_SEED_DEFAULT,
    val today: String = todayIso(),
    val monthsOfHistory: Int = MONTHS_OF_HISTORY,
)

data class DevAccountSpec(
    val key: String,
    val input: AccountInput,
)

data class DevTransactionDraft(
    val type: TransactionType,
    val date: String,
    val amount: Double,
    val currency: String,
    val accountKey: String,
    val destinationAccountKey: String?,
    val destinationAmount: Double?,
    val fxRate: Double?,
    val categoryId: Long?,
    val notes: String?,
)

data class DevRecurringRuleDraft(
    val type: RecurringRuleType,
    val amount: Double,
    val currency: String,
    val accountKey: String,
    val destinationAccountKey: String?,
    val categoryId: Long?,
    val notes: String?,
    val frequency: RecurrenceFrequency,
    val intervalDays: Long?,
    val nextExecution: String,
    val active: Boolean,
    val fxRate: Double?,
)

data class DevExchangeRateDraft(
    val currency: String,
    val rateToEur: Double,
)

data class DevBudgetDraft(
    val categoryId: Long,
    val monthlyLimit: Double,
    val alertThreshold: Double = 0.8,
)

data class DevSavingsGoalDraft(
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val linkedAccountKey: String? = null,
    val targetDate: String? = null,
    val icon: String? = null,
    val color: String? = null,
    val notes: String? = null,
)

data class DevDataset(
    val accounts: List<DevAccountSpec>,
    val transactions: List<DevTransactionDraft>,
    val recurringRules: List<DevRecurringRuleDraft>,
    val exchangeRates: List<DevExchangeRateDraft>,
    val budgets: List<DevBudgetDraft>,
    val savingsGoals: List<DevSavingsGoalDraft>,
)

object DevDataGenerator {
    private val DEV_ACCOUNTS = listOf(
        DevAccountSpec(
            key = "primary",
            input = AccountInput(
                name = "Cuenta principal",
                identifier = "ES12 2100 **** 1234",
                currency = "EUR",
                initialBalance = 1250.0,
                color = "#4f9cf9",
                isPrimary = true,
            ),
        ),
        DevAccountSpec(
            key = "savings",
            input = AccountInput(
                name = "Ahorro",
                identifier = null,
                currency = "EUR",
                initialBalance = 5200.0,
                color = "#2ead4b",
            ),
        ),
        DevAccountSpec(
            key = "card",
            input = AccountInput(
                name = "Tarjeta",
                identifier = "**** 5678",
                currency = "EUR",
                initialBalance = 300.0,
                color = "#ffc091",
            ),
        ),
        DevAccountSpec(
            key = "cash",
            input = AccountInput(
                name = "Efectivo",
                identifier = null,
                currency = "EUR",
                initialBalance = 150.0,
                color = "#ffd11a",
            ),
        ),
        DevAccountSpec(
            key = "usd",
            input = AccountInput(
                name = "Cuenta USD",
                identifier = null,
                currency = "USD",
                initialBalance = 800.0,
                color = "#38c8ff",
            ),
        ),
        DevAccountSpec(
            key = "gbp",
            input = AccountInput(
                name = "Ahorro GBP",
                identifier = null,
                currency = "GBP",
                initialBalance = 400.0,
                color = "#b691ff",
            ),
        ),
    )

    private val currencyByAccountKey = DEV_ACCOUNTS.associate { it.key to it.input.currency }

    private data class SpendTemplate(
        val categoryId: Long,
        val merchants: List<String>,
        val min: Double,
        val max: Double,
        val weight: Int,
    )

    private val EXPENSE_SPENDS = listOf(
        SpendTemplate(8, listOf("Mercadona", "Carrefour", "Lidl", "Día", "Frutería"), 12.0, 95.0, 22),
        SpendTemplate(18, listOf("Menú del día", "Pizzería Da Vinci", "Bar Manolo", "Sushi"), 9.0, 65.0, 10),
        SpendTemplate(9, listOf("Gasolinera", "Metro", "Parking centro", "Peaje"), 2.0, 75.0, 10),
        SpendTemplate(10, listOf("Luz", "Agua", "Gas", "Internet"), 18.0, 95.0, 4),
        SpendTemplate(11, listOf("Cine", "Steam", "Concierto"), 8.0, 55.0, 6),
        SpendTemplate(12, listOf("Farmacia", "Dentista", "Fisio"), 4.0, 90.0, 4),
        SpendTemplate(13, listOf("Zara", "H&M", "Decathlon"), 15.0, 130.0, 4),
        SpendTemplate(14, listOf("Libros", "Curso online"), 8.0, 45.0, 2),
        SpendTemplate(15, listOf("Pienso", "Veterinario"), 12.0, 60.0, 2),
        SpendTemplate(16, listOf("Regalo cumple"), 15.0, 90.0, 2),
        SpendTemplate(17, listOf("Hotel", "Vuelo", "Apartamento"), 120.0, 850.0, 1),
        SpendTemplate(25, listOf("Ikea", "Ferretería", "Bazar"), 8.0, 160.0, 3),
        SpendTemplate(22, listOf("Pádel", "Piscina"), 6.0, 14.0, 2),
        SpendTemplate(23, listOf("Teatro", "Museo", "Exposición"), 8.0, 35.0, 2),
        SpendTemplate(26, listOf("Varios", "Bizum"), 3.0, 45.0, 6),
    )

    private val INCOME_SOURCES = listOf(
        SpendTemplate(5, listOf("Wallapop", "Venta bici", "Clases particulares"), 20.0, 150.0, 5),
        SpendTemplate(6, listOf("Devolución", "Reembolso"), 15.0, 120.0, 2),
    )

    private val SPEND_ACCOUNTS = listOf(
        "primary" to 55,
        "card" to 28,
        "cash" to 12,
        "usd" to 5,
    )

    private class Mulberry32(seed: Int) {
        private var state: UInt = seed.toUInt()

        fun next(): Double {
            state += 0x6d2b79f5u
            var t = state
            t = (t xor (t shr 15)) * (t or 1u)
            t = t xor (t + (t xor (t shr 7)) * (t or 61u))
            return ((t xor (t shr 14)).toDouble()) / 4294967296.0
        }

        fun int(min: Int, max: Int): Int = min + floor(next() * (max - min + 1)).toInt()

        fun amount(min: Double, max: Double): Double = roundToCents(min + next() * (max - min))

        fun <T> pick(items: List<T>): T = items[floor(next() * items.size).toInt()]

        fun chance(probability: Double): Boolean = next() < probability

        fun <T> weighted(items: List<T>, weightOf: (T) -> Int): T {
            val total = items.sumOf(weightOf)
            var roll = next() * total
            for (item in items) {
                roll -= weightOf(item)
                if (roll <= 0.0) return item
            }
            return items.last()
        }
    }

    private fun isoDate(yearMonth: YearMonth, day: Int): String =
        yearMonth.atDay(minOf(day, yearMonth.lengthOfMonth())).toString()

    private fun shiftDays(iso: String, delta: Long): String =
        LocalDate.parse(iso).plusDays(delta).toString()

    private fun currencyOf(accountKey: String): String =
        currencyByAccountKey[accountKey]
            ?: throw IllegalArgumentException("Unknown dev account key: $accountKey")

    fun generateDevDataset(options: DevSeedOptions = DevSeedOptions()): DevDataset {
        val rng = Mulberry32(options.seed)
        val today = LocalDate.parse(options.today)
        val todayYm = YearMonth.of(today.year, today.month)
        val transactions = mutableListOf<DevTransactionDraft>()

        for (offset in (options.monthsOfHistory - 1) downTo 0) {
            val ym = todayYm.minusMonths(offset.toLong())
            val maxDay = if (offset == 0) today.dayOfMonth else ym.lengthOfMonth()
            pushMonthlyFixed(rng, transactions, ym, maxDay, offset)
            pushDailySpends(rng, transactions, ym, maxDay)
        }

        return DevDataset(
            accounts = DEV_ACCOUNTS,
            transactions = transactions,
            recurringRules = buildRecurringRules(options.today),
            exchangeRates = DEV_RATES_TO_EUR.map { (currency, rate) ->
                DevExchangeRateDraft(currency = currency, rateToEur = rate)
            },
            budgets = buildBudgets(),
            savingsGoals = buildSavingsGoals(today),
        )
    }

    private fun buildBudgets(): List<DevBudgetDraft> = listOf(
        DevBudgetDraft(categoryId = 8, monthlyLimit = 420.0, alertThreshold = 0.8),
        DevBudgetDraft(categoryId = 18, monthlyLimit = 220.0, alertThreshold = 0.8),
        DevBudgetDraft(categoryId = 9, monthlyLimit = 180.0, alertThreshold = 0.8),
        DevBudgetDraft(categoryId = 11, monthlyLimit = 120.0, alertThreshold = 0.8),
        DevBudgetDraft(categoryId = 19, monthlyLimit = 40.0, alertThreshold = 0.9),
    )

    private fun buildSavingsGoals(today: LocalDate): List<DevSavingsGoalDraft> = listOf(
        DevSavingsGoalDraft(
            name = "Fondo de emergencia",
            targetAmount = 10_000.0,
            linkedAccountKey = "savings",
            icon = "piggy-bank",
            color = "#16a34a",
            notes = "6 meses de gastos esenciales",
        ),
        DevSavingsGoalDraft(
            name = "Viaje a Japón",
            targetAmount = 3_500.0,
            currentAmount = 1_450.0,
            targetDate = today.plusMonths(8).toString(),
            icon = "airplane",
            color = "#2563eb",
            notes = "Vuelos, alojamiento y trenes",
        ),
        DevSavingsGoalDraft(
            name = "Renovar portátil",
            targetAmount = 1_800.0,
            currentAmount = 650.0,
            targetDate = today.plusMonths(5).toString(),
            icon = "cellphone",
            color = "#18181b",
            notes = "Equipo de trabajo",
        ),
    )

    private fun push(
        transactions: MutableList<DevTransactionDraft>,
        ym: YearMonth,
        maxDay: Int,
        day: Int,
        type: TransactionType,
        amount: Double,
        currency: String,
        accountKey: String,
        destinationAccountKey: String? = null,
        destinationAmount: Double? = null,
        fxRate: Double? = null,
        categoryId: Long? = null,
        notes: String? = null,
    ) {
        transactions.add(
            DevTransactionDraft(
                type = type,
                date = isoDate(ym, minOf(day, maxDay)),
                amount = amount,
                currency = currency,
                accountKey = accountKey,
                destinationAccountKey = destinationAccountKey,
                destinationAmount = destinationAmount,
                fxRate = fxRate,
                categoryId = categoryId,
                notes = notes,
            ),
        )
    }

    private fun pushMonthlyFixed(
        rng: Mulberry32,
        txs: MutableList<DevTransactionDraft>,
        ym: YearMonth,
        maxDay: Int,
        monthOffset: Int,
    ) {
        push(txs, ym, maxDay, 1, TransactionType.INCOME, 2400.0, "EUR", "primary", categoryId = 1, notes = "Nómina mensual")
        push(txs, ym, maxDay, 5, TransactionType.EXPENSE, 850.0, "EUR", "primary", categoryId = 7, notes = "Alquiler piso")
        push(txs, ym, maxDay, 12, TransactionType.EXPENSE, 12.99, "EUR", "primary", categoryId = 19, notes = "Netflix")
        push(txs, ym, maxDay, 18, TransactionType.EXPENSE, 10.99, "EUR", "primary", categoryId = 19, notes = "Spotify")
        push(txs, ym, maxDay, 3, TransactionType.EXPENSE, 35.0, "EUR", "card", categoryId = 22, notes = "Gimnasio")
        push(txs, ym, maxDay, 20, TransactionType.EXPENSE, 19.95, "EUR", "primary", categoryId = 24, notes = "Tarifa móvil")
        push(txs, ym, maxDay, 25, TransactionType.INCOME, rng.amount(2.5, 7.5), "EUR", "savings", categoryId = 3, notes = "Intereses")
        push(txs, ym, maxDay, 10, TransactionType.INCOME, rng.amount(700.0, 1100.0), "USD", "usd", categoryId = 5, notes = "Freelance")
        push(txs, ym, maxDay, 2, TransactionType.TRANSFER, 200.0, "EUR", "primary", destinationAccountKey = "savings", destinationAmount = 200.0, notes = "Ahorro mensual")
        push(txs, ym, maxDay, 3, TransactionType.INVESTMENT, 200.0, "EUR", "primary", categoryId = 27, notes = "Aporte fondos indexados")
        push(txs, ym, maxDay, 28, TransactionType.TRANSFER, 300.0, "EUR", "primary", destinationAccountKey = "card", destinationAmount = 300.0, notes = "Pago tarjeta")
        push(txs, ym, maxDay, 10, TransactionType.TRANSFER, 100.0, "EUR", "primary", destinationAccountKey = "cash", destinationAmount = 100.0, notes = "Retirada cajero")

        val eurToGbpRate = roundToCents(1.0 / DEV_RATES_TO_EUR.getValue("GBP"))
        val eurToGbp = roundToCents(100.0 * eurToGbpRate)
        push(txs, ym, maxDay, 8, TransactionType.TRANSFER, 100.0, "EUR", "primary", destinationAccountKey = "gbp", destinationAmount = eurToGbp, fxRate = eurToGbpRate, notes = "Ahorro en libras")

        if (monthOffset % 3 == 0) {
            push(txs, ym, maxDay, 15, TransactionType.INCOME, 350.0, "EUR", "primary", categoryId = 2, notes = "Bonus trimestral")
            val usdRate = DEV_RATES_TO_EUR.getValue("USD")
            push(txs, ym, maxDay, 15, TransactionType.TRANSFER, 400.0, "USD", "usd", destinationAccountKey = "primary", destinationAmount = roundToCents(400.0 * usdRate), fxRate = usdRate, notes = "Repatriar dólares")
        }
        if (monthOffset % 3 == 1) {
            push(txs, ym, maxDay, 22, TransactionType.EXPENSE, 65.0, "EUR", "primary", categoryId = 20, notes = "Tasa de basuras")
        }
        if (monthOffset == 6) {
            push(txs, ym, maxDay, 9, TransactionType.EXPENSE, 285.0, "EUR", "primary", categoryId = 21, notes = "Seguro coche")
        }
        if (ym.monthValue in setOf(6, 7, 8)) {
            push(txs, ym, maxDay, rng.int(5, 25), TransactionType.EXPENSE, rng.amount(400.0, 900.0), "EUR", "primary", categoryId = 17, notes = rng.pick(listOf("Hotel", "Vuelo", "Apartamento")))
        }
    }

    private fun pushDailySpends(
        rng: Mulberry32,
        txs: MutableList<DevTransactionDraft>,
        ym: YearMonth,
        maxDay: Int,
    ) {
        val count = rng.int(MIN_DAILY_SPENDS_PER_MONTH, MAX_DAILY_SPENDS_PER_MONTH)
        repeat(count) {
            val template = rng.weighted(EXPENSE_SPENDS) { it.weight }
            val accountKey = rng.weighted(SPEND_ACCOUNTS) { it.second }.first
            push(
                txs, ym, maxDay, rng.int(1, maxDay),
                TransactionType.EXPENSE,
                rng.amount(template.min, template.max),
                currencyOf(accountKey),
                accountKey,
                categoryId = template.categoryId,
                notes = if (rng.chance(0.1)) null else rng.pick(template.merchants),
            )
        }
        val extraIncomes = rng.int(1, 3)
        repeat(extraIncomes) {
            val template = rng.weighted(INCOME_SOURCES) { it.weight }
            push(
                txs, ym, maxDay, rng.int(1, maxDay),
                TransactionType.INCOME,
                rng.amount(template.min, template.max),
                "EUR",
                if (rng.chance(0.7)) "primary" else "card",
                categoryId = template.categoryId,
                notes = rng.pick(template.merchants),
            )
        }
    }

    private fun buildRecurringRules(today: String): List<DevRecurringRuleDraft> {
        val parsed = LocalDate.parse(today)
        val nextYm = YearMonth.of(parsed.year, parsed.month).plusMonths(1)
        val nextMonthDay = { day: Int -> isoDate(nextYm, day) }
        return listOf(
            DevRecurringRuleDraft(RecurringRuleType.INCOME, 2400.0, "EUR", "primary", null, 1, "Nómina mensual", RecurrenceFrequency.MONTHLY, null, nextMonthDay(1), true, null),
            DevRecurringRuleDraft(RecurringRuleType.EXPENSE, 850.0, "EUR", "primary", null, 7, "Alquiler piso", RecurrenceFrequency.MONTHLY, null, nextMonthDay(5), true, null),
            DevRecurringRuleDraft(RecurringRuleType.EXPENSE, 12.99, "EUR", "primary", null, 19, "Netflix", RecurrenceFrequency.MONTHLY, null, nextMonthDay(12), true, null),
            DevRecurringRuleDraft(RecurringRuleType.TRANSFER, 200.0, "EUR", "primary", "savings", null, "Ahorro mensual", RecurrenceFrequency.MONTHLY, null, nextMonthDay(2), true, null),
            DevRecurringRuleDraft(RecurringRuleType.EXPENSE, 35.0, "EUR", "card", null, 22, "Gimnasio", RecurrenceFrequency.EVERY_N_DAYS, 30, shiftDays(today, -20), true, null),
            DevRecurringRuleDraft(RecurringRuleType.INCOME, 120.0, "EUR", "card", null, 5, "Venta Wallapop", RecurrenceFrequency.WEEKLY, null, shiftDays(today, 7), true, null),
            DevRecurringRuleDraft(RecurringRuleType.TRANSFER, 300.0, "USD", "usd", "primary", null, "Repatriar dólares", RecurrenceFrequency.MONTHLY, null, shiftDays(today, 15), false, DEV_RATES_TO_EUR.getValue("USD")),
            DevRecurringRuleDraft(RecurringRuleType.EXPENSE, 285.0, "EUR", "primary", null, 21, "Seguro coche", RecurrenceFrequency.YEARLY, null, shiftDays(today, 300), true, null),
        )
    }

    fun toTransactionInputs(
        dataset: DevDataset,
        accountIds: Map<String, Long>,
    ): List<TransactionInput> = dataset.transactions.map { draft ->
        val accountId = accountIds[draft.accountKey]
            ?: throw IllegalStateException("Unknown dev account key: ${draft.accountKey}")
        if (draft.type == TransactionType.TRANSFER) {
            val destinationAccountId = draft.destinationAccountKey?.let { accountIds[it] }
                ?: throw IllegalStateException("Transfer draft is missing a destination account")
            TransactionInput.Transfer(
                date = draft.date,
                amount = draft.amount,
                currency = draft.currency,
                accountId = accountId,
                destinationAccountId = destinationAccountId,
                destinationAmount = draft.destinationAmount ?: draft.amount,
                fxRate = draft.fxRate,
                notes = draft.notes,
            )
        } else {
            TransactionInput.Standard(
                type = draft.type,
                date = draft.date,
                amount = draft.amount,
                currency = draft.currency,
                accountId = accountId,
                categoryId = draft.categoryId,
                notes = draft.notes,
            )
        }
    }

    fun toRecurringRuleInputs(
        dataset: DevDataset,
        accountIds: Map<String, Long>,
    ): List<RecurringRuleInput> = dataset.recurringRules.map { draft ->
        val accountId = accountIds[draft.accountKey]
            ?: throw IllegalStateException("Unknown dev account key: ${draft.accountKey}")
        val destinationAccountId = if (draft.destinationAccountKey == null) {
            null
        } else {
            accountIds[draft.destinationAccountKey]
                ?: throw IllegalStateException("Recurring rule draft is missing a destination account")
        }
        RecurringRuleInput(
            type = draft.type,
            amount = draft.amount,
            currency = draft.currency,
            accountId = accountId,
            destinationAccountId = destinationAccountId,
            categoryId = draft.categoryId,
            notes = draft.notes,
            frequency = draft.frequency,
            intervalDays = draft.intervalDays,
            nextExecution = draft.nextExecution,
            active = draft.active,
            fxRate = draft.fxRate,
        )
    }
}
