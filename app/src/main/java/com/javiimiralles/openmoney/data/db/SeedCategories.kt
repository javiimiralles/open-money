package com.javiimiralles.openmoney.data.db

import app.cash.sqldelight.db.SqlDriver
import com.javiimiralles.openmoney.data.model.CategoryKind

data class SeedCategory(
    val id: Long,
    val name: String,
    val kind: CategoryKind,
    val icon: String,
)

object SeedCategories {
    val BASE_CATEGORIES: List<SeedCategory> = listOf(
        // Income (6)
        SeedCategory(1, "Nómina", CategoryKind.INCOME, "briefcase"),
        SeedCategory(2, "Bonus", CategoryKind.INCOME, "cash-plus"),
        SeedCategory(3, "Intereses", CategoryKind.INCOME, "percent"),
        SeedCategory(4, "Alquileres", CategoryKind.INCOME, "home-city"),
        SeedCategory(5, "Ventas", CategoryKind.INCOME, "storefront"),
        SeedCategory(6, "Otros ingresos", CategoryKind.INCOME, "cash-multiple"),
        // Expense (20)
        SeedCategory(7, "Vivienda", CategoryKind.EXPENSE, "home"),
        SeedCategory(8, "Alimentación", CategoryKind.EXPENSE, "cart"),
        SeedCategory(9, "Transporte", CategoryKind.EXPENSE, "bus"),
        SeedCategory(10, "Facturas", CategoryKind.EXPENSE, "receipt-text"),
        SeedCategory(11, "Ocio", CategoryKind.EXPENSE, "gamepad-variant"),
        SeedCategory(12, "Salud", CategoryKind.EXPENSE, "heart-pulse"),
        SeedCategory(13, "Ropa", CategoryKind.EXPENSE, "tshirt-crew"),
        SeedCategory(14, "Educación", CategoryKind.EXPENSE, "school"),
        SeedCategory(15, "Mascotas", CategoryKind.EXPENSE, "dog"),
        SeedCategory(16, "Regalos", CategoryKind.EXPENSE, "gift"),
        SeedCategory(17, "Viajes", CategoryKind.EXPENSE, "airplane"),
        SeedCategory(18, "Restaurantes", CategoryKind.EXPENSE, "silverware-fork-knife"),
        SeedCategory(19, "Suscripciones", CategoryKind.EXPENSE, "autorenew"),
        SeedCategory(20, "Impuestos", CategoryKind.EXPENSE, "bank"),
        SeedCategory(21, "Seguro del coche", CategoryKind.EXPENSE, "car"),
        SeedCategory(22, "Deporte", CategoryKind.EXPENSE, "dumbbell"),
        SeedCategory(23, "Cultura", CategoryKind.EXPENSE, "theater"),
        SeedCategory(24, "Telefonía", CategoryKind.EXPENSE, "cellphone"),
        SeedCategory(25, "Hogar", CategoryKind.EXPENSE, "lamp"),
        SeedCategory(26, "Otros gastos", CategoryKind.EXPENSE, "dots-horizontal"),
    )

    val INVESTMENT_CATEGORIES: List<SeedCategory> = listOf(
        SeedCategory(27, "Fondos indexados", CategoryKind.INVESTMENT, "chart-line"),
        SeedCategory(28, "Acciones", CategoryKind.INVESTMENT, "trending-up"),
        SeedCategory(29, "Criptomonedas", CategoryKind.INVESTMENT, "chart-pie"),
        SeedCategory(30, "Inmobiliario", CategoryKind.INVESTMENT, "key-variant"),
        SeedCategory(31, "Plan de pensiones", CategoryKind.INVESTMENT, "piggy-bank"),
        SeedCategory(32, "Otras inversiones", CategoryKind.INVESTMENT, "dots-horizontal"),
    )

    val ALL_CATEGORIES: List<SeedCategory> = BASE_CATEGORIES + INVESTMENT_CATEGORIES

    fun insertSqlStatements(): List<String> =
        ALL_CATEGORIES.map { category ->
            val escapedName = category.name.replace("'", "''")
            "INSERT OR IGNORE INTO categories (id, name, kind, icon) VALUES " +
                "(${category.id}, '$escapedName', '${category.kind.dbValue}', '${category.icon}');"
        }

    fun seedWithQueries(database: OpenMoneyDatabase) {
        ALL_CATEGORIES.forEach { category ->
            database.categoryQueries.insertOrIgnoreWithId(
                id = category.id,
                name = category.name,
                kind = category.kind.dbValue,
                icon = category.icon,
            )
        }
    }

    fun resetSequences(driver: SqlDriver) {
        driver.execute(
            identifier = null,
            sql = "DELETE FROM sqlite_sequence WHERE name IN ('accounts', 'categories', 'transactions', 'recurring_rules', 'exchange_rates', 'budgets', 'savings_goals')",
            parameters = 0,
        )
    }
}
