package com.yitelite.keyboard

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

object ThingyanPainter {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val oval = RectF()
    private fun col(hex: String) = Color.parseColor(hex)
    private fun rgba(r: Int, g: Int, b: Int, a: Float) = Color.argb((a * 255).toInt().coerceIn(0, 255), r, g, b)

    private fun fill(color: Int) { p.shader = null; p.style = Paint.Style.FILL; p.color = color }
    private fun stroke(color: Int, w: Float) {
        p.shader = null; p.style = Paint.Style.STROKE; p.strokeCap = Paint.Cap.ROUND; p.strokeWidth = w; p.color = color
    }
    private fun shade(s: Shader) { p.style = Paint.Style.FILL; p.color = Color.BLACK; p.shader = s }
    private fun circle(c: Canvas, x: Float, y: Float, r: Float, color: Int) { fill(color); c.drawCircle(x, y, r, p) }
    private fun ellipse(c: Canvas, x: Float, y: Float, rx: Float, ry: Float) { oval.set(x - rx, y - ry, x + rx, y + ry); c.drawOval(oval, p) }

    fun drop(c: Canvas, x: Float, y: Float, r: Float, color: Int) {
        fill(color)
        path.reset()
        path.moveTo(x, y - r * 1.6f)
        path.quadTo(x + r, y - r * .2f, x + r * .8f, y + r * .3f)
        oval.set(x - r * .8f, y + r * .3f - r * .8f, x + r * .8f, y + r * .3f + r * .8f)
        path.arcTo(oval, 0f, 180f, false)
        path.quadTo(x - r, y - r * .2f, x, y - r * 1.6f)
        path.close()
        c.drawPath(path, p)
    }

    fun padauk(c: Canvas, x: Float, y: Float, r: Float, seed: Int) {
        val rnd = Lcg(seed)
        repeat(5) { i ->
            c.save()
            c.translate(x + (rnd.next() - .5f) * r * 1.6f, y + (rnd.next() - .5f) * r)
            c.rotate(rnd.next() * 360f)
            fill(if (i % 2 == 1) col("#7CB342") else col("#558B2F"))
            ellipse(c, r * .6f, 0f, r * .55f, r * .22f)
            c.restore()
        }
        repeat(22) {
            val a = rnd.next() * 6.28f
            val d = rnd.next() * r
            val fx = x + cos(a) * d
            val fy = y + sin(a) * d * .8f
            val fr = r * (.12f + rnd.next() * .08f)
            fill(if (rnd.next() < .5f) col("#FFC400") else col("#FFD740"))
            for (k in 0 until 5) c.drawCircle(fx + cos(k * 1.256f) * fr * .6f, fy + sin(k * 1.256f) * fr * .6f, fr * .55f, p)
            circle(c, fx, fy, fr * .3f, col("#FF8F00"))
        }
    }

    private fun branch(c: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, w: Float) {
        stroke(col("#6D4C41"), w)
        path.reset(); path.moveTo(x0, y0); path.quadTo((x0 + x1) / 2f, (y0 + y1) / 2f + w * 3, x1, y1)
        c.drawPath(path, p)
    }

    private fun stream(c: Canvas, x0: Float, y0: Float, cx: Float, cy: Float, x1: Float, y1: Float, w: Float) {
        path.reset(); path.moveTo(x0, y0); path.quadTo(cx, cy, x1, y1)
        stroke(rgba(255, 255, 255, .75f), w); c.drawPath(path, p)
        stroke(rgba(129, 212, 250, .9f), w * .45f); c.drawPath(path, p)
    }

    fun splash(c: Canvas, x: Float, y: Float, r: Float, seed: Int) {
        val rnd = Lcg(seed)
        fill(rgba(255, 255, 255, .85f))
        ellipse(c, x, y, r * 1.2f, r * .3f)
        for (i in 0 until 9) {
            val a = (PI + (i + .5) / 9.0 * PI).toFloat()
            val l = r * (.6f + rnd.next() * .7f)
            stroke(if (i % 2 == 1) rgba(255, 255, 255, .9f) else rgba(129, 212, 250, .95f), r * .14f)
            c.drawLine(x + cos(a) * r * .3f, y, x + cos(a) * l, y + sin(a) * l, p)
            circle(c, x + cos(a) * (l + r * .2f), y + sin(a) * (l + r * .2f), r * .07f, col("#E1F5FE"))
        }
    }

