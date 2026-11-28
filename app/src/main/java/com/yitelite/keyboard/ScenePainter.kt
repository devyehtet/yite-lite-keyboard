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
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class Lcg(seed: Int) {
    private var s: Long = (seed.toLong() and 0xffffffffL).let { if (it == 0L) 1L else it }
    fun next(): Float {
        s = (s * 1664525L + 1013904223L) and 0xffffffffL
        return (s.toDouble() / 4294967296.0).toFloat()
    }
}

object ScenePainter {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val oval = RectF()

    fun col(hex: String) = Color.parseColor(hex)
    private fun rgba(r: Int, g: Int, b: Int, a: Float) = Color.argb((a * 255).toInt().coerceIn(0, 255), r, g, b)

    private fun solid(color: Int) {
        p.shader = null
        p.style = Paint.Style.FILL
        p.color = color
    }

    private fun shaded(shader: Shader) {
        p.style = Paint.Style.FILL
        p.color = Color.BLACK
        p.shader = shader
    }

    private fun strokeStyle(color: Int, width: Float) {
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND
        p.strokeWidth = width
        p.color = color
    }

    private fun vgrad(y0: Float, y1: Float, vararg hex: String): Shader =
        LinearGradient(0f, y0, 0f, y1, hex.map { col(it) }.toIntArray(), null, Shader.TileMode.CLAMP)

    private fun rect(c: Canvas, x: Float, y: Float, w: Float, h: Float, color: Int) {
        solid(color); c.drawRect(x, y, x + w, y + h, p)
    }

    private fun rect(c: Canvas, x: Float, y: Float, w: Float, h: Float, shader: Shader) {
        shaded(shader); c.drawRect(x, y, x + w, y + h, p); p.shader = null
    }

    private fun circle(c: Canvas, x: Float, y: Float, r: Float, color: Int) {
        solid(color); c.drawCircle(x, y, r, p)
    }

    private fun glow(c: Canvas, x: Float, y: Float, r: Float, color: Int) {
        shaded(RadialGradient(x, y, r, intArrayOf(color, color and 0x00FFFFFF), null, Shader.TileMode.CLAMP))
        c.drawCircle(x, y, r, p)
        p.shader = null
    }

    private fun gold(cx: Float, w: Float): Shader = LinearGradient(
        cx - w / 2f, 0f, cx + w / 2f, 0f,
        intArrayOf(col("#9C6B12"), col("#FFD966"), col("#FFE9A3"), col("#A8741A")),
        floatArrayOf(0f, .35f, .55f, 1f), Shader.TileMode.CLAMP,
    )

    fun stupa(c: Canvas, cx: Float, by: Float, h: Float, color: Int? = null) {
        val w = h * .62f
        if (color == null) shaded(gold(cx, w)) else solid(color)
        var y = by
        for ((fw, fh) in listOf(1f to .06f, .86f to .055f, .74f to .05f)) {
            c.drawRect(cx - w * fw / 2f, y - h * fh, cx + w * fw / 2f, y, p)
            y -= h * fh
        }
        val y0 = y
        path.reset()
        path.moveTo(cx - .33f * w, y0)
        path.cubicTo(cx - .34f * w, y0 - .16f * h, cx - .16f * w, y0 - .27f * h, cx - .1f * w, y0 - .32f * h)
        path.lineTo(cx + .1f * w, y0 - .32f * h)
        path.cubicTo(cx + .16f * w, y0 - .27f * h, cx + .34f * w, y0 - .16f * h, cx + .33f * w, y0)
        path.close()
        c.drawPath(path, p)
        var ry = y0 - .32f * h
        for (rw in listOf(.2f, .17f, .14f, .12f)) {
            c.drawRect(cx - rw * w / 2f, ry - .025f * h, cx + rw * w / 2f, ry, p)
            ry -= .028f * h
        }
        path.reset()
        path.moveTo(cx - .07f * w, ry)
        path.quadTo(cx - .05f * w, ry - .2f * h, cx, by - .9f * h)
        path.quadTo(cx + .05f * w, ry - .2f * h, cx + .07f * w, ry)
        path.close()
        c.drawPath(path, p)
        path.reset()
        path.moveTo(cx - .06f * w, by - .885f * h)
        path.lineTo(cx, by - .93f * h)
        path.lineTo(cx + .06f * w, by - .885f * h)
        path.close()
        c.drawPath(path, p)
        c.drawRect(cx - h * .004f, by - h, cx + h * .004f, by - h * .92f, p)
        c.drawCircle(cx, by - h, h * .012f, p)
        p.shader = null
    }

