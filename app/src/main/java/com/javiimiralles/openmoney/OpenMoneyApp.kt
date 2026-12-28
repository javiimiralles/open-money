package com.javiimiralles.openmoney

import android.app.Application
import com.javiimiralles.openmoney.data.db.DatabaseFactory
import com.javiimiralles.openmoney.data.db.DatabaseHolder
import com.javiimiralles.openmoney.data.repository.AccountsRepository
import com.javiimiralles.openmoney.data.repository.BackupRepository
import com.javiimiralles.openmoney.data.repository.BudgetsRepository
import com.javiimiralles.openmoney.data.repository.CategoriesRepository
import com.javiimiralles.openmoney.data.repository.DevSeedRepository
import com.javiimiralles.openmoney.data.repository.ExchangeRatesRepository
import com.javiimiralles.openmoney.data.repository.RecurringRulesRepository
import com.javiimiralles.openmoney.data.repository.SavingsGoalsRepository
import com.javiimiralles.openmoney.data.repository.SettingsRepository
import com.javiimiralles.openmoney.data.repository.TransactionsRepository
import com.javiimiralles.openmoney.domain.RecurringEngine
import com.javiimiralles.openmoney.ui.navigation.TransactionFilterPresetBus

class AppContainer(application: Application) {
    private val holder: DatabaseHolder = DatabaseFactory.createAndroidDatabase(application)
    val database = holder.database

    val accountsRepository = AccountsRepository(database)
    val categoriesRepository = CategoriesRepository(database)
    val transactionsRepository = TransactionsRepository(database)
    val recurringRulesRepository = RecurringRulesRepository(database)
    val exchangeRatesRepository = ExchangeRatesRepository(database)
    val settingsRepository = SettingsRepository(database)
    val budgetsRepository = BudgetsRepository(database)
    val savingsGoalsRepository = SavingsGoalsRepository(database)
    val backupRepository = BackupRepository(database)
    val devSeedRepository = DevSeedRepository(holder.driver, database)
    val transactionFilterPresetBus = TransactionFilterPresetBus()

    val recurringEngine = RecurringEngine(
        database = database,
        recurringRulesRepository = recurringRulesRepository,
        transactionsRepository = transactionsRepository,
        settingsRepository = settingsRepository,
    )
}

class OpenMoneyApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
