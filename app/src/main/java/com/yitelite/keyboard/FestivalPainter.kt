package com.yitelite.keyboard

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object FestivalPainter {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val oval = RectF()
    private fun col(hex: String) = Color.parseColor(hex)
    private fun rgba(r: Int, g: Int, b: Int, a: Float) = Color.argb((a * 255).toInt().coerceIn(0, 255), r, g, b)

    private fun fill(color: Int) { p.shader = null; p.style = Paint.Style.FILL; p.color = color }
    private fun stroke(color: Int, w: Float) {
        p.shader = null; p.style = Paint.Style.STROKE; p.strokeCap = Paint.Cap.ROUND; p.strokeWidth = w; p.color = color
    }
    private fun circle(c: Canvas, x: Float, y: Float, r: Float, color: Int) { fill(color); c.drawCircle(x, y, r, p) }
    private fun ellipse(c: Canvas, x: Float, y: Float, rx: Float, ry: Float, rot: Float = 0f) {
        oval.set(x - rx, y - ry, x + rx, y + ry)
        if (rot == 0f) c.drawOval(oval, p) else { c.save(); c.rotate(Math.toDegrees(rot.toDouble()).toFloat(), x, y); c.drawOval(oval, p); c.restore() }
    }
    private fun vgrad(c: Canvas, x: Float, y0: Float, w: Float, y1: Float, vararg hex: String) {
        p.style = Paint.Style.FILL; p.color = Color.BLACK
        p.shader = LinearGradient(0f, y0, 0f, y1, hex.map { col(it) }.toIntArray(), null, Shader.TileMode.CLAMP)
        c.drawRect(x, y0, x + w, y1, p)
        p.shader = null
    }
    private fun glow(c: Canvas, x: Float, y: Float, r: Float, rgb: Triple<Int, Int, Int>, a: Float) {
        p.style = Paint.Style.FILL; p.color = Color.BLACK
        p.shader = RadialGradient(x, y, r, intArrayOf(rgba(rgb.first, rgb.second, rgb.third, a), rgba(rgb.first, rgb.second, rgb.third, 0f)), null, Shader.TileMode.CLAMP)
        c.drawCircle(x, y, r, p)
        p.shader = null
    }
    private val warm = Triple(255, 190, 80)
    private val gold = Triple(255, 210, 120)

    private fun stars(c: Canvas, w: Float, h: Float, n: Int, seed: Int) {
        val r = Lcg(seed)
        repeat(n) {
            val x = r.next() * w; val y = r.next() * h; val s = (r.next() * 1.2f + .3f) * w / 360f
            circle(c, x, y, s, rgba(255, 255, 255, .3f + r.next() * .7f))
        }
    }

    fun moon(c: Canvas, x: Float, y: Float, r: Float) {
        glow(c, x, y, r * 3, Triple(255, 240, 200), .5f)
        circle(c, x, y, r, col("#FFF6D8"))
        fill(rgba(220, 200, 150, .35f))
        for ((dx, dy, rr) in listOf(Triple(-.3f, -.2f, .18f), Triple(.25f, .15f, .14f), Triple(-.05f, .35f, .1f))) c.drawCircle(x + dx * r, y + dy * r, rr * r, p)
    }

    fun oilLamp(c: Canvas, x: Float, y: Float, s: Float) {
        glow(c, x, y - s * .9f, s * 2.2f, warm, .55f)
        fill(col("#8D4A26")); oval.set(x - s, y - s * .38f, x + s, y + s * .38f); c.drawArc(oval, 0f, 180f, true, p)
        fill(col("#B5652F")); ellipse(c, x, y, s, s * .22f)
        fill(col("#FFD54F"))
        path.reset(); path.moveTo(x, y - s * 1.3f)
        path.quadTo(x + s * .35f, y - s * .5f, x, y - s * .1f)
        path.quadTo(x - s * .35f, y - s * .5f, x, y - s * 1.3f); path.close()
        c.drawPath(path, p)
        fill(col("#FFF8E1")); ellipse(c, x, y - s * .45f, s * .1f, s * .25f)
    }

    fun lantern(c: Canvas, x: Float, y: Float, s: Float, color: Int) {
        stroke(rgba(60, 40, 20, .7f), s * .05f); c.drawLine(x, y - s * 1.6f, x, y - s * .8f, p)
        glow(c, x, y, s * 2, Triple(255, 170, 60), .5f)
        fill(color); ellipse(c, x, y, s * .75f, s * .9f)
        stroke(rgba(120, 30, 0, .35f), s * .05f)
        for (k in listOf(.55f, .01f)) { oval.set(x - s * .75f * k, y - s * .9f, x + s * .75f * k, y + s * .9f); c.drawOval(oval, p) }
        fill(col("#5D2E0B"))
        c.drawRect(x - s * .35f, y - s * .98f, x + s * .35f, y - s * .82f, p)
        c.drawRect(x - s * .35f, y + s * .82f, x + s * .35f, y + s * .98f, p)
        stroke(col("#FFC400"), s * .06f); c.drawLine(x, y + s, x, y + s * 1.5f, p)
    }

    fun starLantern(c: Canvas, x: Float, y: Float, s: Float, color: Int) {
        glow(c, x, y, s * 2.2f, Triple(255, 200, 90), .5f)
        fill(color)
        path.reset()
        for (i in 0 until 10) {
            val r = if (i % 2 == 1) s * .45f else s
            val a = PI * i / 5 - PI / 2
            val px = x + cos(a).toFloat() * r; val py = y + sin(a).toFloat() * r
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close(); c.drawPath(path, p)
        circle(c, x, y, s * .3f, rgba(255, 250, 220, .75f))
    }

    fun fireBalloon(c: Canvas, x: Float, y: Float, s: Float, color: Int, band: Int) {
        glow(c, x, y + s * .2f, s * 2.2f, Triple(255, 160, 60), .55f)
        path.reset()
        path.moveTo(x - s * .4f, y + s * 1.1f)
        path.cubicTo(x - s * .9f, y + s * .3f, x - s * .85f, y - s * 1.2f, x, y - s * 1.25f)
        path.cubicTo(x + s * .85f, y - s * 1.2f, x + s * .9f, y + s * .3f, x + s * .4f, y + s * 1.1f)
        path.close()
        fill(color); c.drawPath(path, p)
        c.save(); c.clipPath(path)
        fill(band); for (i in 0 until 4) c.drawRect(x - s, y - s * .9f + i * s * .55f, x + s, y - s * .76f + i * s * .55f, p)
        c.restore()
        fill(rgba(255, 240, 180, .55f)); ellipse(c, x - s * .25f, y - s * .4f, s * .15f, s * .5f, -.2f)
        circle(c, x, y + s * 1.2f, s * .18f, col("#FFF3B0"))
        glow(c, x, y + s * 1.2f, s * .5f, Triple(255, 220, 120), .9f)
    }

    fun bodhiLeaf(c: Canvas, x: Float, y: Float, s: Float, rot: Float, color: Int) {
        c.save(); c.translate(x, y); c.rotate(Math.toDegrees(rot.toDouble()).toFloat())
        fill(color)
        path.reset()
        path.moveTo(0f, s * .9f)
        path.cubicTo(-s * 1.1f, s * .2f, -s * .7f, -s * .9f, 0f, -s * .6f)
        path.cubicTo(s * .7f, -s * .9f, s * 1.1f, s * .2f, 0f, s * .9f)
        path.quadTo(s * .05f, s * 1.4f, s * .1f, s * 1.9f)
        path.quadTo(-s * .05f, s * 1.3f, 0f, s * .9f)
        path.close()
        c.drawPath(path, p)
        stroke(rgba(255, 255, 255, .35f), s * .06f); c.drawLine(0f, s * .85f, 0f, -s * .5f, p)
        c.restore()
    }

    fun waterPot(c: Canvas, x: Float, y: Float, s: Float) {
        fill(col("#A0522D")); ellipse(c, x, y, s, s * .85f)
        fill(col("#8B4513")); c.drawRect(x - s * .45f, y - s * 1.05f, x + s * .45f, y - s * .75f, p)
        fill(col("#C46A3A")); ellipse(c, x, y - s * 1.05f, s * .5f, s * .12f)
        fill(rgba(255, 220, 180, .35f)); ellipse(c, x - s * .4f, y - s * .2f, s * .15f, s * .45f, .3f)
        stroke(col("#FFD54F"), s * .06f); oval.set(x - s * .92f, y - s * .3f, x + s * .92f, y + s * .1f); c.drawArc(oval, 0f, 180f, false, p)
    }

    fun wasoFlower(c: Canvas, x: Float, y: Float, s: Float, seed: Int) {
        val r = Lcg(seed)
        stroke(col("#4E7D2E"), s * .08f)
        path.reset(); path.moveTo(x, y + s * 1.2f); path.quadTo(x + s * .2f, y, x, y - s * .6f); c.drawPath(path, p)
        repeat(14) {
            val fx = x + (r.next() - .5f) * s * 1.4f; val fy = y - s * .5f + (r.next() - .5f) * s * 1.1f; val fr = s * (.12f + r.next() * .06f)
            fill(if (r.next() < .6f) col("#FFFDF2") else col("#FFE27A"))
            for (k in 0 until 5) c.drawCircle(fx + cos(k * 1.256f) * fr * .6f, fy + sin(k * 1.256f) * fr * .6f, fr * .5f, p)
            circle(c, fx, fy, fr * .25f, col("#F2A900"))
        }
    }

    fun robeTray(c: Canvas, x: Float, y: Float, s: Float) {
        fill(col("#B8860B")); ellipse(c, x, y + s * .3f, s * 1.2f, s * .25f)
        fill(col("#8B6508")); c.drawRect(x - s * .25f, y + s * .3f, x + s * .25f, y + s * .8f, p); ellipse(c, x, y + s * .8f, s * .6f, s * .12f)
        val cols = listOf("#E8892B", "#D9731F", "#F09A3E")
        for (i in 0 until 3) {
            fill(col(cols[i]))
            oval.set(x - s * .85f + i * s * .05f, y - s * (.05f + i * .28f), x + s * .85f - i * s * .05f, y - s * (.05f + i * .28f) + s * .3f)
            c.drawRoundRect(oval, s * .08f, s * .08f, p)
        }
        fill(col("#FFD54F")); c.drawRect(x - s * .08f, y - s * .7f, x + s * .08f, y + s * .25f, p)
    }

    fun htamaneWok(c: Canvas, x: Float, y: Float, s: Float) {
        glow(c, x, y + s * .5f, s * 1.6f, Triple(255, 120, 30), .6f)
        for (i in -2..2) {
            fill(if (i % 2 != 0) col("#FF7A1A") else col("#FFC14D"))
            path.reset(); path.moveTo(x + i * s * .3f - s * .15f, y + s * .7f)
            path.quadTo(x + i * s * .3f, y + s * .2f, x + i * s * .3f + s * .15f, y + s * .7f); path.close()
            c.drawPath(path, p)
        }
        fill(col("#3B3B3B"))
        path.reset(); path.moveTo(x - s * 1.2f, y); path.quadTo(x, y + s * .9f, x + s * 1.2f, y); path.close(); c.drawPath(path, p)
        fill(col("#C9A15A")); ellipse(c, x, y, s * 1.15f, s * .25f)
        val r = Lcg(3)
        repeat(26) {
            val px = x + (r.next() - .5f) * s * 2; val py = y + (r.next() - .5f) * s * .35f
            circle(c, px, py, s * .03f, if (r.next() < .5f) col("#FFF8E1") else col("#5D4037"))
        }
        stroke(col("#7B4A1E"), s * .14f)
        c.drawLine(x - s * .3f, y + s * .05f, x - s * .9f, y - s * 1.3f, p)
        c.drawLine(x + s * .3f, y + s * .05f, x + s * .9f, y - s * 1.3f, p)
        fill(col("#7B4A1E")); ellipse(c, x - s * .25f, y, s * .14f, s * .2f, .5f); ellipse(c, x + s * .25f, y, s * .14f, s * .2f, -.5f)
    }

    private fun pagodaLit(c: Canvas, x: Float, by: Float, h: Float) {
        ScenePainter.stupa(c, x, by, h, col("#3A2A6E"))
        val w = h * .62f
        for (i in 0..16) circle(c, x - w * .33f + w * .66f * i / 16f, by - h * .17f, h * .008f, col("#FFE08A"))
        for (i in 0..18) {
            val t = i / 18f; val yy = by - h * .17f - t * h * .73f; val ww = w * .33f * (1 - t).pow(1.4f)
            circle(c, x - ww, yy, h * .008f, col("#FFE08A")); circle(c, x + ww, yy, h * .008f, col("#FFE08A"))
        }
        glow(c, x, by - h * .45f, h * .5f, gold, .3f)
    }

    private fun bodhiTree(c: Canvas, x: Float, by: Float, h: Float) {
        fill(col("#5D4037"))
        path.reset(); path.moveTo(x - h * .08f, by)
        path.quadTo(x - h * .04f, by - h * .3f, x - h * .03f, by - h * .45f); path.lineTo(x + h * .03f, by - h * .45f)
        path.quadTo(x + h * .04f, by - h * .3f, x + h * .08f, by); path.close(); c.drawPath(path, p)
        val r = Lcg(14)
        repeat(120) {
            val a = r.next() * 6.28f; val d = sqrt(r.next()) * h * .38f
            val lx = x + cos(a) * d * 1.2f; val ly = by - h * .62f + sin(a) * d * .7f; val rot = r.next() * 6.28f
            val g = if (r.next() < .5f) col("#2E7D32") else if (r.next() < .5f) col("#43A047") else col("#66BB6A")
            bodhiLeaf(c, lx, ly, h * .035f, rot, g)
        }
    }

    private fun cloud(c: Canvas, x: Float, y: Float, s: Float, color: Int) {
        fill(color); path.reset()
        for ((dx, dy, r) in listOf(Triple(0f, 0f, 1f), Triple(-.9f, .25f, .7f), Triple(.9f, .25f, .75f))) path.addCircle(x + dx * s, y + dy * s, r * s, Path.Direction.CW)
        c.drawPath(path, p)
    }

    fun thadingyut(c: Canvas, w: Float, h: Float) {
        val u = w / 360f
        vgrad(c, 0f, 0f, w, h, "#0B0D2E", "#2A1B5C", "#5B2A6E", "#1A1033")
        stars(c, w, h * .5f, 90, 3); moon(c, w * .78f, h * .14f, 24 * u)
        stroke(rgba(255, 220, 150, .6f), 1.2f * u)
        for ((y0, sag) in listOf(.2f to .07f, .28f to .1f)) { path.reset(); path.moveTo(0f, h * y0); path.quadTo(w / 2, h * (y0 + sag), w, h * y0); c.drawPath(path, p) }
        val cols = listOf("#E53935", "#FFB300", "#EC407A", "#FB8C00", "#8E24AA", "#43A047")
        for (i in 0 until 7) {
            val t = (i + .5f) / 7f; val yy = h * (.2f + .07f * 4 * t * (1 - t)) + 16 * u
            if (i % 2 == 1) starLantern(c, w * t, yy + 10 * u, 13 * u, col(cols[i % 6])) else lantern(c, w * t, yy + 14 * u, 12 * u, col(cols[i % 6]))
        }
        pagodaLit(c, w * .5f, h * .7f, h * .36f)
        for (i in 0 until 6) {
            val bx = i * w / 5 - 20 * u; val bw = 70 * u; val bh = h * (.08f + (i % 3) * .02f)
            fill(col("#140D2A")); c.drawRect(bx, h * .74f - bh, bx + bw, h * .74f, p)
            path.reset(); path.moveTo(bx - 6 * u, h * .74f - bh); path.lineTo(bx + bw / 2, h * .74f - bh - 26 * u); path.lineTo(bx + bw + 6 * u, h * .74f - bh); path.close(); c.drawPath(path, p)
            fill(rgba(255, 200, 100, .9f))
            for (k in 0 until 4) c.drawRect(bx + 10 * u + k * 15 * u, h * .74f - bh + 12 * u, bx + 16 * u + k * 15 * u, h * .74f - bh + 20 * u, p)
        }
        vgrad(c, 0f, h * .74f, w, h, "#2B1A44", "#120A24")
        for (row in 0 until 4) for (i in 0 until 9) oilLamp(c, w * (i + .5f + (row % 2) * .5f) / 9f, h * (.79f + row * .055f), (7 + row * 1.6f) * u)
    }

    fun tazaungdaing(c: Canvas, w: Float, h: Float) {
        val u = w / 360f
        vgrad(c, 0f, 0f, w, h, "#060A24", "#141A4A", "#3B2160", "#6E2C4F")
        stars(c, w, h * .6f, 110, 9); moon(c, w * .2f, h * .12f, 22 * u)
        val r = Lcg(6)
        val cols = listOf("#E53935" to "#FFCA28", "#FB8C00" to "#FFF59D", "#D81B60" to "#FFD54F", "#FFB300" to "#E65100", "#C62828" to "#FFE082")
        for (i in 0 until 9) {
            val s = (6 + r.next() * 16) * u; val (a, b) = cols[i % 5]
            val bx = w * (.08f + r.next() * .84f); val by = h * (.1f + r.next() * .45f)
            fireBalloon(c, bx, by, s, col(a), col(b))
        }
        fireBalloon(c, w * .55f, h * .42f, 40 * u, col("#E53935"), col("#FFCA28"))
        val sx = w * .55f; val sy = h * .42f + 52 * u
        repeat(40) {
            val a = PI * .2 + r.next() * PI * .6; val l = (10 + r.next() * 50) * u
            stroke(rgba(255, 200 + (r.next() * 55).toInt(), 120, .5f + r.next() * .5f), 1.2f * u)
            c.drawLine(sx, sy, sx + cos(a).toFloat() * l, sy + sin(a).toFloat() * l, p)
        }
        fill(col("#1B1235"))
        path.reset(); path.moveTo(0f, h * .78f); path.quadTo(w * .25f, h * .66f, w * .5f, h * .74f); path.quadTo(w * .8f, h * .82f, w, h * .7f)
        path.lineTo(w, h); path.lineTo(0f, h); path.close(); c.drawPath(path, p)
        ScenePainter.stupa(c, w * .22f, h * .73f, h * .1f, col("#120B26")); glow(c, w * .22f, h * .69f, 30 * u, gold, .35f)
        fill(col("#0D0820"))
        repeat(40) {
            val px = r.next() * w; val ph = (14 + r.next() * 10) * u
            c.drawCircle(px, h * .9f - ph, 4.5f * u, p)
            oval.set(px - 5 * u, h * .9f - ph + 3 * u, px + 5 * u, h * 1.0f + 3 * u); c.drawRoundRect(oval, 4 * u, 4 * u, p)
        }
    }

    fun kason(c: Canvas, w: Float, h: Float) {
        val u = w / 360f
        vgrad(c, 0f, 0f, w, h * .7f, "#FFB74D", "#FFE0A3", "#FFF6E0"); fill(col("#FFF6E0")); c.drawRect(0f, h * .7f, w, h, p)
        glow(c, w * .8f, h * .12f, w * .5f, Triple(255, 240, 180), .9f); circle(c, w * .8f, h * .12f, 28 * u, col("#FFFBEA"))
        fill(rgba(214, 150, 80, .35f))
        path.reset(); path.moveTo(0f, h * .62f); path.quadTo(w * .4f, h * .55f, w, h * .6f); path.lineTo(w, h * .7f); path.lineTo(0f, h * .7f); path.close(); c.drawPath(path, p)
        ScenePainter.stupa(c, w * .84f, h * .64f, h * .16f)
        vgrad(c, 0f, h * .66f, w, h, "#E9C38E", "#C99A5B")
        fill(col("#F5F1E6")); ellipse(c, w * .45f, h * .8f, w * .4f, h * .045f)
        fill(col("#D9CDB5")); c.drawRect(w * .05f, h * .8f, w * .85f, h * .83f, p)
        bodhiTree(c, w * .45f, h * .8f, h * .62f)
        stroke(rgba(120, 200, 255, .85f), 4 * u)
        path.reset(); path.moveTo(w * .78f, h * .72f); path.quadTo(w * .62f, h * .7f, w * .52f, h * .79f); c.drawPath(path, p)
        waterPot(c, w * .8f, h * .72f, 16 * u)
        for (i in 0 until 6) waterPot(c, w * (.1f + i * .16f), h * .92f, (12 + (i % 2) * 3) * u)
        val r = Lcg(4)
        repeat(14) { bodhiLeaf(c, r.next() * w, h * (.05f + r.next() * .5f), 6 * u, r.next() * 6, rgba(76, 140, 60, .75f)) }
    }

    fun waso(c: Canvas, w: Float, h: Float) {
        val u = w / 360f
        vgrad(c, 0f, 0f, w, h * .7f, "#5E7A8C", "#9FB8C4", "#DCE8E4")
        for ((fx, fy, s) in listOf(Triple(.2f, .1f, 50f), Triple(.65f, .07f, 60f), Triple(.9f, .16f, 40f), Triple(.4f, .2f, 36f))) cloud(c, w * fx, h * fy, s * u, rgba(80, 100, 115, .55f))
        fill(col("#6E8F6A"))
        path.reset(); path.moveTo(0f, h * .55f); path.quadTo(w * .5f, h * .48f, w, h * .55f); path.lineTo(w, h * .62f); path.lineTo(0f, h * .62f); path.close(); c.drawPath(path, p)
        val mx = w * .62f; val my = h * .58f
        fill(col("#6D3B1F")); c.drawRect(mx - 60 * u, my - 30 * u, mx + 60 * u, my, p)
        fill(col("#4A2511"))
        for (i in 0 until 4) {
            val tw = (150 - i * 32) * u; val th = 14 * u; val yy = my - 30 * u - i * 18 * u
            path.reset(); path.moveTo(mx - tw / 2, yy); path.quadTo(mx - tw * .32f, yy - th * .8f, mx - tw * .28f, yy - th)
            path.lineTo(mx + tw * .28f, yy - th); path.quadTo(mx + tw * .32f, yy - th * .8f, mx + tw / 2, yy); path.close(); c.drawPath(path, p)
        }
        ScenePainter.stupa(c, w * .2f, h * .6f, h * .14f)
        vgrad(c, 0f, h * .62f, w, h, "#7FAF6A", "#3F7A3A")
        stroke(rgba(200, 230, 170, .35f), 1.5f * u)
        for (i in 0 until 8) c.drawLine(0f, h * (.66f + i * .04f), w, h * (.64f + i * .045f), p)
        robeTray(c, w * .5f, h * .82f, 40 * u)
        wasoFlower(c, w * .14f, h * .82f, 34 * u, 2); wasoFlower(c, w * .86f, h * .84f, 30 * u, 5)
        wasoFlower(c, w * .3f, h * .93f, 24 * u, 8); wasoFlower(c, w * .72f, h * .94f, 26 * u, 9)
        val r = Lcg(8)
        stroke(rgba(230, 240, 255, .55f), 1.1f * u)
        repeat(110) { val x = r.next() * w; val y = r.next() * h; val l = (8 + r.next() * 12) * u; c.drawLine(x, y, x - l * .25f, y + l, p) }
    }

    fun htamane(c: Canvas, w: Float, h: Float) {
        val u = w / 360f
        vgrad(c, 0f, 0f, w, h * .7f, "#1A1A3A", "#4A2C5A", "#C8705A")
        stars(c, w, h * .4f, 50, 12); moon(c, w * .72f, h * .16f, 30 * u)
        fill(col("#2A1830"))
        path.reset(); path.moveTo(0f, h * .6f); path.quadTo(w * .3f, h * .52f, w * .55f, h * .58f); path.quadTo(w * .8f, h * .63f, w, h * .56f)
        path.lineTo(w, h * .7f); path.lineTo(0f, h * .7f); path.close(); c.drawPath(path, p)
        ScenePainter.stupa(c, w * .3f, h * .6f, h * .16f); glow(c, w * .3f, h * .52f, 40 * u, gold, .3f)
        vgrad(c, 0f, h * .66f, w, h, "#6B4226", "#3A2314")
        htamaneWok(c, w * .5f, h * .8f, 70 * u)
        val r = Lcg(5)
        repeat(40) {
            val x = w * .5f + (r.next() - .5f) * 160 * u; val y = h * (.45f + r.next() * .3f); val s = (1 + r.next() * 2) * u
            circle(c, x, y, s, rgba(255, 150 + (r.next() * 100).toInt(), 60, .4f + r.next() * .6f))
        }
        for ((fx, fy, cl) in listOf(Triple(.12f, .9f, "#FFF3D6"), Triple(.88f, .9f, "#FFFDF5"), Triple(.18f, .78f, "#D8A55A"), Triple(.84f, .76f, "#E8C27A"))) {
            fill(col("#8D6E63")); ellipse(c, w * fx, h * fy, 26 * u, 9 * u)
            fill(col(cl)); ellipse(c, w * fx, h * fy - 3 * u, 21 * u, 6 * u)
        }
    }

    enum class Emoji(val label: String) {
        OIL_LAMP("ဆီမီး"), LANTERN("မီးအိမ်"), STAR_LANTERN("ကြယ်မီးအိမ်"), FIRE_BALLOON("မီးပုံးပျံ"), FULL_MOON("လပြည့်"),
        BODHI_LEAF("ညောင်ရွက်"), WATER_POT("ရေအိုး"), WASO_FLOWER("ဝါဆိုပန်း"), ROBE("ဝါဆိုသင်္ကန်း"), HTAMANE("ထမနဲ"),
    }

    fun emoji(c: Canvas, e: Emoji, s: Float) {
        when (e) {
            Emoji.OIL_LAMP -> oilLamp(c, s / 2, s * .7f, s * .3f)
            Emoji.LANTERN -> lantern(c, s / 2, s * .48f, s * .28f, col("#E53935"))
            Emoji.STAR_LANTERN -> starLantern(c, s / 2, s / 2, s * .38f, col("#FFB300"))
            Emoji.FIRE_BALLOON -> fireBalloon(c, s / 2, s * .45f, s * .3f, col("#E53935"), col("#FFCA28"))
            Emoji.FULL_MOON -> moon(c, s / 2, s / 2, s * .3f)
            Emoji.BODHI_LEAF -> bodhiLeaf(c, s / 2, s * .42f, s * .3f, .3f, col("#43A047"))
            Emoji.WATER_POT -> { waterPot(c, s / 2, s * .58f, s * .3f); bodhiLeaf(c, s * .62f, s * .2f, s * .1f, .6f, col("#43A047")) }
            Emoji.WASO_FLOWER -> wasoFlower(c, s / 2, s * .5f, s * .5f, 4)
            Emoji.ROBE -> robeTray(c, s / 2, s * .55f, s * .32f)
            Emoji.HTAMANE -> htamaneWok(c, s / 2, s * .55f, s * .3f)
        }
        p.shader = null
    }

    enum class Particles { THINGYAN, RISE, LIGHTS, LEAVES, RAIN, SPARKS }

    fun particles(c: Canvas, kind: Particles, w: Float, h: Float, t: Float) {
        val u = w / 360f
        val r = Lcg(7)
        for (i in 0 until 28) {
            val x0 = r.next() * w; val sp = (.05f + r.next() * .1f) * h; val st = r.next() * h
            val sw = sin((t + i) * 1.5f) * 8 * u
            val down = ((st + t * sp) % (h * 1.1f)) - h * .05f
            val up = h - down
            when (kind) {
                Particles.THINGYAN ->
                    if (i % 3 == 0) ThingyanPainter.padauk(c, x0 + sw, down, 9 * u, i)
                    else ThingyanPainter.drop(c, x0 + sw, down, (2.5f + (i % 4)) * u, Color.argb(210, 255, 255, 255))
                Particles.RISE ->
                    if (i % 4 == 0) fireBalloon(c, x0 + sw, up, (5 + (i % 3) * 2) * u, col("#E53935"), col("#FFCA28"))
                    else circle(c, x0 + sw, up, (1.5f + i % 3) * u, rgba(255, 200, 100, .85f))
                Particles.LIGHTS -> { glow(c, x0 + sw, up, (6 + (i % 4) * 2) * u, gold, .8f); circle(c, x0 + sw, up, 1.6f * u, col("#FFF3C4")) }
                Particles.LEAVES -> bodhiLeaf(c, x0 + sw * 2, down, (5 + i % 3) * u, t + i, rgba(56, 142, 60, .85f))
                Particles.RAIN -> {
                    val y = ((st + t * h * .6f) % (h * 1.1f)) - h * .05f
                    stroke(rgba(230, 240, 255, .7f), 1.2f * u); c.drawLine(x0, y, x0 - 4 * u, y + 16 * u, p)
                    if (i % 5 == 0) wasoFlower(c, x0 + sw, down, 8 * u, i)
                }
                Particles.SPARKS -> circle(c, x0 + sw, up, (1.2f + i % 3) * u, rgba(255, (150 + i * 4).coerceAtMost(255), 60, .9f))
            }
        }
        p.shader = null
    }
}
