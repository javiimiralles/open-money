package com.javiimiralles.openmoney.data.db

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

const val DATABASE_NAME = "open-money.db"
const val BACKUP_SCHEMA_VERSION = 12L

data class DatabaseHolder(
    val driver: SqlDriver,
    val database: OpenMoneyDatabase,
)

object DatabaseFactory {
    fun createAndroidDatabase(context: Context): DatabaseHolder {
        val driver = AndroidSqliteDriver(
            schema = OpenMoneyDatabase.Schema,
            context = context,
            name = DATABASE_NAME,
            callback = object : AndroidSqliteDriver.Callback(OpenMoneyDatabase.Schema) {
                override fun onConfigure(db: SupportSQLiteDatabase) {
                    super.onConfigure(db)
                    db.setForeignKeyConstraintsEnabled(true)
                }

                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    db.setForeignKeyConstraintsEnabled(true)
                }

                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    SeedCategories.insertSqlStatements().forEach(db::execSQL)
                }
            },
        )
        return DatabaseHolder(
            driver = driver,
            database = OpenMoneyDatabase(driver),
        )
    }
}