    private fun temple(c: Canvas, cx: Float, by: Float, h: Float, fill: Int, door: Int? = null) {
        val w = h * 1.05f
        solid(fill)
        c.drawRect(cx - w / 2f, by - .26f * h, cx + w / 2f, by, p)
        c.drawRect(cx - .4f * w, by - .4f * h, cx + .4f * w, by - .26f * h, p)
        c.drawRect(cx - .3f * w, by - .5f * h, cx + .3f * w, by - .4f * h, p)
        for ((fx, fy) in listOf(-.5f to .26f, .5f to .26f, -.4f to .4f, .4f to .4f)) {
            path.reset()
            path.moveTo(cx + fx * w - .04f * w, by - fy * h)
            path.lineTo(cx + fx * w, by - fy * h - .1f * h)
            path.lineTo(cx + fx * w + .04f * w, by - fy * h)
            path.close()
            c.drawPath(path, p)
        }
        path.reset()
        path.moveTo(cx - .2f * w, by - .5f * h)
        path.quadTo(cx - .17f * w, by - .78f * h, cx - .04f * w, by - .9f * h)
        path.lineTo(cx, by - h)
        path.lineTo(cx + .04f * w, by - .9f * h)
        path.quadTo(cx + .17f * w, by - .78f * h, cx + .2f * w, by - .5f * h)
        path.close()
        c.drawPath(path, p)
        if (door != null) {
            solid(door)
            path.reset()
            path.moveTo(cx - .07f * w, by)
            path.lineTo(cx - .07f * w, by - .14f * h)
            path.quadTo(cx, by - .24f * h, cx + .07f * w, by - .14f * h)
            path.lineTo(cx + .07f * w, by)
            path.close()
            c.drawPath(path, p)
            for (fx in listOf(-.3f, .3f)) c.drawRect(cx + fx * w - .025f * w, by - .17f * h, cx + fx * w + .025f * w, by - .09f * h, p)
        }
    }

    private fun pyatthat(c: Canvas, cx: Float, by: Float, h: Float, roof: Int, wall: Int) {
        val w = h * .8f
        solid(wall)
        c.drawRect(cx - .32f * w, by - .22f * h, cx + .32f * w, by, p)
        var y = by - .22f * h
        for (i in 0 until 7) {
            val tw = w * (1f - i * .12f)
            val th = .085f * h
            solid(roof)
            path.reset()
            path.moveTo(cx - tw / 2f, y)
            path.quadTo(cx - tw * .3f, y - th * .6f, cx - tw * .28f, y - th)
            path.lineTo(cx + tw * .28f, y - th)
            path.quadTo(cx + tw * .3f, y - th * .6f, cx + tw / 2f, y)
            path.close()
            c.drawPath(path, p)
            solid(wall)
            c.drawRect(cx - tw * .22f, y - th - .02f * h, cx + tw * .22f, y - th, p)
            y -= th + .02f * h
        }
        solid(roof)
        path.reset()
        path.moveTo(cx - .04f * w, y)
        path.lineTo(cx, by - h)
        path.lineTo(cx + .04f * w, y)
        path.close()
        c.drawPath(path, p)
    }

