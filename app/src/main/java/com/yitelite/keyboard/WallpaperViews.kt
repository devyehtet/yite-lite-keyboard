package com.yitelite.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import kotlin.math.hypot

class SceneCache {
    private var bitmap: Bitmap? = null
    private var key = ""

    fun get(wallpaperId: String, w: Int, h: Int): Bitmap? {
        if (w <= 0 || h <= 0) return null
        val k = "$wallpaperId|$w|$h"
        if (bitmap == null || k != key) {
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            Wallpapers.byId(wallpaperId).draw(Canvas(bmp), w.toFloat(), h.toFloat())
            bitmap = bmp
            key = k
        }
        return bitmap
    }
}

class WallpaperCardView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    var wallpaper: Wallpaper? = null
        set(value) { field = value; invalidate() }
    var showClock = true
    var myanmarClock = false
    var aspect = 2.1f

    private val cache = SceneCache()
    private val clip = Path()
    private val rect = RectF()
    private val radius = 16f * resources.displayMetrics.density

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(w, (w * aspect).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        val wp = wallpaper ?: return
        rect.set(0f, 0f, width.toFloat(), height.toFloat())
        clip.reset()
        clip.addRoundRect(rect, radius, radius, Path.Direction.CW)
        canvas.save()
        canvas.clipPath(clip)
        cache.get(wp.id, width, height)?.let { canvas.drawBitmap(it, 0f, 0f, null) }
        if (showClock) DesignRenderer.drawClock(canvas, wp, myanmarClock, width.toFloat(), height.toFloat())
        canvas.restore()
    }
}

class DesignView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    var design: Design = Design(Wallpapers.all.first().id)
        set(value) { field = value; selected = null; invalidate() }
    var aspect = 2.1f
        set(value) { field = value; requestLayout() }

    var selected: Sticker? = null
        private set

    private val cache = SceneCache()
    private val captionBounds = RectF()
    private val clip = Path()
    private val rect = RectF()
    private val radius = 18f * resources.displayMetrics.density

    private enum class Drag { NONE, STICKER, CAPTION }
    private var drag = Drag.NONE
    private var lastX = 0f
    private var lastY = 0f

    private val scaler = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val f = detector.scaleFactor
            val s = selected
            if (s != null) s.size = (s.size * f).coerceIn(.04f, .7f)
            else if (drag == Drag.CAPTION) design.captionSize = (design.captionSize * f).coerceIn(.03f, .25f)
            invalidate()
            return true
        }
    })

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val maxW = MeasureSpec.getSize(widthMeasureSpec)
        val maxH = MeasureSpec.getSize(heightMeasureSpec)
        var w = maxW
        var h = (w * aspect).toInt()
        if (h > maxH && maxH > 0) {
            h = maxH
            w = (h / aspect).toInt()
        }
        setMeasuredDimension(w, h)
    }

    fun addSticker(type: StickerType) {
        val s = Sticker(type, .5f, .55f)
        design.stickers.add(s)
        selected = s
        invalidate()
    }

    fun deleteSelected() {
        selected?.let { design.stickers.remove(it) }
        selected = null
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        rect.set(0f, 0f, width.toFloat(), height.toFloat())
        clip.reset()
        clip.addRoundRect(rect, radius, radius, Path.Direction.CW)
        canvas.save()
        canvas.clipPath(clip)
        DesignRenderer.draw(
            canvas, design, width.toFloat(), height.toFloat(),
            cache.get(design.wallpaperId, width, height), export = false,
            selected = selected, captionBounds = captionBounds,
        )
        canvas.restore()
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        scaler.onTouchEvent(e)
        val w = width.toFloat()
        val h = height.toFloat()
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastX = e.x
                lastY = e.y
                val sel = selected
                if (sel != null) {
                    val (dx, dy) = DesignRenderer.deleteHandle(sel, w, h)
                    if (hypot(e.x - dx, e.y - dy) < w * .06f) {
                        deleteSelected()
                        drag = Drag.NONE
                        return true
                    }
                }
                val hit = design.stickers.lastOrNull { hypot(e.x - it.x * w, e.y - it.y * h) < it.size * w / 2f * 1.2f }
                when {
                    hit != null -> { selected = hit; drag = Drag.STICKER }
                    captionBounds.contains(e.x, e.y) -> { selected = null; drag = Drag.CAPTION }
                    else -> { selected = null; drag = Drag.NONE }
                }
                invalidate()
            }
            MotionEvent.ACTION_MOVE -> {
                if (scaler.isInProgress || e.pointerCount > 1) {
                    lastX = e.x; lastY = e.y
                    return true
                }
                val dx = (e.x - lastX) / w
                val dy = (e.y - lastY) / h
                lastX = e.x
                lastY = e.y
                when (drag) {
                    Drag.STICKER -> selected?.let {
                        it.x = (it.x + dx).coerceIn(0f, 1f)
                        it.y = (it.y + dy).coerceIn(0f, 1f)
                    }
                    Drag.CAPTION -> {
                        design.captionX = (design.captionX + dx).coerceIn(0f, 1f)
                        design.captionY = (design.captionY + dy).coerceIn(0f, 1f)
                    }
                    Drag.NONE -> Unit
                }
                invalidate()
            }
            MotionEvent.ACTION_UP -> performClick()
        }
        return true
    }

    override fun performClick(): Boolean = super.performClick()
}
