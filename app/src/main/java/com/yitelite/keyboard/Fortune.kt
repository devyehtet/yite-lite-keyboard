package com.yitelite.keyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.AttributeSet
import android.view.View
import java.io.File
import kotlin.math.pow

class Fortune(
    val festival: Festival,
    val name: String,
    val year: Int,
    val character: String,
    val fortune: String,
    val colorName: String,
    val color: Int,
    val number: Int,
)

object FortuneTeller {
    private val colors = listOf(
        "အဝါ" to "#FFC400", "အပြာ" to "#29B6F6", "အနီ" to "#E53935",
        "အစိမ်း" to "#43A047", "ပန်းရောင်" to "#EC407A", "ခရမ်း" to "#8E24AA",
    )

    private fun <T> List<T>.pick(r: Lcg) = this[(r.next() * size).toInt().coerceAtMost(size - 1)]

    fun tell(name: String, festival: Festival, year: Int = Festivals.yearFor(festival)): Fortune {
        val clean = name.trim()
        val r = Lcg((clean.lowercase() + festival.id + year).hashCode())
        val (cn, ch) = colors.pick(r)
        return Fortune(
            festival, clean, year,
            festival.titles.pick(r), festival.blessings.pick(r),
            cn, Color.parseColor(ch), 1 + (r.next() * 9).toInt().coerceAtMost(8),
        )
    }

    fun caption(f: Fortune) =
        "ငါ့ရဲ့ ${ClockText.myanmarDigits(f.year.toString())} ${f.festival.nameMy}၊ ${f.character} ${f.festival.emoji}\n" +
            "${f.festival.cta}\n" +
            "${f.festival.hashtag} #YiteLiteFestival #${f.festival.nameMy.replace(" ", "")} #Myanmar #YiteLiteKeyboard"
}

object FortuneRenderer {
    const val DURATION = 6f
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tp = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    private fun clamp01(v: Float) = v.coerceIn(0f, 1f)
    private fun appear(t: Float, start: Float, dur: Float) = clamp01((t - start) / dur)
    private fun easeOut(x: Float) = 1f - (1f - x).pow(3)
    private fun pop(x: Float) = if (x < .7f) easeOut(x / .7f) * 1.15f else 1.15f - .15f * ((x - .7f) / .3f)

    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int, alpha: Float, bold: Boolean = false, maxW: Float = 0f) {
        if (alpha <= 0f) return
        tp.textSize = size
        tp.color = color
        tp.alpha = (alpha * 255).toInt()
        tp.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        val width = if (maxW > 0f) maxW.toInt() else tp.measureText(s).toInt() + 2
        val layout = StaticLayout.Builder.obtain(s, 0, s.length, tp, width)
            .setAlignment(Layout.Alignment.ALIGN_CENTER).build()
        c.save()
        c.translate(x - width / 2f, y - layout.height / 2f)
        layout.draw(c)
        c.restore()
    }

    private fun corner(c: Canvas, fest: Festival, x: Float, y: Float, r: Float, seed: Int) {
        val e = when (fest.id) {
            "htamane" -> FestivalPainter.Emoji.HTAMANE
            "kason" -> FestivalPainter.Emoji.BODHI_LEAF
            "waso" -> FestivalPainter.Emoji.WASO_FLOWER
            "thadingyut" -> FestivalPainter.Emoji.OIL_LAMP
            "tazaungdaing" -> FestivalPainter.Emoji.FIRE_BALLOON
            else -> null
        }
        if (e == null) { ThingyanPainter.padauk(c, x, y, r, seed); return }
        c.save()
        c.translate(x - r * 1.3f, y - r * 1.3f)
        FestivalPainter.emoji(c, e, r * 2.6f)
        c.restore()
    }

    fun draw(c: Canvas, f: Fortune, w: Float, h: Float, background: Bitmap?, time: Float) {
        val fest = f.festival
        if (background != null) c.drawBitmap(background, 0f, 0f, null) else fest.scene(c, w, h)
        val u = w / 360f

        FestivalPainter.particles(c, fest.particles, w, h, time)

        val pa = easeOut(appear(time, .5f, .7f))
        if (pa > 0f) {
            c.save()
            c.translate(0f, (1f - pa) * h * .5f)
            rect.set(w * .07f, h * .22f, w * .93f, h * .8f)
            p.style = Paint.Style.FILL
            p.color = Color.argb((235 * pa).toInt(), 255, 255, 255)
            c.drawRoundRect(rect, 26 * u, 26 * u, p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 3 * u
            p.color = Color.argb((255 * pa).toInt(), 255, 196, 0)
            c.drawRoundRect(rect, 26 * u, 26 * u, p)
            corner(c, fest, rect.left + 8 * u, rect.top + 6 * u, 20 * u, 3)
            corner(c, fest, rect.right - 8 * u, rect.bottom - 6 * u, 20 * u, 9)

            val year = ClockText.myanmarDigits(f.year.toString())
            text(c, "$year ${fest.header}", w / 2, h * .28f, 18 * u, fest.accent, appear(time, .9f, .4f), bold = true, maxW = w * .8f)

            val nameA = appear(time, 1.3f, .5f)
            if (nameA > 0f) {
                c.save(); val s = pop(nameA); c.scale(s, s, w / 2, h * .36f)
                text(c, f.name, w / 2, h * .36f, 32 * u, fest.ink, nameA, bold = true, maxW = w * .8f)
                c.restore()
            }

            val charA = appear(time, 2.1f, .5f)
            if (charA > 0f) {
                if (charA < 1f) {
                    if (fest.particles == FestivalPainter.Particles.THINGYAN) ThingyanPainter.splash(c, w / 2, h * .47f, 60 * u * charA, 4)
                    else FestivalPainter.particles(c, FestivalPainter.Particles.LIGHTS, w, h * .5f, charA * 3)
                }
                c.save(); val s = pop(charA); c.scale(s, s, w / 2, h * .45f)
                text(c, "မင်းက…", w / 2, h * .415f, 14 * u, Color.parseColor("#6D4C41"), charA)
                text(c, f.character, w / 2, h * .46f, 24 * u, fest.accent, charA, bold = true, maxW = w * .8f)
                c.restore()
            }

            text(c, f.fortune, w / 2, h * .56f, 17 * u, Color.parseColor("#263238"), appear(time, 3f, .5f), maxW = w * .74f)

            val luckA = appear(time, 3.8f, .5f)
            if (luckA > 0f) {
                p.style = Paint.Style.FILL
                p.color = f.color
                p.alpha = (255 * luckA).toInt()
                c.drawCircle(w * .2f, h * .655f, 9 * u, p)
                text(c, "ကံကောင်းစေမယ့်အရောင် · ${f.colorName}", w * .55f, h * .655f, 14 * u, Color.parseColor("#37474F"), luckA)
                text(c, "ကံကောင်းဂဏန်း · ${ClockText.myanmarDigits(f.number.toString())}", w / 2, h * .71f, 15 * u, Color.parseColor("#37474F"), luckA, bold = true)
            }
            c.restore()
        }

        val ctaA = appear(time, 4.6f, .5f)
        if (ctaA > 0f) {
            c.save(); val s = pop(ctaA); c.scale(s, s, w / 2, h * .85f)
            tp.setShadowLayer(6 * u, 0f, 2 * u, Color.argb(120, 0, 0, 0))
            text(c, fest.cta, w / 2, h * .85f, 20 * u, Color.WHITE, ctaA, bold = true)
            tp.clearShadowLayer()
            c.restore()
        }

        tp.setShadowLayer(6 * u, 0f, 2 * u, Color.argb(140, 0, 0, 0))
        text(c, fest.hashtag, w / 2, h * .92f, 22 * u, Color.WHITE, appear(time, 0f, .4f), bold = true)
        text(c, "Yite Lite - Keyboard", w / 2, h * .955f, 12 * u, Color.WHITE, appear(time, 0f, .4f))
        tp.clearShadowLayer()
    }
}