    fun balloon(c: Canvas, x: Float, y: Float, r: Float, a: Int, b: Int) {
        path.reset()
        path.moveTo(x - r * .55f, y + r * .7f)
        path.cubicTo(x - r * 1.25f, y + r * .1f, x - r, y - r * 1.1f, x, y - r * 1.05f)
        path.cubicTo(x + r, y - r * 1.1f, x + r * 1.25f, y + r * .1f, x + r * .55f, y + r * .7f)
        path.close()
        solid(a)
        c.drawPath(path, p)
        c.save()
        c.clipPath(path)
        solid(b)
        for (i in listOf(-2, 0, 2)) c.drawRect(x + i * r * .3f - r * .15f, y - r * 1.2f, x + i * r * .3f + r * .15f, y + r * .8f, p)
        c.restore()
        strokeStyle(rgba(60, 40, 30, .6f), max(.6f, r * .04f))
        c.drawLine(x - r * .5f, y + r * .72f, x - r * .18f, y + r * 1.05f, p)
        c.drawLine(x + r * .5f, y + r * .72f, x + r * .18f, y + r * 1.05f, p)
        rect(c, x - r * .2f, y + r * 1.03f, r * .4f, r * .26f, col("#6D4C41"))
    }

    private fun hills(c: Canvas, w: Float, baseY: Float, amp: Float, seed: Int, fill: Int, bottom: Float) {
        val r = Lcg(seed)
        solid(fill)
        path.reset()
        path.moveTo(0f, bottom)
        var x = 0f
        path.lineTo(0f, baseY - r.next() * amp)
        while (x < w) {
            val nx = x + w * (.15f + r.next() * .2f)
            path.quadTo((x + nx) / 2f, baseY - amp - r.next() * amp * .6f, nx, baseY - r.next() * amp)
            x = nx
        }
        path.lineTo(w, bottom)
        path.close()
        c.drawPath(path, p)
    }

    private fun stars(c: Canvas, w: Float, h: Float, n: Int, seed: Int, alpha: Float = 1f) {
        val r = Lcg(seed)
        repeat(n) {
            val x = r.next() * w
            val y = r.next() * h
            val size = (r.next() * 1.3f + .3f) * w / 360f
            circle(c, x, y, size, rgba(255, 255, 255, alpha * (.3f + r.next() * .7f)))
        }
    }

    private fun birds(c: Canvas, list: List<Triple<Float, Float, Float>>, color: Int, u: Float) {
        strokeStyle(color, 1.4f * u)
        for ((x, y, s) in list) {
            path.reset()
            path.moveTo(x - s, y - s * .4f)
            path.quadTo(x - s * .4f, y - s * .5f, x, y)
            path.quadTo(x + s * .4f, y - s * .5f, x + s, y - s * .4f)
            c.drawPath(path, p)
        }
    }

    fun cloud(c: Canvas, x: Float, y: Float, s: Float, color: Int) {
        solid(color)
        path.reset()
        for ((dx, dy, r) in listOf(Triple(0f, 0f, 1f), Triple(-.9f, .25f, .7f), Triple(.9f, .25f, .75f), Triple(-.4f, .35f, .7f), Triple(.45f, .4f, .65f))) {
            path.addCircle(x + dx * s, y + dy * s, r * s, Path.Direction.CW)
        }
        c.drawPath(path, p)
    }

    private fun palm(c: Canvas, x: Float, by: Float, h: Float, color: Int) {
        strokeStyle(color, h * .04f)
        path.reset()
        path.moveTo(x, by)
        path.quadTo(x + h * .08f, by - h * .5f, x + h * .03f, by - h)
        c.drawPath(path, p)
        val tx = x + h * .03f
        val ty = by - h
        solid(color)
        for (a in listOf(-150, -110, -60, -20, 20, 200)) {
            val rad = a * PI / 180.0
            val ex = tx + cos(rad).toFloat() * h * .38f
            val ey = ty + sin(rad).toFloat() * h * .38f + h * .12f
            path.reset()
            path.moveTo(tx, ty)
            path.quadTo((tx + ex) / 2f, min(ty, ey) - h * .12f, ex, ey)
            path.quadTo((tx + ex) / 2f, min(ty, ey) - h * .02f, tx, ty)
            path.close()
            c.drawPath(path, p)
        }
    }

    private fun reflect(c: Canvas, w: Float, h: Float, y: Float, alpha: Float, scene: () -> Unit) {
        c.saveLayerAlpha(0f, y, w, h, (alpha * 255).toInt())
        c.clipRect(0f, y, w, h)
        c.translate(0f, 2 * y)
        c.scale(1f, -1f)
        scene()
        c.restore()
    }

