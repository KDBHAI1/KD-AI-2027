package com.kdai.assistant.core

import android.content.Context
import org.json.JSONArray

/** Local notes. They never leave the phone. */
class Notes(ctx: Context) {
    private val p = ctx.getSharedPreferences("kdai_notes", Context.MODE_PRIVATE)

    fun all(): List<String> {
        val a = try { JSONArray(p.getString("n", "[]")) } catch (e: Exception) { JSONArray() }
        return (0 until a.length()).map { a.getString(it) }
    }

    fun add(text: String) {
        val a = JSONArray(all())
        a.put(text)
        p.edit().putString("n", a.toString()).apply()
    }

    fun clear() { p.edit().remove("n").apply() }
}
