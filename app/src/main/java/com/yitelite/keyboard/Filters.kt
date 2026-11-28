package com.yitelite.keyboard

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

object Looks {
    class Look(val id: String, val name: String, val matrix: ColorMatrix?) {
        val filter = matrix?.let { ColorMatrixColorFilter(it) }
    }

    private fun sat(s: Float) = ColorMatrix().apply { setSaturation(s) }
    private fun scale(r: Float, g: Float, b: Float) = ColorMatrix().apply { setScale(r, g, b, 1f) }
    private fun offset(r: Float, g: Float, b: Float) = ColorMatrix(floatArrayOf(1f, 0f, 0f, 0f, r, 0f, 1f, 0f, 0f, g, 0f, 0f, 1f, 0f, b, 0f, 0f, 0f, 1f, 0f))
    private fun contrast(k: Float): ColorMatrix {
        val o = 128f * (1f - k)
        return ColorMatrix(floatArrayOf(k, 0f, 0f, 0f, o, 0f, k, 0f, 0f, o, 0f, 0f, k, 0f, o, 0f, 0f, 0f, 1f, 0f))
    }
    private fun chain(vararg ms: ColorMatrix) = ColorMatrix().apply { ms.forEach { postConcat(it) } }

    val all = listOf(
        Look("none", "မူရင်း", null),
        Look("fresh", "ရေကြည်", chain(sat(1.2f), contrast(1.05f), scale(.95f, 1.04f, 1.15f), offset(-4f, 6f, 16f))),
        Look("gold", "ပုဂံရွှေ", chain(sat(1.1f), scale(1.12f, 1f, .82f), offset(10f, 4f, -6f))),
        Look("padauk", "ပိတောက်", chain(sat(1.25f), scale(1.08f, 1.06f, .8f), offset(6f, 8f, -10f))),
        Look("film", "ရုပ်ရှင်ဟောင်း", chain(sat(.6f), contrast(.85f), scale(1.08f, 1f, .88f), offset(18f, 12f, 6f))),
        Look("night", "ညမီး", chain(sat(1.1f), contrast(1.2f), scale(.85f, .95f, 1.2f), offset(-10f, -4f, 14f))),
        Look("bw", "အဖြူအမဲ", chain(sat(0f), contrast(1.15f))),
    )
}

class FaceAnchor(var lx: Float, var ly: Float, var rx: Float, var ry: Float, var scale: Float = 1f) {
    val cx get() = (lx + rx) / 2f
    val cy get() = (ly + ry) / 2f
    fun moveBy(dx: Float, dy: Float) { lx += dx; rx += dx; ly += dy; ry += dy }
}

object FaceStickers {
    class Sticker(val id: String, val name: String)

    val all = listOf(
        Sticker("thanaka", "သနပ်ခါး"),
        Sticker("padauk", "ပိတောက်ပန်း"),
        Sticker("glasses", "နေကာမျက်မှန်"),
        Sticker("gaung", "ခေါင်းပေါင်း"),
    )

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val oval = RectF()
    private fun col(hex: String) = Color.parseColor(hex)
    private fun rgba(r: Int, g: Int, b: Int, a: Float) = Color.argb((a * 255).toInt().coerceIn(0, 255), r, g, b)
    private fun fill(color: Int) { p.shader = null; p.style = Paint.Style.FILL; p.color = color }
    private fun stroke(color: Int, w: Float) { p.shader = null; p.style = Paint.Style.STROKE; p.strokeWidth = w; p.strokeCap = Paint.Cap.ROUND; p.color = color }
    private fun ellipse(c: Canvas, x: Float, y: Float, rx: Float, ry: Float) { oval.set(x - rx, y - ry, x + rx, y + ry); c.drawOval(oval, p) }

    fun draw(c: Canvas, anchors: List<FaceAnchor>, ids: Set<String>) {
        if (ids.isEmpty()) return
        for (a in anchors) {
            val d = hypot(a.rx - a.lx, a.ry - a.ly) * a.scale
            c.save()
            c.translate(a.cx, a.cy)
            c.rotate(Math.toDegrees(atan2(a.ry - a.ly, a.rx - a.lx).toDouble()).toFloat())
            if ("gaung" in ids) gaung(c, d)
            if ("thanaka" in ids) { thanakaPatch(c, -.78f * d, .78f * d, .42f * d, -1f); thanakaPatch(c, .78f * d, .78f * d, .42f * d, 1f) }
            if ("glasses" in ids) glasses(c, d)
            if ("padauk" in ids) ThingyanPainter.padauk(c, 1.3f * d, -1.05f * d, .55f * d, 11)
            c.restore()
        }
        p.shader = null
    }