    private fun ripples(c: Canvas, w: Float, y0: Float, y1: Float, seed: Int, color: Int, u: Float) {
        val r = Lcg(seed)
        strokeStyle(color, 1.2f * u)
        repeat(40) {
            val y = y0 + r.next() * (y1 - y0)
            val x = r.next() * w
            val l = (10f + r.next() * 40f) * u
            c.drawLine(x, y, x + l, y, p)
        }
    }

    fun shwedagon(c: Canvas, w: Float, h: Float) {
        val u = w / 360f
        rect(c, 0f, 0f, w, h, vgrad(0f, h * .75f, "#241645", "#6B2D5C", "#E8635A", "#FFC371"))
        stars(c, w, h * .3f, 40, 7, .6f)
        glow(c, w * .5f, h * .5f, w * .55f, rgba(255, 214, 140, .55f))
        circle(c, w * .5f, h * .5f, w * .22f, rgba(255, 226, 154, .55f))
        val scene = {
            hills(c, w, h * .7f, h * .04f, 3, col("#3B2140"), h * .78f)
            stupa(c, w * .5f, h * .7f, h * .42f)
            for ((fx, fh) in listOf(.2f to .1f, .32f to .13f, .68f to .13f, .8f to .1f, .09f to .07f, .91f to .07f)) {
                stupa(c, w * fx, h * .7f, h * fh)
            }
            palm(c, w * .05f, h * .78f, h * .16f, col("#1E1230"))
            palm(c, w * .93f, h * .78f, h * .13f, col("#1E1230"))
        }
        scene()
        rect(c, 0f, h * .78f, w, h * .22f, vgrad(h * .78f, h, "#5A3360", "#1B1030"))
        reflect(c, w, h, h * .78f, .3f, scene)
        ripples(c, w, h * .8f, h, 11, rgba(255, 220, 160, .35f), u)
        birds(c, listOf(Triple(w * .25f, h * .25f, 9 * u), Triple(w * .3f, h * .22f, 6 * u), Triple(w * .74f, h * .3f, 7 * u)), rgba(30, 15, 40, .8f), u)
    }

    fun bagan(c: Canvas, w: Float, h: Float) {
        val u = w / 360f
        rect(c, 0f, 0f, w, h, vgrad(0f, h * .78f, "#8EC5E8", "#F6C7B6", "#FBD38D"))
        glow(c, w * .7f, h * .66f, w * .45f, rgba(255, 240, 190, .9f))
        val r = Lcg(21)
        val balloons = listOf(
            listOf(.2f, .26f, 22f, "#E53935", "#FFCA28"), listOf(.72f, .22f, 16f, "#FB8C00", "#FFF59D"),
            listOf(.5f, .32f, 28f, "#D84315", "#FFB300"), listOf(.85f, .3f, 12f, "#C62828", "#FFE082"),
            listOf(.3f, .44f, 10f, "#EF6C00", "#FFF176"), listOf(.12f, .36f, 8f, "#E64A19", "#FFE0B2"),
        )
        for (b in balloons) {
            balloon(c, w * (b[0] as Float), h * (b[1] as Float), (b[2] as Float) * u, col(b[3] as String), col(b[4] as String))
        }
        hills(c, w, h * .7f, h * .02f, 5, rgba(160, 130, 160, .6f), h)
        for (i in 0 until 9) temple(c, w * (i / 8f) + r.next() * 20 * u, h * .705f, h * (.04f + r.next() * .04f), rgba(140, 100, 130, .7f))
        rect(c, 0f, h * .7f, w, h * .03f, rgba(255, 235, 210, .5f))
        for (i in 0 until 6) temple(c, w * (.08f + i * .18f) + r.next() * 14 * u, h * .76f, h * (.06f + r.next() * .05f), col("#9A5B4F"))
        temple(c, w * .32f, h * .86f, h * .26f, col("#B5654A"), col("#6B2E22"))
        rect(c, 0f, h * .855f, w, h * .145f, vgrad(h * .855f, h, "#8D5A3B", "#4E2E1F"))
        for ((fx, fy, s) in listOf(Triple(.8f, .9f, 40f), Triple(.06f, .88f, 30f), Triple(.62f, .95f, 34f))) {
            rect(c, w * fx - 1.5f * u, h * fy - s * .5f * u, 3 * u, s * .5f * u, col("#3E4F2A"))
            cloud(c, w * fx, h * fy - s * .6f * u, s * .35f * u, col("#4F6B34"))
        }
        birds(c, listOf(Triple(w * .6f, h * .5f, 6 * u), Triple(w * .64f, h * .48f, 4 * u)), rgba(80, 50, 50, .7f), u)
    }

