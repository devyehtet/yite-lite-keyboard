package com.yitelite.keyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.graphics.ColorUtils
import kotlin.math.max
import kotlin.random.Random

object FlowerPainter {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val oval = RectF()

    fun paintGradient(c: Canvas, t: FlowerTheme, w: Int, h: Int) {
        paint.style = Paint.Style.FILL
        paint.color = t.bgTop
        paint.shader = LinearGradient(0f, 0f, w * 0.3f, h.toFloat(), t.bgTop, t.bgBottom, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null
    }

    fun paintField(c: Canvas, t: FlowerTheme, w: Int, h: Int, unit: Float) {
        paintGradient(c, t, w, h)
        if (t.style == FlowerStyle.NONE) return
        val rnd = Random(t.id.hashCode())
        val cell = 72f * unit
        var y = -cell * 0.2f
        var row = 0
        while (y < h + cell * 0.5f) {
            var x = if (row % 2 == 0) -cell * 0.2f else cell * 0.3f
            while (x < w + cell * 0.5f) {
                val roll = rnd.nextFloat()
                val cx = x + (rnd.nextFloat() - 0.5f) * cell * 0.7f
                val cy = y + (rnd.nextFloat() - 0.5f) * cell * 0.7f
                if (roll < 0.6f) {
                    val r = (13f + rnd.nextFloat() * 19f) * unit
                    val color = t.petals[rnd.nextInt(t.petals.size)]
                    val rot = rnd.nextFloat() * 360f
                    val alpha = 140 + rnd.nextInt(116)
                    val leafy = t.style != FlowerStyle.LAVENDER && t.style != FlowerStyle.TULIP
                    if (leafy && rnd.nextFloat() < 0.65f) drawLeaf(c, cx, cy, r, rot + 30f, t.leaf, alpha)
                    drawFlower(c, t, cx, cy, r, rot, color, alpha)
                } else if (roll < 0.85f) {
                    val r = (3f + rnd.nextFloat() * 4f) * unit
                    val color = t.petals[rnd.nextInt(t.petals.size)]
                    c.save()
                    c.translate(cx, cy)
                    c.rotate(rnd.nextFloat() * 360f)
                    fill(color, 90 + rnd.nextInt(70))
                    oval.set(-0.5f * r, -r, 0.5f * r, r)
                    c.drawOval(oval, paint)
                    c.restore()
                }
                x += cell
            }
            y += cell * 0.8f
            row++
        }
    }

    private fun fill(color: Int, alpha: Int) {
        paint.style = Paint.Style.FILL
        paint.color = color
        paint.alpha = alpha
    }

    private fun stroke(color: Int, alpha: Int, width: Float) {
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = width
        paint.color = color
        paint.alpha = alpha
    }

    private fun lighten(color: Int, f: Float) = ColorUtils.blendARGB(color, Color.WHITE, f)
    private fun darken(color: Int, f: Float) = ColorUtils.blendARGB(color, Color.BLACK, f)

    internal fun drawLeaf(c: Canvas, cx: Float, cy: Float, r: Float, rot: Float, leaf: Int, a: Int) {
        c.save()
        c.translate(cx, cy)
        c.rotate(rot)
        fill(leaf, (a * 0.85f).toInt())
        oval.set(0.25f * r, -0.2f * r, 1.25f * r, 0.2f * r)
        c.drawOval(oval, paint)
        stroke(lighten(leaf, 0.3f), a, 0.04f * r)
        c.drawLine(0.3f * r, 0f, 1.15f * r, 0f, paint)
        c.restore()
    }

    internal fun drawFlower(c: Canvas, t: FlowerTheme, cx: Float, cy: Float, r: Float, rotation: Float, color: Int, a: Int) {
        c.save()
        c.translate(cx, cy)
        val upright = t.style == FlowerStyle.LAVENDER || t.style == FlowerStyle.TULIP || t.style == FlowerStyle.LOTUS
        c.rotate(if (upright) (rotation % 50f) - 25f else rotation)
        when (t.style) {
            FlowerStyle.FIVE_PETAL -> fivePetal(c, r, color, t.center, a)
            FlowerStyle.DAISY -> daisy(c, r, color, t.center, a)
            FlowerStyle.ROSE -> rose(c, r, color, a)
            FlowerStyle.LAVENDER -> lavender(c, r, color, t.leaf, a)
            FlowerStyle.PEONY -> peony(c, r, color, a)
            FlowerStyle.LOTUS -> lotus(c, r, color, a)
            FlowerStyle.TULIP -> tulip(c, r, color, t.leaf, a)
            FlowerStyle.NONE -> Unit
        }
        c.restore()
    }

    private fun fivePetal(c: Canvas, r: Float, color: Int, center: Int, a: Int) {
        fill(color, a)
        oval.set(-0.42f * r, -r, 0.42f * r, -0.02f * r)
        repeat(5) { c.drawOval(oval, paint); c.rotate(72f) }
        fill(lighten(color, 0.35f), a)
        oval.set(-0.16f * r, -0.78f * r, 0.16f * r, -0.22f * r)
        repeat(5) { c.drawOval(oval, paint); c.rotate(72f) }
        fill(center, a)
        c.drawCircle(0f, 0f, 0.2f * r, paint)
        fill(darken(center, 0.25f), a)
        repeat(5) { c.drawCircle(0f, -0.3f * r, 0.05f * r, paint); c.rotate(72f) }
    }

    private fun daisy(c: Canvas, r: Float, color: Int, center: Int, a: Int) {
        val n = 14
        oval.set(-0.14f * r, -r, 0.14f * r, -0.1f * r)
        repeat(n) {
            fill(color, a)
            c.drawOval(oval, paint)
            stroke(darken(color, 0.1f), a / 2, max(1f, 0.03f * r))
            c.drawOval(oval, paint)
            c.rotate(360f / n)
        }
        fill(center, a)
        c.drawCircle(0f, 0f, 0.3f * r, paint)
        fill(darken(center, 0.2f), a)
        c.drawCircle(0f, 0f, 0.18f * r, paint)
    }

    private fun rose(c: Canvas, r: Float, color: Int, a: Int) {
        fill(darken(color, 0.15f), a)
        repeat(5) { c.drawCircle(0f, -0.5f * r, 0.5f * r, paint); c.rotate(72f) }
        fill(color, a)
        c.drawCircle(0f, 0f, 0.72f * r, paint)
        stroke(darken(color, 0.3f), a, 0.08f * r)
        oval.set(-0.55f * r, -0.55f * r, 0.55f * r, 0.55f * r)
        c.drawArc(oval, 200f, 220f, false, paint)
        oval.set(-0.36f * r, -0.36f * r, 0.36f * r, 0.36f * r)
        c.drawArc(oval, 20f, 230f, false, paint)
        oval.set(-0.18f * r, -0.18f * r, 0.18f * r, 0.18f * r)
        c.drawArc(oval, 200f, 260f, false, paint)
    }

    private fun lavender(c: Canvas, r: Float, color: Int, leaf: Int, a: Int) {
        stroke(leaf, a, 0.06f * r)
        c.drawLine(0f, 1.1f * r, 0f, -0.9f * r, paint)
        for (i in 0 until 8) {
            val yy = -0.95f * r + i * 0.2f * r
            val side = if (i % 2 == 0) -1f else 1f
            val bw = 0.2f * r * (0.7f + 0.3f * i / 8f)
            c.save()
            c.translate(side * 0.1f * r, yy)
            c.rotate(side * 25f)
            fill(if (i % 2 == 0) color else lighten(color, 0.2f), a)
            oval.set(-bw / 2f, -0.15f * r, bw / 2f, 0.15f * r)
            c.drawOval(oval, paint)
            c.restore()
        }
        fill(lighten(color, 0.1f), a)
        oval.set(-0.07f * r, -1.2f * r, 0.07f * r, -0.95f * r)
        c.drawOval(oval, paint)
    }

    private fun peony(c: Canvas, r: Float, color: Int, a: Int) {
        val layers = listOf(1f to darken(color, 0.05f), 0.72f to color, 0.45f to lighten(color, 0.25f))
        layers.forEachIndexed { i, (scale, col) ->
            fill(col, a)
            c.save()
            c.rotate(i * 22.5f)
            repeat(8) { c.drawCircle(0f, -0.62f * r * scale, 0.38f * r * scale, paint); c.rotate(45f) }
            c.restore()
        }
        fill(lighten(color, 0.5f), a)
        c.drawCircle(0f, 0f, 0.18f * r, paint)
    }

    private fun lotus(c: Canvas, r: Float, color: Int, a: Int) {
        c.translate(0f, 0.35f * r)
        path.reset()
        path.moveTo(0f, 0f)
        path.quadTo(0.42f * r, -0.5f * r, 0f, -r)
        path.quadTo(-0.42f * r, -0.5f * r, 0f, 0f)
        path.close()
        val petals = listOf(-80f to darken(color, 0.12f), 80f to darken(color, 0.12f),
            -45f to color, 45f to color, 0f to lighten(color, 0.25f))
        for ((angle, col) in petals) {
            c.save()
            c.rotate(angle)
            if (angle > 60f || angle < -60f) c.scale(0.8f, 0.8f)
            fill(col, a)
            c.drawPath(path, paint)
            c.restore()
        }
    }

    private fun tulip(c: Canvas, r: Float, color: Int, leaf: Int, a: Int) {
        stroke(leaf, a, 0.08f * r)
        c.drawLine(0f, 0.2f * r, 0f, 1.1f * r, paint)
        c.save()
        c.translate(0f, 0.8f * r)
        c.rotate(-40f)
        fill(leaf, a)
        oval.set(0f, -0.14f * r, 0.75f * r, 0.14f * r)
        c.drawOval(oval, paint)
        c.restore()

        path.reset()
        path.moveTo(-0.5f * r, -0.6f * r)
        path.lineTo(-0.25f * r, -0.35f * r)
        path.lineTo(0f, -0.7f * r)
        path.lineTo(0.25f * r, -0.35f * r)
        path.lineTo(0.5f * r, -0.6f * r)
        path.quadTo(0.55f * r, 0.25f * r, 0f, 0.25f * r)
        path.quadTo(-0.55f * r, 0.25f * r, -0.5f * r, -0.6f * r)
        path.close()
        fill(color, a)
        c.drawPath(path, paint)

        path.reset()
        path.moveTo(-0.2f * r, -0.3f * r)
        path.lineTo(0f, -0.7f * r)
        path.lineTo(0.2f * r, -0.3f * r)
        path.quadTo(0.2f * r, 0.2f * r, 0f, 0.25f * r)
        path.quadTo(-0.2f * r, 0.2f * r, -0.2f * r, -0.3f * r)
        path.close()
        fill(lighten(color, 0.2f), a)
        c.drawPath(path, paint)
    }
}

class FlowerBackground(private val context: Context, private val scale: Float = 1f) {
    private var cache: Bitmap? = null
    private var cacheKey = ""

