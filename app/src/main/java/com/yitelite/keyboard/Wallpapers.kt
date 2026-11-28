package com.yitelite.keyboard

import android.graphics.Canvas
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class Category(val label: String, val labelMy: String) {
    FESTIVAL("Festivals", "ပွဲတော်များ"),
    MYANMAR("Myanmar City", "မြန်မာမြို့များ"),
    FLOWER("Flower", "ပန်း"),
}

class Wallpaper(
    val id: String,
    val category: Category,
    val name: String,
    val nameMy: String,
    val textColor: Int,
    val draw: (Canvas, Float, Float) -> Unit,
)

object Wallpapers {
    private fun flower(t: FlowerTheme) = Wallpaper(
        "flower_${t.id}", Category.FLOWER, t.name, "ပန်း", t.keyText,
    ) { c, w, h -> FlowerPainter.paintField(c, t, w.toInt(), h.toInt(), w / 360f * 1.5f) }

    private fun padaukSky(c: Canvas, w: Float, h: Float) {
        val p = android.graphics.Paint()
        p.shader = android.graphics.LinearGradient(0f, 0f, 0f, h, ScenePainter.col("#FFF3C4"), ScenePainter.col("#7FD3F7"), android.graphics.Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p)
        val u = w / 360f
        val r = Lcg(5)
        var y = -20 * u
        while (y < h + 60 * u) {
            var x = -20 * u
            while (x < w + 60 * u) {
                if (r.next() < .7f) ThingyanPainter.padauk(c, x + r.next() * 50 * u, y + r.next() * 50 * u, (22 + r.next() * 22) * u, (x + y).toInt())
                x += 95 * u
            }
            y += 85 * u
        }
        repeat(30) { ThingyanPainter.drop(c, r.next() * w, r.next() * h, (2 + r.next() * 4) * u, android.graphics.Color.argb(200, 255, 255, 255)) }
    }

    val all: List<Wallpaper> = listOf(
        Wallpaper("thingyan", Category.FESTIVAL, "Thingyan Splash", "သင်္ကြန်", ScenePainter.col("#0D47A1"), ThingyanPainter::scene),
        Wallpaper("tazaungdaing", Category.FESTIVAL, "Tazaungdaing", "တန်ဆောင်တိုင်", ScenePainter.col("#FFE7C2"), FestivalPainter::tazaungdaing),
        Wallpaper("thadingyut", Category.FESTIVAL, "Thadingyut", "သီတင်းကျွတ်", ScenePainter.col("#FFF3D6"), FestivalPainter::thadingyut),
        Wallpaper("kason", Category.FESTIVAL, "Kason", "ကဆုန်", ScenePainter.col("#5D4037"), FestivalPainter::kason),
        Wallpaper("waso", Category.FESTIVAL, "Waso", "ဝါဆို", ScenePainter.col("#1F3A2B"), FestivalPainter::waso),
        Wallpaper("htamane", Category.FESTIVAL, "Htamane", "ထမနဲ", ScenePainter.col("#FFE0B2"), FestivalPainter::htamane),
        Wallpaper("padauk", Category.FESTIVAL, "Padauk", "ပိတောက်", ScenePainter.col("#5D3A00")) { c, w, h -> padaukSky(c, w, h) },
        Wallpaper("yangon", Category.MYANMAR, "Shwedagon", "ရွှေတိဂုံ", ScenePainter.col("#FFF4D6"), ScenePainter::shwedagon),
        Wallpaper("bagan", Category.MYANMAR, "Bagan", "ပုဂံ", ScenePainter.col("#5A2E1E"), ScenePainter::bagan),
        Wallpaper("mandalay", Category.MYANMAR, "Mandalay", "မန္တလေး", ScenePainter.col("#FFE7C2"), ScenePainter::mandalay),
        Wallpaper("inle", Category.MYANMAR, "Inle Lake", "အင်းလေး", ScenePainter.col("#14425A"), ScenePainter::inle),
        Wallpaper("goldenrock", Category.MYANMAR, "Golden Rock", "ကျိုက်ထီးရိုး", ScenePainter.col("#FFF1F6"), ScenePainter::goldenRock),
        Wallpaper("yangon_night", Category.MYANMAR, "Yangon Night", "ရန်ကုန်", ScenePainter.col("#FFE9B0"), ScenePainter::yangonNight),
    ) + Themes.all.map { flower(it) }

    fun byCategory(c: Category) = all.filter { it.category == c }
    fun byId(id: String) = all.firstOrNull { it.id == id } ?: all.first()
}

object ClockText {
    private val myDays = arrayOf("တနင်္ဂနွေ", "တနင်္လာ", "အင်္ဂါ", "ဗုဒ္ဓဟူး", "ကြာသပတေး", "သောကြာ", "စနေ")
    private val myMonths = arrayOf(
        "ဇန်နဝါရီ", "ဖေဖော်ဝါရီ", "မတ်", "ဧပြီ", "မေ", "ဇွန်",
        "ဇူလိုင်", "ဩဂုတ်", "စက်တင်ဘာ", "အောက်တိုဘာ", "နိုဝင်ဘာ", "ဒီဇင်ဘာ",
    )

    fun myanmarDigits(s: String) = buildString {
        for (ch in s) append(if (ch in '0'..'9') '၀' + (ch - '0') else ch)
    }

    fun date(myanmar: Boolean): String {
        val cal = Calendar.getInstance()
        if (!myanmar) return SimpleDateFormat("EEEE, MMMM d", Locale.ENGLISH).format(cal.time)
        val day = myanmarDigits(cal.get(Calendar.DAY_OF_MONTH).toString())
        return "${myDays[cal.get(Calendar.DAY_OF_WEEK) - 1]}၊ ${myMonths[cal.get(Calendar.MONTH)]} $day"
    }

    fun time(myanmar: Boolean): String {
        val t = SimpleDateFormat("h:mm", Locale.ENGLISH).format(Calendar.getInstance().time)
        return if (myanmar) myanmarDigits(t) else t
    }
}