    fun mandalay(c: Canvas, w: Float, h: Float) {
        val u = w / 360f
        rect(c, 0f, 0f, w, h, vgrad(0f, h * .72f, "#0D1638", "#2E2F6B", "#9A5A8A", "#F29E6B"))
        stars(c, w, h * .45f, 90, 13)
        circle(c, w * .8f, h * .24f, 22 * u, col("#FFF3C4"))
        circle(c, w * .8f + 9 * u, h * .24f - 5 * u, 20 * u, col("#2A2B63"))
        val scene = {
            solid(col("#2A2350"))
            path.reset()
            path.moveTo(0f, h * .62f)
            path.quadTo(w * .25f, h * .62f, w * .42f, h * .5f)
            path.quadTo(w * .55f, h * .44f, w * .7f, h * .55f)
            path.quadTo(w * .85f, h * .62f, w, h * .6f)
            path.lineTo(w, h * .7f)
            path.lineTo(0f, h * .7f)
            path.close()
            c.drawPath(path, p)
            glow(c, w * .52f, h * .43f, 30 * u, rgba(255, 215, 120, .7f))
            stupa(c, w * .52f, h * .455f, h * .06f)
            rect(c, 0f, h * .655f, w, h * .05f, col("#7A2B2B"))
            var x = 0f
            while (x < w) { rect(c, x, h * .645f, 7 * u, h * .012f, col("#7A2B2B")); x += 12 * u }
            pyatthat(c, w * .5f, h * .66f, h * .2f, col("#3B1F1A"), col("#B23A3A"))
            pyatthat(c, w * .12f, h * .66f, h * .08f, col("#3B1F1A"), col("#B23A3A"))
            pyatthat(c, w * .88f, h * .66f, h * .08f, col("#3B1F1A"), col("#B23A3A"))
            var lx = w * .04f
            while (lx < w) { glow(c, lx, h * .68f, 7 * u, rgba(255, 200, 100, .9f)); lx += w * .08f }
        }
        scene()
        rect(c, 0f, h * .705f, w, h * .295f, vgrad(h * .705f, h, "#3A3A72", "#0D1638"))
        reflect(c, w, h, h * .705f, .35f, scene)
        ripples(c, w, h * .72f, h, 17, rgba(255, 210, 150, .3f), u)
    }