    private fun thanakaPatch(c: Canvas, x: Float, y: Float, r: Float, flip: Float) {
        p.style = Paint.Style.FILL
        p.shader = RadialGradient(x, y, r, intArrayOf(rgba(244, 226, 170, .78f), rgba(240, 218, 155, .6f), rgba(240, 218, 155, 0f)), floatArrayOf(.2f, .75f, 1f), Shader.TileMode.CLAMP)
        ellipse(c, x, y, r, r * .85f)
        p.shader = null
        c.save()
        c.translate(x, y); c.scale(flip, 1f); c.rotate(-28.6f)
        stroke(rgba(205, 170, 95, .75f), r * .07f)
        path.reset()
        path.moveTo(0f, r * .55f); path.quadTo(r * .45f, 0f, 0f, -r * .6f); path.quadTo(-r * .45f, 0f, 0f, r * .55f)
        path.moveTo(0f, r * .55f); path.lineTo(0f, -r * .45f)
        for (i in 0 until 3) {
            val yy = r * (.25f - i * .25f)
            path.moveTo(0f, yy); path.lineTo(r * .22f, yy - r * .14f)
            path.moveTo(0f, yy); path.lineTo(-r * .22f, yy - r * .14f)
        }
        c.drawPath(path, p)
        c.restore()
    }

    private fun glasses(c: Canvas, d: Float) {
        val lw = .82f * d; val lh = .58f * d
        for (s in intArrayOf(-1, 1)) {
            val x = s * .52f * d
            oval.set(x - lw / 2, -lh / 2, x + lw / 2, lh / 2)
            p.style = Paint.Style.FILL
            p.shader = LinearGradient(0f, -lh / 2, 0f, lh / 2, rgba(20, 40, 70, .92f), rgba(0, 140, 200, .82f), Shader.TileMode.CLAMP)
            c.drawRoundRect(oval, lh * .45f, lh * .45f, p)
            stroke(col("#FFC400"), .06f * d)
            c.drawRoundRect(oval, lh * .45f, lh * .45f, p)
            fill(rgba(255, 255, 255, .55f))
            c.save(); c.rotate(-23f, x - lw * .2f, -lh * .18f); ellipse(c, x - lw * .2f, -lh * .18f, lw * .12f, lh * .1f); c.restore()
            ThingyanPainter.drop(c, x + lw * .22f, lh * .1f, .06f * d, rgba(255, 255, 255, .8f))
        }
        stroke(col("#FFC400"), .07f * d)
        path.reset()
        path.moveTo(-.12f * d, -.08f * d); path.quadTo(0f, -.18f * d, .12f * d, -.08f * d)
        path.moveTo(-.93f * d, -.1f * d); path.lineTo(-1.15f * d, -.16f * d)
        path.moveTo(.93f * d, -.1f * d); path.lineTo(1.15f * d, -.16f * d)
        c.drawPath(path, p)
    }

    private fun gaung(c: Canvas, d: Float) {
        val w = 2.5f * d; val y = -1.5f * d; val h = .78f * d
        p.style = Paint.Style.FILL
        p.shader = LinearGradient(0f, y - h / 2, 0f, y + h / 2, col("#F8BBD0"), col("#EC407A"), Shader.TileMode.CLAMP)
        path.reset()
        oval.set(-w / 2, y - h / 2, w / 2, y + h / 2)
        path.arcTo(oval, 180f, 180f, true)
        path.lineTo(w / 2, y + h * .25f)
        path.quadTo(0f, y + h * .55f, -w / 2, y + h * .25f)
        path.close()
        c.drawPath(path, p)
        stroke(rgba(255, 255, 255, .6f), .05f * d)
        for (i in -2..2) {
            path.reset()
            path.moveTo(i * w * .16f - w * .08f, y - h * .42f)
            path.quadTo(i * w * .16f, y, i * w * .16f + w * .06f, y + h * .35f)
            c.drawPath(path, p)
        }
        fill(col("#D81B60")); ellipse(c, w * .44f, y - h * .05f, .2f * d, .16f * d)
        fill(col("#F48FB1"))
        path.reset()
        path.moveTo(w * .46f, y - h * .1f)
        path.quadTo(w * .7f, y - h * .9f, w * .62f, y - h * 1.1f)
        path.quadTo(w * .5f, y - h * .6f, w * .4f, y - h * .2f)
        path.close()
        c.drawPath(path, p)
    }
}

class FilterState(
    var photo: Bitmap,
    var look: Looks.Look = Looks.all[0],
    var festival: Festival? = Festivals.upcoming().first,
    val stickers: MutableSet<String> = mutableSetOf("thanaka", "padauk"),
    val anchors: MutableList<FaceAnchor> = mutableListOf(),
)

object FilterRenderer {
    const val DURATION = 6f