    fun bowl(c: Canvas, x: Float, y: Float, r: Float) {
        shade(LinearGradient(x - r, 0f, x + r, 0f, intArrayOf(col("#9E9E9E"), col("#F5F5F5"), col("#8D8D8D")), floatArrayOf(0f, .45f, 1f), Shader.TileMode.CLAMP))
        path.reset()
        path.moveTo(x - r, y)
        path.quadTo(x - r, y + r * .9f, x, y + r * .9f)
        path.quadTo(x + r, y + r * .9f, x + r, y)
        path.close()
        c.drawPath(path, p)
        fill(col("#4FC3F7")); ellipse(c, x, y, r, r * .22f)
        fill(col("#BDBDBD")); c.drawRect(x - r * .35f, y + r * .85f, x + r * .35f, y + r, p)
    }

    private fun mandat(c: Canvas, cx: Float, by: Float, w: Float, h: Float) {
        fill(col("#C62828")); c.drawRect(cx - w / 2, by - h * .32f, cx + w / 2, by, p)
        fill(col("#FFD54F")); c.drawRect(cx - w / 2, by - h * .35f, cx + w / 2, by - h * .31f, p)
        fill(col("#8E1B1B"))
        for (i in 0 until 5) { val px = cx - w / 2 + i * w / 4; c.drawRect(px - w * .015f, by - h * .32f, px + w * .015f, by, p) }
        var y = by - h * .35f
        for (i in 0 until 5) {
            val tw = w * (1.1f - i * .2f)
            val th = h * .1f
            fill(if (i % 2 == 1) col("#FFB300") else col("#E53935"))
            path.reset()
            path.moveTo(cx - tw / 2, y)
            path.quadTo(cx - tw * .32f, y - th * .7f, cx - tw * .28f, y - th)
            path.lineTo(cx + tw * .28f, y - th)
            path.quadTo(cx + tw * .32f, y - th * .7f, cx + tw / 2, y)
            path.close()
            c.drawPath(path, p)
            y -= th + h * .02f
        }
        fill(col("#FFB300"))
        path.reset(); path.moveTo(cx - w * .03f, y); path.lineTo(cx, by - h); path.lineTo(cx + w * .03f, y); path.close()
        c.drawPath(path, p)
        for (g in 0 until 2) {
            val gy = by - h * (.28f - g * .1f)
            stroke(col("#2E7D32"), w * .01f)
            path.reset()
            path.moveTo(cx - w / 2, gy)
            path.quadTo(cx - w / 4, gy + h * .06f, cx, gy)
            path.quadTo(cx + w / 4, gy + h * .06f, cx + w / 2, gy)
            c.drawPath(path, p)
            for (k in 0..8) {
                val t = k / 8f
                val py = gy + sin(t * PI * 2).pow(2).toFloat() * h * .045f
                circle(c, cx - w / 2 + w * t, py, w * .018f, col("#FFC400"))
            }
        }
    }