    fun inle(c: Canvas, w: Float, h: Float) {
        val u = w / 360f
        rect(c, 0f, 0f, w, h, vgrad(0f, h * .6f, "#7CC8F0", "#CDEBF7", "#FFF1D0"))
        glow(c, w * .3f, h * .5f, w * .4f, rgba(255, 240, 200, .9f))
        circle(c, w * .3f, h * .5f, 26 * u, col("#FFF6DC"))
        cloud(c, w * .7f, h * .18f, 22 * u, rgba(255, 255, 255, .85f))
        cloud(c, w * .2f, h * .26f, 16 * u, rgba(255, 255, 255, .75f))
        hills(c, w, h * .5f, h * .06f, 9, col("#9DB4C8"), h * .6f)
        hills(c, w, h * .56f, h * .04f, 4, col("#6F8BA6"), h * .6f)
        val dark = col("#2B2420")
        val scene = {
            for (fx in listOf(.06f, .16f)) {
                val fy = .6f
                for (i in 0 until 4) rect(c, w * fx + i * 8 * u, h * fy - 4 * u, 2 * u, 14 * u, col("#6B4A35"))
                rect(c, w * fx - 4 * u, h * fy - 22 * u, 34 * u, 18 * u, col("#8A6448"))
                solid(col("#4E342E"))
                path.reset()
                path.moveTo(w * fx - 8 * u, h * fy - 22 * u)
                path.lineTo(w * fx + 13 * u, h * fy - 38 * u)
                path.lineTo(w * fx + 34 * u, h * fy - 22 * u)
                path.close()
                c.drawPath(path, p)
            }
            val bx = w * .6f
            val by = h * .7f
            solid(dark)
            path.reset()
            path.moveTo(bx - 70 * u, by - 4 * u)
            path.quadTo(bx, by + 8 * u, bx + 70 * u, by - 6 * u)
            path.lineTo(bx + 66 * u, by)
            path.quadTo(bx, by + 10 * u, bx - 66 * u, by)
            path.close()
            c.drawPath(path, p)
            val fx = bx + 30 * u
            val fy = by - 2 * u
            strokeStyle(dark, 3 * u)
            path.reset()
            path.moveTo(fx, fy); path.lineTo(fx + 2 * u, fy - 34 * u); path.lineTo(fx - 2 * u, fy - 60 * u)
            c.drawPath(path, p)
            path.reset()
            path.moveTo(fx + 2 * u, fy - 34 * u); path.lineTo(fx + 16 * u, fy - 26 * u); path.lineTo(fx + 6 * u, fy - 16 * u)
            c.drawPath(path, p)
            c.drawLine(fx - 2 * u, fy - 50 * u, fx - 20 * u, fy - 40 * u, p)
            circle(c, fx - 2 * u, fy - 66 * u, 6 * u, dark)
            strokeStyle(dark, 2 * u)
            c.drawLine(fx + 10 * u, fy - 80 * u, fx + 14 * u, fy + 8 * u, p)
            path.reset()
            path.moveTo(fx - 26 * u, fy - 74 * u); path.lineTo(fx - 50 * u, fy); path.lineTo(fx - 10 * u, fy); path.close()
            c.drawPath(path, p)
            strokeStyle(rgba(43, 36, 32, .7f), .8f * u)
            for (i in 1 until 6) c.drawLine(fx - 26 * u, fy - 74 * u, fx - 50 * u + i * 40f / 6f * u, fy, p)
            for (i in 1 until 5) {
                val t = i / 5f
                c.drawLine(fx - 26 * u - 24 * u * t, fy - 74 * u + 74 * u * t, fx - 26 * u + 16 * u * t, fy - 74 * u + 74 * u * t, p)
            }
        }
        rect(c, 0f, h * .6f, w, h * .4f, vgrad(h * .6f, h, "#9FD3E6", "#3A86A8", "#164E6E"))
        for ((fx, fy, fw) in listOf(Triple(.05f, .78f, .3f), Triple(.55f, .86f, .4f), Triple(.2f, .93f, .25f))) {
            solid(rgba(70, 120, 60, .75f))
            oval.set(w * fx, h * fy - 5 * u, w * fx + w * fw, h * fy + 5 * u)
            c.drawOval(oval, p)
            for (i in 0 until 8) circle(c, w * fx + i * w * fw / 8f + 6 * u, h * fy - 3 * u, 4 * u, if (i % 3 != 0) col("#5E9B4B") else col("#F48FB1"))
        }
        scene()
        reflect(c, w, h, h * .705f, .25f, scene)
        ripples(c, w, h * .62f, h, 23, rgba(255, 255, 255, .45f), u)
        birds(c, listOf(Triple(w * .55f, h * .3f, 7 * u), Triple(w * .6f, h * .27f, 5 * u), Triple(w * .66f, h * .31f, 6 * u)), rgba(40, 60, 80, .7f), u)
    }

