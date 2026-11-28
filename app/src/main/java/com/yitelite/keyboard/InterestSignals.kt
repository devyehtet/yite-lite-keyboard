package com.yitelite.keyboard

import android.content.Context
import org.json.JSONObject
import kotlin.math.pow

object InterestSignals {
    enum class Feature(val points: Map<String, Float>) {
        ABROAD_OPEN(mapOf("remittance" to 2f, "jobs" to 1f, "travel" to 1f)),
        ABROAD_MONEY(mapOf("remittance" to 3f)),
        ABROAD_PHRASE(mapOf("jobs" to 1f, "travel" to 1f)),
        FILTER_OPEN(mapOf("beauty" to 2f, "fashion" to 1f)),
        FILTER_THANAKA(mapOf("beauty" to 2f)),
        FILTER_VIDEO(mapOf("music" to 1f, "fashion" to 1f)),
        FESTIVAL(mapOf("travel" to 1f, "food" to 1f)),
        CITY_THEME(mapOf("travel" to 2f)),
        FANCY_TEXT(mapOf("fashion" to 1f, "music" to 1f)),
        KEY_FONT(mapOf("fashion" to 1f)),
        WALLPAPER(mapOf("shopping" to 1f)),
    }

    private const val PREFS = "yitelite_interest_signals"
    private const val KEY = "scores"
    private const val HALF_LIFE_MS = 14 * 24 * 3_600_000.0
    private const val MIN_SCORE = 2f
    private const val TOP = 3

    fun record(context: Context, feature: Feature) {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val scores = decayed(sp.getString(KEY, null), now).toMutableMap()
        feature.points.forEach { (id, p) -> scores[id] = (scores[id] ?: 0f) + p }
        val json = JSONObject().put("at", now)
        scores.forEach { (id, v) -> if (v >= 0.05f) json.put(id, v.toDouble()) }
        sp.edit().putString(KEY, json.toString()).apply()
    }

    fun inferred(context: Context): List<String> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        return decayed(raw, System.currentTimeMillis())
            .filter { it.value >= MIN_SCORE }
            .entries.sortedByDescending { it.value }
            .take(TOP)
            .map { it.key }
    }

    fun reset(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    private fun decayed(raw: String?, now: Long): Map<String, Float> {
        if (raw == null) return emptyMap()
        return try {
            val o = JSONObject(raw)
            val factor = 0.5.pow((now - o.optLong("at", now)).coerceAtLeast(0) / HALF_LIFE_MS).toFloat()
            o.keys().asSequence().filter { it != "at" }.associateWith { (o.getDouble(it) * factor).toFloat() }
        } catch (_: Exception) {
            emptyMap()
        }
    }
}
