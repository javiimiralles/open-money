package com.javiimiralles.openmoney.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase
import com.javiimiralles.openmoney.data.model.AppearanceMode
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(
    database: OpenMoneyDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val queries = database.settingQueries

    fun get(key: String): String? = queries.getByKey(key).executeAsOneOrNull()

    fun observe(key: String): Flow<String?> =
        queries.getByKey(key).asFlow().mapToOneOrNull(ioDispatcher)

    fun put(key: String, value: String) {
        queries.upsert(key, value)
    }

    fun delete(key: String) {
        queries.deleteByKey(key)
    }

    fun getAppearanceMode(): AppearanceMode = AppearanceMode.fromDb(get(KEY_APPEARANCE_MODE))

    fun observeAppearanceMode(): Flow<AppearanceMode> =
        observe(KEY_APPEARANCE_MODE).map(AppearanceMode::fromDb)

    fun setAppearanceMode(mode: AppearanceMode) {
        put(KEY_APPEARANCE_MODE, mode.dbValue)
    }

    fun getBalancesHidden(): Boolean = get(KEY_BALANCES_HIDDEN) == "1"

    fun observeBalancesHidden(): Flow<Boolean> =
        observe(KEY_BALANCES_HIDDEN).map { it == "1" }

    fun setBalancesHidden(hidden: Boolean) {
        put(KEY_BALANCES_HIDDEN, if (hidden) "1" else "0")
    }

    companion object {
        const val KEY_APPEARANCE_MODE = "appearance_mode"
        const val KEY_BALANCES_HIDDEN = "balances_hidden"
    }
}
