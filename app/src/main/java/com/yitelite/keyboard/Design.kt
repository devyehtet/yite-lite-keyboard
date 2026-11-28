package com.yitelite.keyboard

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.cos
import kotlin.math.sin

enum class StickerType(val label: String) {
    HEART("Heart"), STAR("Star"), SPARKLE("Sparkle"), MOON("Moon"), CLOUD("Cloud"),
    BUTTERFLY("Butterfly"), BALLOON("Balloon"), PAGODA("Pagoda"),
    SAKURA("Sakura"), DAISY("Daisy"), ROSE("Rose"), TULIP("Tulip"), LOTUS("Lotus"), LAVENDER("Lavender"),
    THANAKA("Thanaka smile"), THANAKA_LOVE("Thanaka love"), WET("Wet face"), PADAUK("Padauk"), BOWL("Silver bowl"),
    WATER_GUN("Water gun"), SPLASH("Splash"), MOHINGA("Mohinga"), NEW_YEAR("Happy New Year"),
    OIL_LAMP("Oil lamp"), LANTERN("Lantern"), FIRE_BALLOON("Fire balloon"), FULL_MOON("Full moon"),
    BODHI("Bodhi leaf"), WATER_POT("Water pot"), WASO_FLOWER("Waso flower"), HTAMANE("Htamane"),
}

class Sticker(val type: StickerType, var x: Float, var y: Float, var size: Float = .14f)

class Design(var wallpaperId: String) {
    val stickers = ArrayList<Sticker>()
    var caption = ""
    var captionColor = Color.WHITE
    var captionFont = 0
    var captionX = .5f
    var captionY = .42f
    var captionSize = .08f
    var showClock = true
    var myanmarClock = false
}

object StickerPainter {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val oval = RectF()