class FortuneView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    var fortune: Fortune? = null
        set(value) { field = value; startTime = System.nanoTime(); invalidate() }
    private var startTime = 0L
    private var bg: Bitmap? = null
    private var bgFestival = ""

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(w, (w * 16f / 9f).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        val f = fortune ?: return
        if (bg == null || bg?.width != width || bg?.height != height || bgFestival != f.festival.id) {
            bg = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
                f.festival.scene(Canvas(it), width.toFloat(), height.toFloat())
            }
            bgFestival = f.festival.id
        }
        val t = (System.nanoTime() - startTime) / 1e9f
        FortuneRenderer.draw(canvas, f, width.toFloat(), height.toFloat(), bg, t)
        if (isShown) postInvalidateOnAnimation()
    }
}

object VideoMaker {
    fun make(file: File, w: Int, h: Int, fps: Int, frames: Int, onProgress: (Float) -> Unit, drawFrame: (Canvas, Int) -> Unit) {
        val mime = MediaFormat.MIMETYPE_VIDEO_AVC
        val format = MediaFormat.createVideoFormat(mime, w, h).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, 5_000_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }
        val codec = MediaCodec.createEncoderByType(mime)
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        val surface = codec.createInputSurface()
        codec.start()
        val muxer = MediaMuxer(file.path, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        val info = MediaCodec.BufferInfo()
        var track = -1
        var started = false
        var written = 0

        fun drain(endOfStream: Boolean) {
            if (endOfStream) codec.signalEndOfInputStream()
            var idle = 0
            while (true) {
                val idx = codec.dequeueOutputBuffer(info, 10_000)
                when {
                    idx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                        if (!endOfStream || ++idle > 300) return
                    }
                    idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        track = muxer.addTrack(codec.outputFormat)
                        muxer.start()
                        started = true
                    }
                    idx >= 0 -> {
                        val buf = codec.getOutputBuffer(idx)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) info.size = 0
                        if (buf != null && info.size > 0 && started) {
                            info.presentationTimeUs = written * 1_000_000L / fps
                            written++
                            buf.position(info.offset)
                            buf.limit(info.offset + info.size)
                            muxer.writeSampleData(track, buf, info)
                        }
                        codec.releaseOutputBuffer(idx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return
                    }
                }
            }
        }

        try {
            for (i in 0 until frames) {
                val canvas = surface.lockHardwareCanvas()
                try { drawFrame(canvas, i) } finally { surface.unlockCanvasAndPost(canvas) }
                drain(false)
                onProgress((i + 1f) / frames)
            }
            drain(true)
        } finally {
            codec.stop()
            codec.release()
            surface.release()
            if (started) muxer.stop()
            muxer.release()
        }
    }
}