    private val photoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }

    private class FrameStyle(val corner: FestivalPainter.Emoji?, val row: FestivalPainter.Emoji, val band: Pair<String, String>)

    private val styles = mapOf(
        "thingyan" to FrameStyle(null, FestivalPainter.Emoji.WATER_POT, "#0277BD" to "#29B6F6"),
        "tazaungdaing" to FrameStyle(FestivalPainter.Emoji.FIRE_BALLOON, FestivalPainter.Emoji.STAR_LANTERN, "#311B92" to "#7E57C2"),
        "thadingyut" to FrameStyle(FestivalPainter.Emoji.LANTERN, FestivalPainter.Emoji.OIL_LAMP, "#BF360C" to "#FFA000"),
        "kason" to FrameStyle(FestivalPainter.Emoji.BODHI_LEAF, FestivalPainter.Emoji.WATER_POT, "#1B5E20" to "#66BB6A"),
        "waso" to FrameStyle(FestivalPainter.Emoji.WASO_FLOWER, FestivalPainter.Emoji.ROBE, "#E65100" to "#FFB300"),
        "htamane" to FrameStyle(FestivalPainter.Emoji.HTAMANE, FestivalPainter.Emoji.HTAMANE, "#4E342E" to "#A1887F"),
    )

    fun photoMatrix(photo: Bitmap, w: Float, h: Float, t: Float, out: Matrix = Matrix()): Matrix {
        val z = 1f + .07f * min(1f, t / DURATION)
        val k = max(w / photo.width, h / photo.height) * z
        val dx = (w - photo.width * k) / 2f + sin(t * .5f) * 4f * (w / 360f)
        val dy = (h - photo.height * k) / 2f
        out.setScale(k, k)
        out.postTranslate(dx, dy)
        return out
    }

    private val m = Matrix()

    fun draw(c: Canvas, st: FilterState, w: Float, h: Float, t: Float) {
        c.drawColor(Color.BLACK)
        photoMatrix(st.photo, w, h, t, m)
        photoPaint.colorFilter = st.look.filter
        c.save()
        c.concat(m)
        c.drawBitmap(st.photo, 0f, 0f, photoPaint)
        FaceStickers.draw(c, st.anchors, st.stickers)
        c.restore()
        st.festival?.let { frame(c, it, w, h, t) }
    }

    private fun ease(x: Float) = 1f - (1f - x.coerceIn(0f, 1f)).pow(3)

    private fun emoji(c: Canvas, e: FestivalPainter.Emoji?, x: Float, y: Float, s: Float, rotDeg: Float) {
        c.save()
        c.translate(x, y); c.rotate(rotDeg); c.translate(-s / 2, -s / 2)
        if (e == null) ThingyanPainter.padauk(c, s / 2, s / 2, s * .42f, 5) else FestivalPainter.emoji(c, e, s)
        c.restore()
    }

    private fun frame(c: Canvas, f: Festival, w: Float, h: Float, t: Float) {
        val style = styles[f.id] ?: return
        val u = w / 360f
        FestivalPainter.particles(c, f.particles, w, h, t)
        val sw = Math.toDegrees(sin(t * 2f) * .08).toFloat()
        val cs = 92f * u
        emoji(c, style.corner, cs * .5f, cs * .5f, cs, -11.5f + sw)
        emoji(c, style.corner, w - cs * .5f, cs * .5f, cs, 11.5f - sw)
        val k = ease((t - .3f) / .7f)
        val bh = 108f * u
        val by = h - bh * k
        p.shader = LinearGradient(0f, by, w, by, Color.parseColor(style.band.first), Color.parseColor(style.band.second), Shader.TileMode.CLAMP)
        p.alpha = 235
        c.drawRect(0f, by, w, by + bh + 2f, p)
        p.shader = null; p.alpha = 255
        for (i in 0 until 5) emoji(c, style.row, w * (i + .5f) / 5f, by - 6f * u + sin(t * 3f + i) * 3f * u, 40f * u, 0f)
        text.color = Color.WHITE
        text.typeface = Typeface.DEFAULT_BOLD
        text.textSize = 21f * u
        val greet = f.greetings.first()
        c.drawText(fit(greet, w * .9f), w / 2f, by + bh * .46f - (text.ascent() + text.descent()) / 2f, text)
        text.typeface = Typeface.DEFAULT
        text.textSize = 13f * u
        text.alpha = 230
        c.drawText("${f.hashtag}  #YiteLiteFilter", w / 2f, by + bh * .78f - (text.ascent() + text.descent()) / 2f, text)
        text.alpha = 255
    }

    private fun fit(s: String, maxW: Float): String {
        while (text.measureText(s) > maxW && text.textSize > 8f) text.textSize *= .92f
        return s
    }
}
