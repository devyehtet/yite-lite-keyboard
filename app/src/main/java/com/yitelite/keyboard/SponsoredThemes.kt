package com.yitelite.keyboard

import android.content.Context
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ThemeColors(val bgTop: Int, val bgBottom: Int, val key: Int, val keyText: Int, val accent: Int) {
    fun toJson(): JSONObject = JSONObject()
        .put("bg_top", hex(bgTop)).put("bg_bottom", hex(bgBottom)).put("key", hex(key))
        .put("key_text", hex(keyText)).put("accent", hex(accent))

    companion object {
        fun from(o: JSONObject?): ThemeColors? {
            if (o == null) return null
            return try {
                ThemeColors(
                    Color.parseColor(o.getString("bg_top")), Color.parseColor(o.getString("bg_bottom")),
                    Color.parseColor(o.getString("key")), Color.parseColor(o.getString("key_text")),
                    Color.parseColor(o.getString("accent")),
                )
            } catch (_: Exception) { null }
        }

        private fun hex(c: Int) = String.format("#%06X", c and 0xFFFFFF)
    }
}

/** A brand's keyboard theme from the ad server. The chosen one is saved so it keeps working offline. */
object SponsoredThemes {
    const val PREFIX = "ad_"
    private const val KEY = "sponsored_theme"
    private const val SEEN_DAY = "sponsored_theme_seen"

    fun theme(ad: HouseAd): FlowerTheme? = ad.theme?.let { build(PREFIX + ad.id, ad.title, it) }

    fun build(id: String, name: String, c: ThemeColors): FlowerTheme {
        val dark = ColorUtils.calculateLuminance(c.accent) > 0.55
        return FlowerTheme(
            id, "⭐ $name", c.bgTop, c.bgBottom, FlowerStyle.NONE,
            listOf(Color.WHITE), Color.WHITE, Color.WHITE,
            c.key, ColorUtils.blendARGB(c.key, c.bgBottom, 0.35f), c.keyText,
            c.accent, if (dark) 0xFF1B1B1B.toInt() else Color.WHITE, 0x26000000,
        )
    }

    fun choose(context: Context, ad: HouseAd) {
        val colors = ad.theme ?: return
        val saved = JSONObject().put("id", ad.id).put("name", ad.title).put("colors", colors.toJson())
        Prefs(context).sp.edit().putString(KEY, saved.toString()).apply()
        Prefs(context).themeId = PREFIX + ad.id
    }

    fun saved(context: Context, id: String): FlowerTheme? {
        val raw = Prefs(context).sp.getString(KEY, null) ?: return null
        return try {
            val o = JSONObject(raw)
            if (PREFIX + o.getInt("id") != id) return null
            ThemeColors.from(o.getJSONObject("colors"))?.let { build(id, o.getString("name"), it) }
        } catch (_: Exception) { null }
    }

    /** Counts one view a day while someone types with a sponsored theme that is still running. */
    fun reportUse(context: Context, themeId: String) {
        if (!themeId.startsWith(PREFIX)) return
        val ad = AdServer.themes().firstOrNull { PREFIX + it.id == themeId } ?: return
        val sp = Prefs(context).sp
        val today = AdCaps.today()
        if (sp.getString(SEEN_DAY, null) == "$themeId@$today") return
        sp.edit().putString(SEEN_DAY, "$themeId@$today").apply()
        AdServer.report(context, ad, "impression")
    }
}

/** Per-phone daily view counts, used for each ad's "times a day per person" limit. Never leaves the phone. */
object AdCaps {
    private const val FILE = "ad_caps"

    fun today(): String = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())

    private fun sp(context: Context) = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    private fun fresh(context: Context) = sp(context).also {
        if (it.getString("day", null) != today()) it.edit().clear().putString("day", today()).apply()
    }

    fun allowed(context: Context, ad: HouseAd): Boolean {
        val cap = ad.dailyCap ?: return true
        return fresh(context).getInt("n_${ad.id}", 0) < cap
    }

    fun add(context: Context, ad: HouseAd) {
        if (ad.dailyCap == null) return
        val sp = fresh(context)
        sp.edit().putInt("n_${ad.id}", sp.getInt("n_${ad.id}", 0) + 1).apply()
    }
}
