package com.countlife.android.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class CalculationEntry(
    val id: Long,
    val tool: String,
    val expression: String,
    val result: String,
    val timestamp: Long,
    val saved: Boolean
)

object CalculationStore {
    private const val PREFS = "countlife_local_data"
    private const val HISTORY = "calculation_history"
    private const val FAVORITES = "favorite_tools"
    private const val MAX_HISTORY = 300

    @Synchronized
    fun record(context: Context, tool: String, expression: String, result: String) {
        if (result.isBlank() || result == "—" || result == "Invalid input") return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val items = readEntries(prefs.getString(HISTORY, null))
        val latest = items.firstOrNull()
        if (latest?.tool == tool && latest.expression == expression && latest.result == result) return
        items.add(0, CalculationEntry(System.currentTimeMillis(), tool, expression, result, System.currentTimeMillis(), false))
        writeEntries(prefs, items.take(MAX_HISTORY))
    }

    fun history(context: Context): List<CalculationEntry> =
        readEntries(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(HISTORY, null))

    @Synchronized
    fun setSaved(context: Context, id: Long, saved: Boolean) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val items = readEntries(prefs.getString(HISTORY, null)).map {
            if (it.id == id) it.copy(saved = saved) else it
        }
        writeEntries(prefs, items)
    }

    @Synchronized
    fun delete(context: Context, id: Long) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        writeEntries(prefs, readEntries(prefs.getString(HISTORY, null)).filterNot { it.id == id })
    }

    @Synchronized
    fun clearHistory(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        writeEntries(prefs, readEntries(prefs.getString(HISTORY, null)).filter { it.saved })
    }

    fun favorites(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(FAVORITES, emptySet())?.toSet() ?: emptySet()

    @Synchronized
    fun setFavorite(context: Context, tool: String, favorite: Boolean) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val values = favorites(context).toMutableSet()
        if (favorite) values.add(tool) else values.remove(tool)
        prefs.edit().putStringSet(FAVORITES, values).apply()
    }

    private fun readEntries(raw: String?): MutableList<CalculationEntry> {
        val array = runCatching { JSONArray(raw ?: "[]") }.getOrElse { JSONArray() }
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                add(CalculationEntry(
                    item.optLong("id"),
                    item.optString("tool"),
                    item.optString("expression"),
                    item.optString("result"),
                    item.optLong("timestamp"),
                    item.optBoolean("saved")
                ))
            }
        }.toMutableList()
    }

    private fun writeEntries(prefs: android.content.SharedPreferences, entries: List<CalculationEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(JSONObject().apply {
                put("id", entry.id)
                put("tool", entry.tool)
                put("expression", entry.expression)
                put("result", entry.result)
                put("timestamp", entry.timestamp)
                put("saved", entry.saved)
            })
        }
        prefs.edit().putString(HISTORY, array.toString()).apply()
    }
}
