package com.yitelite.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.graphics.ColorUtils

@SuppressLint("ViewConstructor")
class FancyPanel(context: Context, private val listener: Listener) : LinearLayout(context) {
    interface Listener {
        fun onFancyPicked(id: String?)
    }

    var fixedHeight = 0
    var currentId: String? = null
    private val dp = resources.displayMetrics.density
    private var theme: FlowerTheme = Themes.all.first()

    init { orientation = VERTICAL }

    fun setTheme(t: FlowerTheme) {
        theme = t
        background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(t.bgTop, t.bgBottom))
        rebuild()
    }

    private fun rounded(color: Int, stroke: Boolean = false) = GradientDrawable().apply {
        cornerRadius = 10 * dp
        setColor(color)
        if (stroke) setStroke((2.5f * dp).toInt(), theme.accent)
    }

    fun rebuild() {
        removeAllViews()
        val header = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val p = (6 * dp).toInt()
            setPadding(p, p, p, 0)
        }
        header.addView(TextView(context).apply {
            text = "ABC"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(theme.keyText)
            background = rounded(ColorUtils.setAlphaComponent(theme.specialKeyColor, 200))
            setOnClickListener { listener.onFancyPicked(currentId) }
        }, LayoutParams((64 * dp).toInt(), (38 * dp).toInt()))
        header.addView(TextView(context).apply {
            text = context.getString(R.string.fancy_title)
            textSize = 13f
            alpha = .8f
            setTextColor(theme.keyText)
            setPadding((10 * dp).toInt(), 0, 0, 0)
        }, LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        addView(header, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val grid = GridLayout(context).apply {
            columnCount = 2
            val p = (4 * dp).toInt()
            setPadding(p, p, p, p)
        }
        val items = listOf<Fancy.Style?>(null) + Fancy.all
        items.forEach { style ->
            val selected = style?.id == currentId
            grid.addView(TextView(context).apply {
                text = style?.apply("Yite Lite 123") ?: context.getString(R.string.fancy_off)
                textSize = 18f
                maxLines = 1
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT
                setTextColor(theme.keyText)
                background = rounded(theme.keyColor, stroke = selected)
                setOnClickListener { listener.onFancyPicked(style?.id) }
            }, GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED, 1f)).apply {
                width = 0
                height = (46 * dp).toInt()
                val m = (3 * dp).toInt()
                setMargins(m, m, m, m)
            })
        }
        addView(ScrollView(context).apply { addView(grid) }, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (fixedHeight > 0) super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(fixedHeight, MeasureSpec.EXACTLY))
        else super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }
}
