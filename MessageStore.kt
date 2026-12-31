package com.smartwa.assistant

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class WaMessage(
    val id: Long,
    val sender: String,
    val text: String,
    val receivedAt: Long,
    val replied: Boolean = false
)

object MessageStore {
    private const val PREFS = "smart_wa_messages"
    private const val KEY = "items"

    fun all(context: Context): List<WaMessage> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, "[]") ?: "[]"
        val arr = JSONArray(raw)
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            WaMessage(o.getLong("id"), o.getString("sender"), o.getString("text"),
                o.getLong("receivedAt"), o.optBoolean("replied", false))
        }.sortedByDescending { it.receivedAt }
    }

    @Synchronized fun add(context: Context, sender: String, text: String) {
        if (text.isBlank()) return
        val existing = all(context).toMutableList()
        existing.add(WaMessage(System.currentTimeMillis(), sender, text, System.currentTimeMillis()))
        save(context, existing.take(200))
    }

    fun markReplied(context: Context, id: Long) {
        save(context, all(context).map { if (it.id == id) it.copy(replied = true) else it })
    }

    private fun save(context: Context, messages: List<WaMessage>) {
        val arr = JSONArray()
        messages.forEach {
            arr.put(JSONObject().put("id", it.id).put("sender", it.sender)
                .put("text", it.text).put("receivedAt", it.receivedAt)
                .put("replied", it.replied))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY, arr.toString()).apply()
    }
}