    fun draw(canvas: Canvas, theme: FlowerTheme, w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        val version = if (theme.id == Themes.PHOTO_ID) Prefs(context).photoVersion else 0
        val key = "${theme.id}|$w|$h|$version"
        if (cache == null || key != cacheKey) {
            cache = render(theme, w, h)
            cacheKey = key
        }
        cache?.let { canvas.drawBitmap(it, 0f, 0f, null) }
    }

    private fun render(theme: FlowerTheme, w: Int, h: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val scene = theme.scene
        if (theme.id == Themes.PHOTO_ID) {
            FlowerPainter.paintGradient(c, theme, w, h)
            drawPhoto(c, w, h)
        } else if (scene != null) {
            val fullH = h / (theme.cropBottom - theme.cropTop)
            c.save()
            c.translate(0f, -theme.cropTop * fullH)
            Wallpapers.byId(scene).draw(c, w.toFloat(), fullH)
            c.restore()
        } else {
            FlowerPainter.paintField(c, theme, w, h, context.resources.displayMetrics.density * scale)
        }
        return bmp
    }

    private fun drawPhoto(c: Canvas, w: Int, h: Int) {
        val file = Themes.photoFile(context)
        if (!file.exists()) return
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= w && bounds.outHeight / (sample * 2) >= h) sample *= 2
        val src = BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample }) ?: return
        val s = max(w.toFloat() / src.width, h.toFloat() / src.height)
        val m = Matrix().apply {
            setScale(s, s)
            postTranslate((w - src.width * s) / 2f, (h - src.height * s) / 2f)
        }
        c.drawBitmap(src, m, Paint(Paint.FILTER_BITMAP_FLAG))
        c.drawColor(0x59000000)
        src.recycle()
    }
}