    fun scene(c: Canvas, w: Float, h: Float) {
        val u = w / 360f
        shade(LinearGradient(0f, 0f, 0f, h * .75f, intArrayOf(col("#29B6F6"), col("#B3E5FC"), col("#FFF8E1")), floatArrayOf(0f, .55f, 1f), Shader.TileMode.CLAMP))
        c.drawRect(0f, 0f, w, h, p)
        shade(RadialGradient(w * .78f, h * .22f, w * .45f, intArrayOf(rgba(255, 248, 200, .95f), rgba(255, 248, 200, 0f)), null, Shader.TileMode.CLAMP))
        c.drawCircle(w * .78f, h * .22f, w * .45f, p)
        circle(c, w * .78f, h * .22f, 30 * u, col("#FFF59D"))
        ScenePainter.cloud(c, w * .2f, h * .3f, 18 * u, rgba(255, 255, 255, .8f))
        ScenePainter.cloud(c, w * .55f, h * .36f, 13 * u, rgba(255, 255, 255, .8f))
        fill(col("#80CBC4"))
        path.reset()
        path.moveTo(0f, h * .66f)
        path.quadTo(w * .3f, h * .6f, w * .6f, h * .65f)
        path.quadTo(w * .85f, h * .69f, w, h * .63f)
        path.lineTo(w, h * .8f); path.lineTo(0f, h * .8f); path.close()
        c.drawPath(path, p)
        mandat(c, w * .5f, h * .74f, w * .62f, h * .3f)
        shade(LinearGradient(0f, h * .74f, 0f, h, col("#4FC3F7"), col("#0277BD"), Shader.TileMode.CLAMP))
        c.drawRect(0f, h * .74f, w, h, p)
        val rr = Lcg(9)
        stroke(rgba(255, 255, 255, .5f), 1.4f * u)
        repeat(40) {
            val y = h * (.76f + rr.next() * .24f)
            val x = rr.next() * w
            c.drawLine(x, y, x + (10 + rr.next() * 30) * u, y, p)
        }
        stream(c, -10 * u, h * .62f, w * .3f, h * .38f, w * .55f, h * .8f, 9 * u)
        stream(c, w + 10 * u, h * .58f, w * .7f, h * .36f, w * .42f, h * .82f, 9 * u)
        splash(c, w * .48f, h * .82f, 40 * u, 3)
        bowl(c, w * .2f, h * .88f, 30 * u)
        padauk(c, w * .22f, h * .855f, 14 * u, 77)
        branch(c, -5 * u, h * .05f, w * .45f, h * .14f, 6 * u)
        branch(c, w + 5 * u, h * .44f, w * .7f, h * .5f, 5 * u)
        for ((fx, fy, r, s) in listOf(
            Quad(.08f, .07f, 30f, 1), Quad(.25f, .1f, 34f, 2), Quad(.42f, .14f, 26f, 3), Quad(.95f, .45f, 30f, 4), Quad(.78f, .5f, 26f, 5),
        )) padauk(c, w * fx, h * fy, r * u, s)
        val rd = Lcg(31)
        repeat(40) {
            val x = rd.next() * w
            val y = rd.next() * h * .95f
            val r = (2 + rd.next() * 3.5f) * u
            val white = rd.next() < .5f
            val a = .6f + rd.next() * .4f
            drop(c, x, y, r, if (white) rgba(255, 255, 255, a) else rgba(179, 229, 252, a))
        }
        repeat(18) {
            val x = rd.next() * w
            val y = h * (.2f + rd.next() * .7f)
            val fr = (3 + rd.next() * 3) * u
            fill(col("#FFC400"))
            for (k in 0 until 5) c.drawCircle(x + cos(k * 1.256f) * fr * .6f, y + sin(k * 1.256f) * fr * .6f, fr * .55f, p)
        }
    }

    private data class Quad(val a: Float, val b: Float, val c: Float, val d: Int)

    enum class Emoji(val label: String) {
        THANAKA_SMILE("သနပ်ခါး ပြုံး"), THANAKA_LAUGH("ရယ်"), THANAKA_LOVE("ချစ်"), THANAKA_WINK("မျက်စိမှိတ်"),
        WET_FACE("ရေစိုသွားပြီ"), PADAUK("ပိတောက်"), SILVER_BOWL("ငွေဖလား"), WATER_GUN("ရေသေနတ်"),
        SPLASH("ရေပက်"), PAGODA("စေတီ"), MOHINGA("မုန့်ဟင်းခါး"), WATER_HEART("ရေနှလုံးသား"), NEW_YEAR("မင်္ဂလာနှစ်သစ်"),
    }