    fun draw(c: Canvas, type: StickerType, x: Float, y: Float, r: Float) {
        p.shader = null
        p.style = Paint.Style.FILL
        when (type) {
            StickerType.HEART -> {
                p.color = Color.parseColor("#FF5C8A")
                path.reset()
                path.moveTo(x, y + r * .85f)
                path.cubicTo(x - r * 1.3f, y - r * .1f, x - r * .6f, y - r * 1.1f, x, y - r * .4f)
                path.cubicTo(x + r * .6f, y - r * 1.1f, x + r * 1.3f, y - r * .1f, x, y + r * .85f)
                c.drawPath(path, p)
                p.color = Color.argb(150, 255, 255, 255)
                c.drawCircle(x - r * .45f, y - r * .4f, r * .14f, p)
            }
            StickerType.STAR -> {
                p.color = Color.parseColor("#FFD54F")
                starPath(x, y, r, r * .45f, 5)
                c.drawPath(path, p)
            }
            StickerType.SPARKLE -> {
                p.color = Color.parseColor("#FFF59D")
                starPath(x, y, r, r * .22f, 4)
                c.drawPath(path, p)
                p.color = Color.WHITE
                starPath(x + r * .7f, y - r * .6f, r * .35f, r * .08f, 4)
                c.drawPath(path, p)
            }
            StickerType.MOON -> {
                p.color = Color.parseColor("#FFE9A0")
                path.reset()
                path.addCircle(x, y, r * .85f, Path.Direction.CW)
                val cut = Path().apply { addCircle(x + r * .45f, y - r * .3f, r * .75f, Path.Direction.CW) }
                path.op(cut, Path.Op.DIFFERENCE)
                c.drawPath(path, p)
            }
            StickerType.CLOUD -> ScenePainter.cloud(c, x, y, r * .55f, Color.argb(240, 255, 255, 255))
            StickerType.BUTTERFLY -> {
                for ((dx, col) in listOf(-1f to "#B388FF", 1f to "#80D8FF")) {
                    p.color = Color.parseColor(col)
                    oval.set(x + dx * r * .05f - (if (dx < 0) r * .9f else 0f), y - r * .8f, x + dx * r * .05f + (if (dx > 0) r * .9f else 0f), y + r * .1f)
                    c.drawOval(oval, p)
                    p.color = Color.parseColor(if (dx < 0) "#9575CD" else "#4FC3F7")
                    oval.set(x + dx * r * .05f - (if (dx < 0) r * .6f else 0f), y, x + dx * r * .05f + (if (dx > 0) r * .6f else 0f), y + r * .7f)
                    c.drawOval(oval, p)
                }
                p.color = Color.parseColor("#4A3B5C")
                oval.set(x - r * .08f, y - r * .6f, x + r * .08f, y + r * .6f)
                c.drawOval(oval, p)
            }
            StickerType.BALLOON -> ScenePainter.balloon(c, x, y - r * .2f, r * .7f, Color.parseColor("#E53935"), Color.parseColor("#FFCA28"))
            StickerType.PAGODA -> ScenePainter.stupa(c, x, y + r, r * 2f)
            StickerType.SAKURA -> flower(c, "sakura", x, y, r, "#F48FB1")
            StickerType.DAISY -> flower(c, "mint_daisy", x, y, r, "#FFFFFF")
            StickerType.ROSE -> flower(c, "midnight_rose", x, y, r, "#E91E63")
            StickerType.TULIP -> flower(c, "tulip", x, y, r * .9f, "#E53935")
            StickerType.LOTUS -> flower(c, "ocean_lotus", x, y, r, "#F48FB1")
            StickerType.LAVENDER -> flower(c, "lavender", x, y, r * .8f, "#9575CD")
            StickerType.THANAKA -> myanmar(c, ThingyanPainter.Emoji.THANAKA_SMILE, x, y, r)
            StickerType.THANAKA_LOVE -> myanmar(c, ThingyanPainter.Emoji.THANAKA_LOVE, x, y, r)
            StickerType.WET -> myanmar(c, ThingyanPainter.Emoji.WET_FACE, x, y, r)
            StickerType.PADAUK -> myanmar(c, ThingyanPainter.Emoji.PADAUK, x, y, r)
            StickerType.BOWL -> myanmar(c, ThingyanPainter.Emoji.SILVER_BOWL, x, y, r)
            StickerType.WATER_GUN -> myanmar(c, ThingyanPainter.Emoji.WATER_GUN, x, y, r)
            StickerType.SPLASH -> myanmar(c, ThingyanPainter.Emoji.SPLASH, x, y, r)
            StickerType.MOHINGA -> myanmar(c, ThingyanPainter.Emoji.MOHINGA, x, y, r)
            StickerType.NEW_YEAR -> myanmar(c, ThingyanPainter.Emoji.NEW_YEAR, x, y, r)
            StickerType.OIL_LAMP -> festival(c, FestivalPainter.Emoji.OIL_LAMP, x, y, r)
            StickerType.LANTERN -> festival(c, FestivalPainter.Emoji.LANTERN, x, y, r)
            StickerType.FIRE_BALLOON -> festival(c, FestivalPainter.Emoji.FIRE_BALLOON, x, y, r)
            StickerType.FULL_MOON -> festival(c, FestivalPainter.Emoji.FULL_MOON, x, y, r)
            StickerType.BODHI -> festival(c, FestivalPainter.Emoji.BODHI_LEAF, x, y, r)
            StickerType.WATER_POT -> festival(c, FestivalPainter.Emoji.WATER_POT, x, y, r)
            StickerType.WASO_FLOWER -> festival(c, FestivalPainter.Emoji.WASO_FLOWER, x, y, r)
            StickerType.HTAMANE -> festival(c, FestivalPainter.Emoji.HTAMANE, x, y, r)
        }
    }

    private fun myanmar(c: Canvas, e: ThingyanPainter.Emoji, x: Float, y: Float, r: Float) {
        c.save()
        c.translate(x - r * 1.1f, y - r * 1.1f)
        ThingyanPainter.emoji(c, e, r * 2.2f)
        c.restore()
    }

    private fun festival(c: Canvas, e: FestivalPainter.Emoji, x: Float, y: Float, r: Float) {
        c.save()
        c.translate(x - r * 1.1f, y - r * 1.1f)
        FestivalPainter.emoji(c, e, r * 2.2f)
        c.restore()
    }

