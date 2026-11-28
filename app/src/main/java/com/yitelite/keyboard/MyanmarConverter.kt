package com.yitelite.keyboard

import android.content.Context
import com.google.myanmartools.ZawgyiDetector
import org.json.JSONObject
import java.util.regex.Pattern

object MyanmarConverter {
    enum class Encoding { ZAWGYI, UNICODE, NONE }

    private class Rule(val from: Pattern, val to: String)

    private var zg2uni: List<Rule> = emptyList()
    private var uni2zg: List<Rule> = emptyList()
    private val detector by lazy { ZawgyiDetector() }
    @Volatile private var loaded = false

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val json = context.applicationContext.assets.open("rabbit_rules.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(json)
            fun read(key: String): List<Rule> {
                val arr = root.getJSONArray(key)
                return (0 until arr.length()).map {
                    val o = arr.getJSONObject(it)
                    Rule(Pattern.compile(o.getString("from")), o.getString("to"))
                }
            }
            zg2uni = read("zg2uni")
            uni2zg = read("uni2zg")
            loaded = true
        }
    }

    private fun apply(rules: List<Rule>, text: String): String {
        var s = text
        for (r in rules) s = r.from.matcher(s).replaceAll(r.to)
        return s
    }

    fun hasMyanmar(text: CharSequence) = text.any { it in 'က'..'႟' || it in 'ꩠ'..'ꩿ' }

    fun zawgyiProbability(text: String): Double {
        if (!hasMyanmar(text)) return 0.0
        val p = detector.getZawgyiProbability(text)
        return if (p.isNaN() || p.isInfinite()) 0.0 else p
    }

    fun detect(text: String): Encoding = when {
        !hasMyanmar(text) -> Encoding.NONE
        zawgyiProbability(text) > 0.95 -> Encoding.ZAWGYI
        else -> Encoding.UNICODE
    }

    fun toUnicode(context: Context, text: String): String { init(context); return apply(zg2uni, text) }

    fun toZawgyi(context: Context, text: String): String { init(context); return apply(uni2zg, text) }

    fun fixToUnicode(context: Context, text: String): String =
        if (detect(text) == Encoding.ZAWGYI) toUnicode(context, text) else text

    fun toggle(context: Context, text: String): Pair<String, Encoding> = when (detect(text)) {
        Encoding.ZAWGYI -> toUnicode(context, text) to Encoding.UNICODE
        Encoding.UNICODE -> toZawgyi(context, text) to Encoding.ZAWGYI
        Encoding.NONE -> text to Encoding.NONE
    }
}