    fun emoji(c: Canvas, e: Emoji, s: Float) {
        when (e) {
            Emoji.THANAKA_SMILE -> { face(c, s); thanaka(c, s); eyesArc(c, s); smile(c, s, false) }
            Emoji.THANAKA_LAUGH -> {
                face(c, s); thanaka(c, s); eyesArc(c, s); smile(c, s, true)
                drop(c, s * .2f, s * .42f, s * .05f, col("#4FC3F7")); drop(c, s * .8f, s * .42f, s * .05f, col("#4FC3F7"))
            }
            Emoji.THANAKA_LOVE -> {
                face(c, s); thanaka(c, s)
                heart(c, s * .35f, s * .42f, s * .08f, col("#E53935")); heart(c, s * .65f, s * .42f, s * .08f, col("#E53935"))
                smile(c, s, true)
            }
            Emoji.THANAKA_WINK -> {
                face(c, s); thanaka(c, s)
                circle(c, s * .35f, s * .42f, s * .045f, col("#5D4037"))
                stroke(col("#5D4037"), s * .04f); c.drawLine(s * .58f, s * .42f, s * .72f, s * .42f, p)
                smile(c, s, false)
                fill(col("#FF6F91")); ellipse(c, s * .56f, s * .7f, s * .05f, s * .06f)
            }
            Emoji.WET_FACE -> {
                face(c, s, col("#FFB300"))
                fill(rgba(79, 195, 247, .55f))
                oval.set(s * .2f, s * -.1f, s * .8f, s * .5f)
                c.drawArc(oval, 9f, 162f, false, p)
                thanaka(c, s)
                circle(c, s * .35f, s * .44f, s * .05f, col("#5D4037")); circle(c, s * .65f, s * .44f, s * .05f, col("#5D4037"))
                fill(col("#6D2E1E")); ellipse(c, s * .5f, s * .7f, s * .07f, s * .08f)
                for ((fx, fy) in listOf(.15f to .2f, .85f to .25f, .5f to .06f, .25f to .05f, .78f to .08f)) drop(c, s * fx, s * fy, s * .05f, col("#29B6F6"))
            }
            Emoji.PADAUK -> padauk(c, s / 2, s / 2, s * .32f, 5)
            Emoji.SILVER_BOWL -> {
                bowl(c, s / 2, s * .48f, s * .36f); padauk(c, s * .55f, s * .42f, s * .15f, 8)
                drop(c, s * .2f, s * .25f, s * .05f, col("#29B6F6")); drop(c, s * .82f, s * .3f, s * .04f, col("#29B6F6"))
            }
            Emoji.WATER_GUN -> {
                fill(col("#FF7043")); oval.set(s * .1f, s * .38f, s * .7f, s * .58f); c.drawRoundRect(oval, s * .06f, s * .06f, p)
                fill(col("#29B6F6")); oval.set(s * .22f, s * .25f, s * .52f, s * .41f); c.drawRoundRect(oval, s * .06f, s * .06f, p)
                fill(col("#FFCA28")); oval.set(s * .5f, s * .55f, s * .64f, s * .83f); c.drawRoundRect(oval, s * .04f, s * .04f, p)
                c.drawRect(s * .66f, s * .44f, s * .8f, s * .52f, p)
                stroke(col("#4FC3F7"), s * .05f)
                path.reset(); path.moveTo(s * .08f, s * .47f); path.quadTo(s * -.02f, s * .4f, s * .02f, s * .3f); c.drawPath(path, p)
                drop(c, s * .06f, s * .2f, s * .04f, col("#4FC3F7"))
            }
            Emoji.SPLASH -> { splash(c, s / 2, s * .7f, s * .4f, 12); drop(c, s * .5f, s * .15f, s * .06f, col("#29B6F6")) }
            Emoji.PAGODA -> ScenePainter.stupa(c, s / 2, s * .92f, s * .85f)
            Emoji.MOHINGA -> mohinga(c, s)
            Emoji.WATER_HEART -> {
                shade(LinearGradient(0f, s * .2f, 0f, s * .9f, col("#81D4FA"), col("#0288D1"), Shader.TileMode.CLAMP))
                heartPath(s / 2, s * .55f, s * .4f); c.drawPath(path, p)
                fill(rgba(255, 255, 255, .7f))
                c.save(); c.rotate(-28f, s * .35f, s * .42f); ellipse(c, s * .35f, s * .42f, s * .06f, s * .1f); c.restore()
                padauk(c, s * .72f, s * .3f, s * .1f, 4)
            }
            Emoji.NEW_YEAR -> {
                fill(col("#E53935")); oval.set(s * .04f, s * .26f, s * .96f, s * .74f); c.drawRoundRect(oval, s * .12f, s * .12f, p)
                stroke(col("#FFD54F"), s * .025f); oval.set(s * .08f, s * .3f, s * .92f, s * .7f); c.drawRoundRect(oval, s * .09f, s * .09f, p)
                fill(col("#FFF8E1"))
                p.textAlign = Paint.Align.CENTER
                p.typeface = Typeface.DEFAULT_BOLD
                p.textSize = s * .13f
                c.drawText("မင်္ဂလာ", s / 2, s * .46f, p)
                c.drawText("နှစ်သစ်", s / 2, s * .62f, p)
                p.typeface = null
                padauk(c, s * .12f, s * .26f, s * .1f, 2); padauk(c, s * .88f, s * .74f, s * .1f, 6)
            }
        }
        p.shader = null
    }

