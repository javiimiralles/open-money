package com.javiimiralles.openmoney.data.repository

import com.javiimiralles.openmoney.data.db.OpenMoneyDatabase

class SettingsRepository(database: OpenMoneyDatabase) {
    private val queries = database.settingQueries

    fun get(key: String): String? = queries.getByKey(key).executeAsOneOrNull()

    fun put(key: String, value: String) {
        queries.upsert(key, value)
    }

    fun delete(key: String) {
        queries.deleteByKey(key)
    }
}
