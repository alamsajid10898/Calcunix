package com.alamsajid.calcunix.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
    val timestamp: Long,
)

private val Context.historyDataStore by preferencesDataStore(name = "calcunix_history")

class HistoryRepository(context: Context) {

    private val dataStore = context.applicationContext.historyDataStore

    val history: Flow<List<HistoryEntry>> = dataStore.data.map { prefs ->
        parse(prefs[KEY_HISTORY] ?: "[]")
    }

    suspend fun add(entry: HistoryEntry) {
        dataStore.edit { prefs ->
            val current = parse(prefs[KEY_HISTORY] ?: "[]")
            val updated = (listOf(entry) + current).take(MAX_ENTRIES)
            prefs[KEY_HISTORY] = serialize(updated)
        }
    }

    suspend fun remove(id: Long) {
        dataStore.edit { prefs ->
            val current = parse(prefs[KEY_HISTORY] ?: "[]")
            prefs[KEY_HISTORY] = serialize(current.filterNot { it.id == id })
        }
    }

    suspend fun clear() {
        dataStore.edit { it[KEY_HISTORY] = "[]" }
    }

    private fun parse(json: String): List<HistoryEntry> {
        return try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        HistoryEntry(
                            id = obj.optLong("id"),
                            expression = obj.optString("expression"),
                            result = obj.optString("result"),
                            timestamp = obj.optLong("timestamp"),
                        )
                    )
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun serialize(entries: List<HistoryEntry>): String {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("expression", entry.expression)
                    put("result", entry.result)
                    put("timestamp", entry.timestamp)
                }
            )
        }
        return array.toString()
    }

    private companion object {
        val KEY_HISTORY = stringPreferencesKey("history_json")
        const val MAX_ENTRIES = 100
    }
}
