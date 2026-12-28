package com.javiimiralles.openmoney

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.javiimiralles.openmoney.data.db.DatabaseHolder
import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase
import com.javiimiralles.openmoney.data.db.SeedCategories
import java.util.Properties

fun createTestDatabase(): DatabaseHolder {
    val properties = Properties().apply {
        put("foreign_keys", "true")
    }
    val driver = JdbcSqliteDriver(
        url = JdbcSqliteDriver.IN_MEMORY,
        properties = properties,
    )
    OpenMoneyDatabase.Schema.create(driver)
    val database = OpenMoneyDatabase(driver)
    SeedCategories.seedWithQueries(database)
    return DatabaseHolder(driver = driver, database = database)
}