    private fun face(c: Canvas, s: Float, base: Int = col("#FFC107")) {
        shade(RadialGradient(s * .4f, s * .35f, s * .48f, intArrayOf(col("#FFE57F"), base), null, Shader.TileMode.CLAMP))
        c.drawCircle(s / 2, s / 2, s * .44f, p)
    }

    private fun thanaka(c: Canvas, s: Float) {
        for (fx in listOf(.27f, .73f)) {
            val fy = .6f
            fill(rgba(245, 230, 190, .95f)); ellipse(c, s * fx, s * fy, s * .12f, s * .09f)
            stroke(rgba(205, 180, 130, .9f), s * .012f)
            c.drawLine(s * fx, s * (fy - .07f), s * fx, s * (fy + .07f), p)
            for (k in listOf(-1, 1)) c.drawLine(s * fx, s * fy, s * (fx + k * .06f), s * (fy - .04f), p)
        }
    }

    private fun eyesArc(c: Canvas, s: Float) {
        stroke(col("#5D4037"), s * .04f)
        for (fx in listOf(.35f, .65f)) {
            oval.set(s * (fx - .06f), s * (.43f - .06f), s * (fx + .06f), s * (.43f + .06f))
            c.drawArc(oval, 198f, 144f, false, p)
        }
    }

    private fun smile(c: Canvas, s: Float, open: Boolean) {
        if (open) {
            fill(col("#6D2E1E"))
            path.reset(); path.moveTo(s * .34f, s * .63f); path.quadTo(s * .5f, s * .86f, s * .66f, s * .63f); path.close()
            c.drawPath(path, p)
            fill(col("#FF7A85")); ellipse(c, s * .5f, s * .75f, s * .07f, s * .04f)
        } else {
            stroke(col("#5D4037"), s * .04f)
            oval.set(s * .36f, s * .44f, s * .64f, s * .72f)
            c.drawArc(oval, 27f, 126f, false, p)
        }
    }

    private fun heartPath(x: Float, y: Float, r: Float) {
        path.reset()
        path.moveTo(x, y + r * .85f)
        path.cubicTo(x - r * 1.3f, y - r * .1f, x - r * .6f, y - r * 1.1f, x, y - r * .4f)
        path.cubicTo(x + r * .6f, y - r * 1.1f, x + r * 1.3f, y - r * .1f, x, y + r * .85f)
        path.close()
    }

    private fun heart(c: Canvas, x: Float, y: Float, r: Float, color: Int) {
        fill(color); heartPath(x, y, r); c.drawPath(path, p)
    }

    private fun mohinga(c: Canvas, s: Float) {
        fill(Color.WHITE)
        path.reset(); path.moveTo(s * .1f, s * .5f); path.quadTo(s * .12f, s * .88f, s * .5f, s * .88f); path.quadTo(s * .88f, s * .88f, s * .9f, s * .5f); path.close()
        c.drawPath(path, p)
        stroke(col("#4FC3F7"), s * .03f)
        path.reset(); path.moveTo(s * .14f, s * .64f); path.quadTo(s * .5f, s * .74f, s * .86f, s * .64f); c.drawPath(path, p)
        fill(col("#D9A441")); ellipse(c, s * .5f, s * .5f, s * .4f, s * .1f)
        stroke(col("#FFF3D6"), s * .015f)
        for (i in 0 until 6) { oval.set(s * (.25f + i * .08f), s * .45f, s * (.35f + i * .08f), s * .55f); c.drawArc(oval, 0f, 180f, false, p) }
        circle(c, s * .62f, s * .47f, s * .07f, col("#FFFDE7")); circle(c, s * .62f, s * .47f, s * .035f, col("#FFB300"))
        fill(col("#43A047"))
        for ((fx, fy) in listOf(.36f to .46f, .42f to .52f, .7f to .53f)) ellipse(c, s * fx, s * fy, s * .03f, s * .015f)
        stroke(rgba(255, 255, 255, .8f), s * .025f)
        for (fx in listOf(.38f, .5f, .62f)) {
            path.reset(); path.moveTo(s * fx, s * .36f); path.quadTo(s * (fx - .04f), s * .27f, s * fx, s * .18f); c.drawPath(path, p)
        }
    }
}
