package com.medicare.app.data.db

import com.medicare.app.model.WeekdayCode
import org.json.JSONArray

object MediMitraTypeConverters {
    fun encodeStringList(values: List<String>): String {
        val arr = JSONArray()
        values.forEach { arr.put(it) }
        return arr.toString()
    }

    fun decodeStringList(json: String): List<String> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { index -> arr.optString(index, "") }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    fun encodeWeekdays(values: List<WeekdayCode>): String =
        encodeStringList(values.map { it.name })

    fun decodeWeekdays(json: String): List<WeekdayCode> =
        decodeStringList(json).mapNotNull { code ->
            WeekdayCode.entries.firstOrNull { it.name == code }
        }
}
