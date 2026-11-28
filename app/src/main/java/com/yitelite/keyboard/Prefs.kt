package com.yitelite.keyboard

import android.content.Context
import android.content.SharedPreferences

class Prefs(context: Context) {
    val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("yitelite_prefs", Context.MODE_PRIVATE)

    var themeId: String
        get() = sp.getString("theme", Themes.all.first().id) ?: Themes.all.first().id
        set(v) = sp.edit().putString("theme", v).apply()

    var language: String
        get() = sp.getString("language", LANG_EN) ?: LANG_EN
        set(v) = sp.edit().putString("language", v).apply()

    var languages: List<String>
        get() {
            val set = sp.getStringSet("languages", null) ?: setOf(LANG_EN, LANG_MY)
            return ALL_LANGUAGES.filter { it in set }.ifEmpty { listOf(LANG_EN) }
        }
        set(v) = sp.edit().putStringSet("languages", v.toSet()).apply()

    var sound: Boolean
        get() = sp.getBoolean("sound", false)
        set(v) = sp.edit().putBoolean("sound", v).apply()

    var vibrate: Boolean
        get() = sp.getBoolean("vibrate", true)
        set(v) = sp.edit().putBoolean("vibrate", v).apply()

    var numberRow: Boolean
        get() = sp.getBoolean("number_row", false)
        set(v) = sp.edit().putBoolean("number_row", v).apply()

    var burmeseVisualOrder: Boolean
        get() = sp.getBoolean("burmese_visual", true)
        set(v) = sp.edit().putBoolean("burmese_visual", v).apply()

    var photoVersion: Int
        get() = sp.getInt("photo_version", 0)
        set(v) = sp.edit().putInt("photo_version", v).apply()

    var abroadCountry: String?
        get() = sp.getString("abroad_country", null)
        set(v) = sp.edit().putString("abroad_country", v).apply()

    var showMyanmarTime: Boolean
        get() = sp.getBoolean("mm_time", true)
        set(v) = sp.edit().putBoolean("mm_time", v).apply()

    var fontId: String
        get() = sp.getString("key_font", "system") ?: "system"
        set(v) = sp.edit().putString("key_font", v).apply()

    var fontSize: Int
        get() = sp.getInt("key_font_size", 1).coerceIn(0, KeyFonts.scales.lastIndex)
        set(v) = sp.edit().putInt("key_font_size", v).apply()

    var fancyStyle: String?
        get() = sp.getString("fancy_style", null)
        set(v) = sp.edit().putString("fancy_style", v).apply()

    var adPersonalized: Boolean
        get() = sp.getBoolean("ad_personalized", true)
        set(v) = sp.edit().putBoolean("ad_personalized", v).apply()

    var adGender: String?
        get() = sp.getString("ad_gender", null)
        set(v) = sp.edit().putString("ad_gender", v).apply()

    var adAge: String?
        get() = sp.getString("ad_age", null)
        set(v) = sp.edit().putString("ad_age", v).apply()

    var adInterests: Set<String>
        get() = sp.getStringSet("ad_interests", emptySet())?.toSet() ?: emptySet()
        set(v) = sp.edit().putStringSet("ad_interests", v).apply()

    fun rate(currency: String): Double = sp.getFloat("rate_$currency", 0f).toDouble()
    fun setRate(currency: String, v: Double) = sp.edit().putFloat("rate_$currency", v.toFloat()).apply()

    companion object {
        const val LANG_EN = "en"
        const val LANG_MY = "my"
        val ALL_LANGUAGES = listOf(LANG_EN, LANG_MY)
    }
}
