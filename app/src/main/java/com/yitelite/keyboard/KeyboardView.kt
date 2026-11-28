package com.yitelite.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import androidx.core.graphics.ColorUtils
import kotlin.math.hypot
import kotlin.math.max

enum class ShiftState { OFF, ON, LOCKED }

class KeyboardView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    interface Listener {
        fun onKeyDown(key: Key)
        fun onKey(key: Key, longPress: Boolean)
        fun onDeleteRepeat()
        fun onSpaceLongPress()
        fun onToolbar(action: ToolbarAction)
    }

    enum class ToolbarAction { EMOJI, THEMES, FANCY, CONVERT, HINT, HIDE, ABROAD }

    private class KeyBox(val key: Key, val cell: RectF, val face: RectF)

    var listener: Listener? = null
    var shiftState = ShiftState.OFF
        set(value) { field = value; invalidate() }
    var spaceLabel = ""
        set(value) { field = value; invalidate() }
    var enterLabel = "↵"
        set(value) { field = value; invalidate() }
    var showPreview = true
    var toolbarHint: String? = null
        set(value) { field = value; invalidate() }

    var centerText: String = "❀ Yite Lite · 🌏"
        set(v) { if (field != v) { field = v; invalidate() } }

    private val dp = resources.displayMetrics.density
    private fun sp(v: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, resources.displayMetrics)

    private var keyboard: KeyboardLayout? = null
    private var theme: FlowerTheme = Themes.all.first()
    private val bg = FlowerBackground(context)
    private val boxes = ArrayList<KeyBox>()

    private val toolbarHeight = 44f * dp
    private val bottomPad = 6f * dp
    var navigationInset = 0
        set(value) {
            if (field == value) return
            field = value
            requestLayout()
            invalidate()
        }
    private val gapX = 5f * dp
    private val gapY = 7f * dp
    private val radius = 9f * dp

    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val tmp = RectF()

    private val emojiRect = RectF()
    private val themesRect = RectF()
    private val fancyRect = RectF()
    private val hideRect = RectF()
    private val convertRect = RectF()
    private val hintRect = RectF()

    private val uiHandler = Handler(Looper.getMainLooper())
    private var pressed: KeyBox? = null
    private var activePointer = -1
    private var longPressFired = false
    private var toolbarDown: ToolbarAction? = null

    private val longPressRunnable = Runnable {
        val b = pressed ?: return@Runnable
        if (b.key.type == KeyType.SPACE) {
            longPressFired = true
            listener?.onSpaceLongPress()
        } else if (b.key.longPress != null) {
            longPressFired = true
            listener?.onKey(b.key, true)
        }
        invalidate()
    }

    private val repeatRunnable = object : Runnable {
        override fun run() {
            listener?.onDeleteRepeat()
            uiHandler.postDelayed(this, 50)
        }
    }

    fun setKeyboard(k: KeyboardLayout) {
        val rowsChanged = keyboard?.rows?.size != k.rows.size
        cancelPress()
        keyboard = k
        if (rowsChanged) requestLayout()
        layoutKeys()
        invalidate()
    }

    var fancyActive = false
        set(v) { if (field != v) { field = v; invalidate() } }

    var labelTransform: ((String) -> String)? = null
        set(v) { field = v; invalidate() }

    private var keyTypeface: Typeface = Typeface.DEFAULT
    private var textScale = 1f

    fun setKeyFont(typeface: Typeface, scale: Float) {
        if (keyTypeface == typeface && textScale == scale) return
        keyTypeface = typeface
        textScale = scale
        invalidate()
    }

    private fun ksp(v: Float) = sp(v) * textScale

    fun setTheme(t: FlowerTheme) {
        theme = t
        invalidate()
    }

    private fun rowHeight(): Float {
        val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val rows = keyboard?.rows?.size ?: 4
        val base = when {
            landscape -> 40f
            rows >= 5 -> 50f
            else -> 56f
        }
        return base * dp
    }

    fun preferredHeight(): Int =
        (toolbarHeight + rowHeight() * (keyboard?.rows?.size ?: 4) + bottomPad).toInt() + navigationInset

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), preferredHeight())
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        layoutKeys()
    }

    private fun layoutKeys() {
        boxes.clear()
        val k = keyboard ?: return
        if (width == 0) return
        val unit = width / k.maxUnits
        val rh = rowHeight()
        var y = toolbarHeight
        for (row in k.rows) {
            val units = row.fold(0f) { acc, key -> acc + key.width }
            var x = (width - units * unit) / 2f
            row.forEachIndexed { i, key ->
                val w = key.width * unit
                val cell = RectF(x, y, x + w, y + rh)
                if (i == 0) cell.left = 0f
                if (i == row.lastIndex) cell.right = width.toFloat()
                val face = RectF(x + gapX / 2f, y + gapY / 2f, x + w - gapX / 2f, y + rh - gapY / 2f)
                boxes.add(KeyBox(key, cell, face))
                x += w
            }
            y += rh
        }
        val bw = 48f * dp
        emojiRect.set(0f, 0f, bw, toolbarHeight)
        themesRect.set(bw, 0f, 2 * bw, toolbarHeight)
        fancyRect.set(2 * bw, 0f, 3 * bw, toolbarHeight)
        hideRect.set(width - bw, 0f, width.toFloat(), toolbarHeight)
        convertRect.set(width - 2 * bw, 0f, width - bw, toolbarHeight)
        hintRect.set(3 * bw + 4 * dp, 6 * dp, width - 2 * bw - 4 * dp, toolbarHeight - 6 * dp)
    }

    override fun onDraw(canvas: Canvas) {
        bg.draw(canvas, theme, width, height)
        drawToolbar(canvas)
        val p = pressed
        for (b in boxes) drawKey(canvas, b, b === p)
        if (showPreview && p != null && p.key.type == KeyType.CHAR) drawPreview(canvas, p)
    }

    private fun baseline(paint: Paint, centerY: Float) = centerY - (paint.descent() + paint.ascent()) / 2f

    private fun drawToolbar(canvas: Canvas) {
        textPaint.textSize = sp(20f)
        textPaint.color = theme.keyText
        val cy = toolbarHeight / 2f
        canvas.drawText("😊", emojiRect.centerX(), baseline(textPaint, cy), textPaint)
        canvas.drawText("🎨", themesRect.centerX(), baseline(textPaint, cy), textPaint)

        if (fancyActive) {
            keyPaint.color = theme.accent
            val r = 15f * dp
            canvas.drawRoundRect(fancyRect.centerX() - r, cy - r, fancyRect.centerX() + r, cy + r, r, r, keyPaint)
        }
        textPaint.textSize = sp(19f)
        textPaint.color = if (fancyActive) theme.accentText else theme.keyText
        canvas.drawText("𝓐", fancyRect.centerX(), baseline(textPaint, cy), textPaint)

        val hint = toolbarHint
        if (hint != null) {
            keyPaint.color = theme.accent
            canvas.drawRoundRect(hintRect, hintRect.height() / 2, hintRect.height() / 2, keyPaint)
            textPaint.textSize = sp(12.5f)
            textPaint.color = theme.accentText
            val maxW = hintRect.width() - 12 * dp
            val m = textPaint.measureText(hint)
            if (m > maxW) textPaint.textSize *= maxW / m
            canvas.drawText(hint, hintRect.centerX(), baseline(textPaint, cy), textPaint)
        } else {
            textPaint.textSize = sp(14f)
            textPaint.color = ColorUtils.setAlphaComponent(theme.keyText, 170)
            val maxW = hintRect.width() - 8 * dp
            val m = textPaint.measureText(centerText)
            if (m > maxW) textPaint.textSize *= maxW / m
            canvas.drawText(centerText, width / 2f, baseline(textPaint, cy), textPaint)
        }

        textPaint.textSize = sp(12f)
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.color = theme.keyText
        canvas.drawText("Z⇄U", convertRect.centerX(), baseline(textPaint, cy), textPaint)
        textPaint.typeface = Typeface.DEFAULT

        linePaint.color = theme.keyText
        linePaint.strokeWidth = 2.2f * dp
        val hx = hideRect.centerX()
        canvas.drawLine(hx - 7 * dp, cy - 3 * dp, hx, cy + 4 * dp, linePaint)
        canvas.drawLine(hx, cy + 4 * dp, hx + 7 * dp, cy - 3 * dp, linePaint)
    }

    private fun drawKey(canvas: Canvas, b: KeyBox, isPressed: Boolean) {
        val k = b.key
        val shiftActive = k.type == KeyType.SHIFT && k.label.isEmpty() && shiftState != ShiftState.OFF
        val accent = k.type == KeyType.ENTER || shiftActive
        val special = k.type != KeyType.CHAR && k.type != KeyType.SPACE
        var fill = when {
            accent -> theme.accent
            special -> theme.specialKeyColor
            else -> theme.keyColor
        }
        if (isPressed) {
            fill = if (accent) ColorUtils.blendARGB(fill, Color.BLACK, 0.15f)
            else ColorUtils.blendARGB(ColorUtils.setAlphaComponent(fill, 255), theme.accent, 0.45f)
        }

        keyPaint.color = theme.shadow
        tmp.set(b.face)
        tmp.offset(0f, 1.5f * dp)
        canvas.drawRoundRect(tmp, radius, radius, keyPaint)
        keyPaint.color = fill
        canvas.drawRoundRect(b.face, radius, radius, keyPaint)

        val label = when (k.type) {
            KeyType.SHIFT -> if (k.label.isNotEmpty()) k.label
                else if (shiftState == ShiftState.LOCKED) "⇪" else "⇧"
            KeyType.ENTER -> enterLabel
            KeyType.SPACE -> spaceLabel
            KeyType.CHAR -> labelTransform?.invoke(k.label) ?: k.label
            else -> k.label
        }
        val single = label.codePointCount(0, label.length) == 1 ||
            (label.length == 2 && label[0] == '◌')
        textPaint.typeface = keyTypeface
        textPaint.textSize = when {
            k.type == KeyType.SPACE -> ksp(13f)
            single && k.type == KeyType.CHAR -> ksp(22f)
            single -> ksp(20f)
            label.length <= 3 -> ksp(16f)
            else -> ksp(14f)
        }
        val maxW = b.face.width() * 0.86f
        val measured = textPaint.measureText(label)
        if (measured > maxW && measured > 0f) textPaint.textSize *= maxW / measured
        textPaint.color = if (accent) theme.accentText else theme.keyText
        if (k.type == KeyType.SPACE) textPaint.alpha = 150
        canvas.drawText(label, b.face.centerX(), baseline(textPaint, b.face.centerY()), textPaint)
        textPaint.typeface = Typeface.DEFAULT

        k.longPress?.let {
            hintPaint.typeface = keyTypeface
            hintPaint.textSize = ksp(10f)
            hintPaint.color = ColorUtils.setAlphaComponent(theme.keyText, 140)
            canvas.drawText(it, b.face.right - 7f * dp, b.face.top + 12f * dp, hintPaint)
        }
    }

    private fun drawPreview(canvas: Canvas, b: KeyBox) {
        val f = b.face
        val w = max(f.width() * 1.35f, 46f * dp)
        val h = f.height() * 1.25f
        val left = (f.centerX() - w / 2f).coerceIn(2f * dp, max(2f * dp, width - w - 2f * dp))
        var bottom = f.top - 4f * dp
        var top = bottom - h
        if (top < 0f) { top = 0f; bottom = h }
        tmp.set(left, top, left + w, bottom)
        keyPaint.color = theme.shadow
        canvas.drawRoundRect(tmp.left, tmp.top + 2 * dp, tmp.right, tmp.bottom + 2 * dp, radius, radius, keyPaint)
        keyPaint.color = theme.accent
        canvas.drawRoundRect(tmp, radius, radius, keyPaint)

        val raw = (if (longPressFired) b.key.longPress else null) ?: b.key.label
        val text = labelTransform?.invoke(raw) ?: raw
        textPaint.typeface = keyTypeface
        textPaint.textSize = ksp(30f)
        val measured = textPaint.measureText(text)
        if (measured > w * 0.85f && measured > 0f) textPaint.textSize *= w * 0.85f / measured
        textPaint.color = theme.accentText
        canvas.drawText(text, tmp.centerX(), baseline(textPaint, tmp.centerY()), textPaint)
        textPaint.typeface = Typeface.DEFAULT
    }

    private fun findKey(x: Float, y: Float): KeyBox? {
        boxes.firstOrNull { it.cell.contains(x, y) }?.let { return it }
        if (y < toolbarHeight) return null
        return boxes.minByOrNull { hypot(it.cell.centerX() - x, it.cell.centerY() - y) }
    }

    private fun toolbarAt(x: Float): ToolbarAction? = when {
        emojiRect.contains(x, 1f) -> ToolbarAction.EMOJI
        themesRect.contains(x, 1f) -> ToolbarAction.THEMES
        fancyRect.contains(x, 1f) -> ToolbarAction.FANCY
        hideRect.contains(x, 1f) -> ToolbarAction.HIDE
        convertRect.contains(x, 1f) -> ToolbarAction.CONVERT
        toolbarHint != null && x >= hintRect.left && x <= hintRect.right -> ToolbarAction.HINT
        x >= hintRect.left && x <= hintRect.right -> ToolbarAction.ABROAD
        else -> null
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val i = e.actionIndex
                val x = e.getX(i)
                val y = e.getY(i)
                if (y < toolbarHeight) {
                    if (e.actionMasked == MotionEvent.ACTION_DOWN) toolbarDown = toolbarAt(x)
                    return true
                }
                if (pressed != null) release(fire = true)
                val box = findKey(x, y) ?: return true
                press(box, e.getPointerId(i))
            }
            MotionEvent.ACTION_MOVE -> {
                val b = pressed ?: return true
                if (b.key.type != KeyType.CHAR || longPressFired) return true
                val i = e.findPointerIndex(activePointer)
                if (i < 0) return true
                val nb = findKey(e.getX(i), e.getY(i))
                if (nb != null && nb !== b && nb.key.type == KeyType.CHAR) {
                    pressed = nb
                    uiHandler.removeCallbacks(longPressRunnable)
                    if (nb.key.longPress != null) uiHandler.postDelayed(longPressRunnable, LONG_PRESS_MS)
                    invalidate()
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val id = e.getPointerId(e.actionIndex)
                if (id == activePointer) release(fire = true)
                if (e.actionMasked == MotionEvent.ACTION_UP) {
                    val t = toolbarDown
                    toolbarDown = null
                    if (t != null && e.y < toolbarHeight && toolbarAt(e.x) == t) {
                        performClick()
                        listener?.onToolbar(t)
                    }
                }
            }
            MotionEvent.ACTION_CANCEL -> {
                cancelPress()
                toolbarDown = null
            }
        }
        return true
    }

    override fun performClick(): Boolean = super.performClick()

    private fun press(box: KeyBox, pointerId: Int) {
        pressed = box
        activePointer = pointerId
        longPressFired = false
        listener?.onKeyDown(box.key)
        when {
            box.key.type == KeyType.DELETE -> {
                listener?.onKey(box.key, false)
                uiHandler.postDelayed(repeatRunnable, 400)
            }
            box.key.type == KeyType.SPACE || box.key.longPress != null ->
                uiHandler.postDelayed(longPressRunnable, LONG_PRESS_MS)
        }
        invalidate()
    }

    private fun release(fire: Boolean) {
        uiHandler.removeCallbacks(longPressRunnable)
        uiHandler.removeCallbacks(repeatRunnable)
        val b = pressed
        pressed = null
        activePointer = -1
        if (fire && b != null && !longPressFired && b.key.type != KeyType.DELETE) {
            listener?.onKey(b.key, false)
        }
        longPressFired = false
        invalidate()
    }

    private fun cancelPress() = release(fire = false)

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        cancelPress()
    }

    init {
        if (attrs != null) {
            val a = context.obtainStyledAttributes(attrs, R.styleable.KeyboardView)
            try {
                val layout = a.getInt(R.styleable.KeyboardView_yiteliteLayout, 0)
                val shifted = a.getBoolean(R.styleable.KeyboardView_yiteliteShift, false)
                a.getString(R.styleable.KeyboardView_yiteliteTheme)?.let { setTheme(Themes.byId(it)) }
                a.getString(R.styleable.KeyboardView_yiteliteFont)?.let {
                    val size = a.getInt(R.styleable.KeyboardView_yiteliteFontSize, 1).coerceIn(0, KeyFonts.scales.lastIndex)
                    setKeyFont(KeyFonts.typeface(context, it), KeyFonts.scales[size])
                }
                val fancy = Fancy.byId(a.getString(R.styleable.KeyboardView_yiteliteFancy))
                a.getString(R.styleable.KeyboardView_yiteliteCenter)?.let { centerText = it }
                when (layout) {
                    1 -> { setKeyboard(Layouts.burmese(shifted, true)); spaceLabel = Layouts.MYANMAR_NAME }
                    2 -> { setKeyboard(Layouts.symbols(0, true, false)); spaceLabel = "English" }
                    else -> {
                        setKeyboard(Layouts.english(shifted, false, true))
                        spaceLabel = fancy?.apply("English") ?: "English"
                        if (fancy != null) {
                            fancyActive = true
                            labelTransform = { label -> fancy.apply(label) }
                        }
                    }
                }
                if (shifted && layout != 2) shiftState = ShiftState.ON
            } finally {
                a.recycle()
            }
        }
    }

    companion object {
        private const val LONG_PRESS_MS = 380L
    }
}