    fun goldenRock(c: Canvas, w: Float, h: Float) {
        val u = w / 360f
        rect(c, 0f, 0f, w, h, vgrad(0f, h * .7f, "#3B2A78", "#8E5BB5", "#F2A7C3", "#FFD9C7"))
        stars(c, w, h * .25f, 30, 31, .7f)
        cloud(c, w * .2f, h * .2f, 20 * u, rgba(255, 255, 255, .3f))
        cloud(c, w * .82f, h * .28f, 16 * u, rgba(255, 255, 255, .3f))
        solid(col("#4A3266"))
        path.reset()
        path.moveTo(0f, h); path.lineTo(0f, h * .74f)
        path.quadTo(w * .25f, h * .67f, w * .44f, h * .625f)
        path.lineTo(w * .68f, h * .615f)
        path.quadTo(w * .74f, h * .7f, w * .82f, h)
        path.close()
        c.drawPath(path, p)
        solid(col("#5E4282"))
        path.reset()
        path.moveTo(w * .44f, h * .625f); path.lineTo(w * .68f, h * .615f)
        path.quadTo(w * .6f, h * .66f, w * .4f, h * .66f)
        path.close()
        c.drawPath(path, p)
        val rr = w * .17f
        val rx = w * .57f
        val ry = h * .617f - rr * .78f
        glow(c, rx, ry, w * .4f, rgba(255, 215, 120, .6f))
        c.save()
        c.translate(rx, ry)
        c.rotate(-11.5f)
        shaded(RadialGradient(-rr * .3f, -rr * .4f, rr * 1.1f,
            intArrayOf(col("#FFF0A8"), col("#F2B829"), col("#9A6410")), floatArrayOf(0f, .5f, 1f), Shader.TileMode.CLAMP))
        oval.set(-rr, -rr * .82f, rr, rr * .82f)
        c.drawOval(oval, p)
        p.shader = null
        c.restore()
        stupa(c, rx - 4 * u, ry - rr * .72f, h * .09f)
        for (i in 0 until 5) {
            cloud(c, w * (i * .25f), h * (.84f + (i % 2) * .03f), 44 * u,
                if (i % 2 == 1) rgba(255, 230, 240, .9f) else rgba(255, 245, 250, .95f))
        }
        rect(c, 0f, h * .88f, w, h * .12f, rgba(255, 240, 246, .95f))
    }

    fun yangonNight(c: Canvas, w: Float, h: Float) {
        val u = w / 360f
        rect(c, 0f, 0f, w, h, vgrad(0f, h, "#070B22", "#17204F", "#3A2A63", "#151633"))
        stars(c, w, h * .5f, 120, 41)
        val r = Lcg(44)
        var x = 0f
        while (x < w) {
            val bw = (24f + r.next() * 40f) * u
            val bh = h * (.12f + r.next() * .22f)
            val top = h * .74f - bh
            rect(c, x, top, bw - 2 * u, bh, if (r.next() < .5f) col("#1F2552") else col("#262C5E"))
            var wy = top + 8 * u
            while (wy < h * .72f) {
                var wx = x + 4 * u
                while (wx < x + bw - 8 * u) {
                    if (r.next() < .45f) {
                        rect(c, wx, wy, 4 * u, 5 * u, if (r.next() < .7f) rgba(255, 214, 120, .9f) else rgba(170, 220, 255, .8f))
                    }
                    wx += 8 * u
                }
                wy += 9 * u
            }
            x += bw
        }
        glow(c, w * .5f, h * .62f, w * .4f, rgba(255, 200, 90, .55f))
        stupa(c, w * .5f, h * .76f, h * .3f)
        rect(c, 0f, h * .755f, w, h * .245f, vgrad(h * .755f, h, "#232448", "#0A0C20"))
        for (i in 0 until 14) {
            val y = h * (.8f + i * .013f)
            val red = i % 2 == 1
            strokeStyle(if (red) rgba(255, 80, 80, .5f + r.next() * .4f) else rgba(255, 240, 200, .5f + r.next() * .4f), (1f + r.next() * 1.6f) * u)
            path.reset()
            path.moveTo(-10f, y + 20 * u)
            path.cubicTo(w * .3f, y - 16 * u, w * .7f, y - 16 * u, w + 10f, y + 20 * u)
            c.drawPath(path, p)
        }
    }
}