    private fun flower(c: Canvas, themeId: String, x: Float, y: Float, r: Float, color: String) {
        val t = Themes.byId(themeId)
        if (t.style != FlowerStyle.LAVENDER && t.style != FlowerStyle.TULIP) {
            FlowerPainter.drawLeaf(c, x, y, r, 35f, t.leaf, 255)
        }
        FlowerPainter.drawFlower(c, t, x, y, r, 25f, Color.parseColor(color), 255)
    }

    private fun starPath(x: Float, y: Float, outer: Float, inner: Float, points: Int) {
        path.reset()
        for (i in 0 until points * 2) {
            val r = if (i % 2 == 0) outer else inner
            val a = Math.PI * i / points - Math.PI / 2
            val px = x + (cos(a) * r).toFloat()
            val py = y + (sin(a) * r).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
    }
}

object DesignRenderer {
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    fun typeface(font: Int): Typeface = when (font) {
        1 -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
        2 -> Typeface.create("cursive", Typeface.BOLD)
        else -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }

    fun drawClock(c: Canvas, wallpaper: Wallpaper, myanmar: Boolean, w: Float, h: Float) {
        text.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        text.color = wallpaper.textColor
        text.setShadowLayer(w * .01f, 0f, 0f, Color.argb(60, 0, 0, 0))
        text.textSize = w * .045f
        c.drawText(ClockText.date(myanmar), w / 2f, h * .085f, text)
        text.typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        text.textSize = w * .2f
        c.drawText(ClockText.time(myanmar), w / 2f, h * .085f + w * .22f, text)
        text.clearShadowLayer()
    }

    fun draw(
        c: Canvas, d: Design, w: Float, h: Float,
        background: android.graphics.Bitmap?, export: Boolean,
        selected: Sticker? = null, captionBounds: RectF? = null,
    ) {
        val wp = Wallpapers.byId(d.wallpaperId)
        if (background != null) c.drawBitmap(background, 0f, 0f, null) else wp.draw(c, w, h)
        if (!export && d.showClock) drawClock(c, wp, d.myanmarClock, w, h)

        for (s in d.stickers) StickerPainter.draw(c, s.type, s.x * w, s.y * h, s.size * w / 2f)

        captionBounds?.setEmpty()
        if (d.caption.isNotBlank()) {
            text.typeface = typeface(d.captionFont)
            text.textSize = d.captionSize * w
            text.color = d.captionColor
            text.setShadowLayer(w * .012f, 0f, w * .004f, Color.argb(90, 0, 0, 0))
            val lines = d.caption.split('\n')
            val lineH = text.textSize * 1.2f
            val top = d.captionY * h - lineH * lines.size / 2f
            var maxW = 0f
            lines.forEachIndexed { i, line ->
                c.drawText(line, d.captionX * w, top + lineH * (i + .8f), text)
                maxW = maxOf(maxW, text.measureText(line))
            }
            text.clearShadowLayer()
            captionBounds?.set(d.captionX * w - maxW / 2f, top, d.captionX * w + maxW / 2f, top + lineH * lines.size)
        }

        if (!export && selected != null) {
            val r = selected.size * w / 2f * 1.25f
            outline.color = Color.WHITE
            outline.strokeWidth = w * .006f
            outline.pathEffect = android.graphics.DashPathEffect(floatArrayOf(w * .02f, w * .015f), 0f)
            c.drawCircle(selected.x * w, selected.y * h, r, outline)
            outline.pathEffect = null
            val (dx, dy) = deleteHandle(selected, w, h)
            text.typeface = Typeface.DEFAULT_BOLD
            outline.style = Paint.Style.FILL
            outline.color = Color.parseColor("#E53935")
            c.drawCircle(dx, dy, w * .035f, outline)
            outline.style = Paint.Style.STROKE
            text.color = Color.WHITE
            text.textSize = w * .045f
            c.drawText("✕", dx, dy + w * .016f, text)
        }
    }

    fun deleteHandle(s: Sticker, w: Float, h: Float): Pair<Float, Float> {
        val r = s.size * w / 2f * 1.25f * .72f
        return (s.x * w + r) to (s.y * h - r)
    }
}
