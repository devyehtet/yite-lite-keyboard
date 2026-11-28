package com.yitelite.keyboard

import android.content.Context
import android.graphics.Typeface
import android.graphics.fonts.Font
import android.graphics.fonts.FontFamily
import android.os.Build
import androidx.annotation.RequiresApi

object KeyFonts {
    class Face(val path: String, val weight: Int = 0)

    class Style(
        val id: String,
        val nameMy: String,
        val nameEn: String,
        val latin: Face?,
        val myanmar: Face?,
    )

    private val padauk = Face("padauk_regular.ttf")
    private val padaukBold = Face("padauk_bold.ttf")
    private fun notoSans(w: Int) = Face("noto_sans_myanmar_var.ttf", w)
    private val notoSerif = Face("noto_serif_myanmar_regular.ttf")
    private val notoSerifSemi = Face("noto_serif_myanmar_semibold.ttf")

    val all = listOf(
        Style("system", "မူရင်း", "Default", null, null),
        Style("padauk", "ပိတောက်", "Padauk", padauk, padauk),
        Style("bold", "ထူထူ", "Bold", padaukBold, padaukBold),
        Style("cute", "ချစ်စရာ", "Cute", Face("fredoka_var.ttf", 500), notoSans(500)),
        Style("thin", "ပါးပါး", "Thin", Face("comfortaa_var.ttf", 400), notoSans(300)),
        Style("classic", "ဂန္ထဝင်", "Classic", Face("playfair_var.ttf", 500), notoSerif),
        Style("script", "လက်ရေး", "Script", Face("pacifico_regular.ttf"), notoSerifSemi),
        Style("heavy", "အထူကြီး", "Heavy", Face("fredoka_var.ttf", 700), notoSans(900)),
        display("khyay", "ကြယ်", "Khyay"),
        display("tagu", "တန်ခူး", "Tagu"),
        display("gantgaw", "ကံ့ကော်", "Gantgaw"),
        display("phetsot", "ခေါင်းစီး", "Headline"),
        display("pauklay", "သန့်သန့်", "Clean"),
        display("sabae", "စံပယ်", "Sabae"),
        display("phiksel", "ပစ်ဆယ်", "Pixel"),
        Style("ponenyet", "ပုံနှိပ်", "Print", Face("fredoka_var.ttf", 700), Face("myanmar_ponenyet.ttf")),
    )

    private fun display(id: String, my: String, en: String): Style {
        val face = Face("myanmar_$id.ttf")
        return Style(id, my, en, face, face)
    }

    val scales = listOf(0.88f, 1f, 1.14f)

    fun byId(id: String?): Style = all.firstOrNull { it.id == id } ?: all.first()

    private val cache = HashMap<String, Typeface>()

    fun typeface(context: Context, id: String?): Typeface {
        val style = byId(id)
        synchronized(cache) {
            return cache.getOrPut(style.id) { build(context.applicationContext, style) }
        }
    }

    private fun build(context: Context, s: Style): Typeface {
        val latin = s.latin ?: return Typeface.DEFAULT
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val builder = Typeface.CustomFallbackBuilder(family(context, latin))
                val my = s.myanmar
                if (my != null && (my.path != latin.path || my.weight != latin.weight)) {
                    builder.addCustomFallback(family(context, my))
                }
                builder.setSystemFallback("sans-serif").build()
            } else {
                val f = s.myanmar ?: latin
                Typeface.Builder(context.assets, "fonts/${f.path}").apply {
                    if (f.weight > 0) setFontVariationSettings("'wght' ${f.weight}")
                }.build() ?: Typeface.DEFAULT
            }
        } catch (e: Exception) {
            Typeface.DEFAULT
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun family(context: Context, f: Face): FontFamily {
        val font = Font.Builder(context.assets, "fonts/${f.path}").apply {
            if (f.weight > 0) {
                setFontVariationSettings("'wght' ${f.weight}")
                setWeight(f.weight)
            }
        }.build()
        return FontFamily.Builder(font).build()
    }
}
