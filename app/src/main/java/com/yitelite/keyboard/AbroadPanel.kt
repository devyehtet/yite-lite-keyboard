package com.yitelite.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.graphics.ColorUtils

@SuppressLint("ViewConstructor")
class AbroadPanel(context: Context, private val listener: Listener) : LinearLayout(context) {
    interface Listener {
        fun onAbroadText(text: String)
        fun onAbroadBack()
        fun onAbroadSettings()
        fun onAbroadDial(number: String)
    }

    var fixedHeight = 0
    private val dp = resources.displayMetrics.density
    private val prefs = Prefs(context)
    private var theme: FlowerTheme = Themes.all.first()
    private var tab = 0
    private val tabs = LinearLayout(context).apply { orientation = HORIZONTAL }
    private val content = ScrollView(context).apply { isFillViewport = true }
    private val tabViews = ArrayList<TextView>()
    private var amount = ""

    init {
        orientation = VERTICAL
        addTab("ABC") { listener.onAbroadBack() }
        addTab("💬") { select(0) }
        addTab("💱") { select(1) }
        addTab("🆘") { select(2) }
        addTab("🌏") { listener.onAbroadSettings() }
        addView(tabs, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (44 * dp).toInt()))
        addView(content, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
    }

    private fun addTab(label: String, onClick: () -> Unit) {
        val tv = TextView(context).apply {
            text = label
            textSize = if (label == "ABC") 14f else 19f
            gravity = Gravity.CENTER
            setOnClickListener { onClick() }
        }
        tabs.addView(tv, LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
            setMargins((2 * dp).toInt(), (4 * dp).toInt(), (2 * dp).toInt(), (4 * dp).toInt())
        })
        tabViews.add(tv)
    }

    fun setTheme(t: FlowerTheme) {
        theme = t
        background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(t.bgTop, t.bgBottom))
        refresh()
    }

    fun refresh() { select(tab) }

    private fun rounded(color: Int) = GradientDrawable().apply { cornerRadius = 9 * dp; setColor(color) }

    private fun select(i: Int) {
        tab = i
        tabViews.forEachIndexed { k, tv ->
            tv.setTextColor(theme.keyText)
            tv.background = if (k == i + 1) rounded(theme.keyColor) else rounded(ColorUtils.setAlphaComponent(theme.specialKeyColor, 140))
        }
        content.removeAllViews()
        val c = Abroad.byId(prefs.abroadCountry)
        val page = when {
            c == null -> message(context.getString(R.string.abroad_no_country_kb)) { listener.onAbroadSettings() }
            i == 0 -> phrases(c)
            i == 1 -> money(c)
            else -> emergency(c)
        }
        content.addView(page)
    }

    private fun label(s: String, size: Float, bold: Boolean = false, alpha: Float = 1f) = TextView(context).apply {
        text = s
        textSize = size
        setTextColor(theme.keyText)
        this.alpha = alpha
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun column() = LinearLayout(context).apply {
        orientation = VERTICAL
        val p = (6 * dp).toInt()
        setPadding(p, p, p, p)
    }

    private fun message(s: String, onClick: () -> Unit) = column().apply {
        gravity = Gravity.CENTER
        addView(label(s, 15f).apply {
            gravity = Gravity.CENTER
            val p = (14 * dp).toInt()
            setPadding(p, p, p, p)
            background = rounded(theme.keyColor)
            setOnClickListener { onClick() }
        })
    }

    private fun keyParams() = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = (5 * dp).toInt() }

    private fun phrases(c: Country) = column().apply {
        Abroad.groups.forEach { g ->
            addView(label(g, 12f, bold = true, alpha = .7f).apply { setPadding((4 * dp).toInt(), (6 * dp).toInt(), 0, 0) })
            Abroad.phrases.filter { it.group == g }.forEach { p ->
                val (said, _) = Abroad.textFor(p, c)
                addView(LinearLayout(context).apply {
                    orientation = VERTICAL
                    val pad = (8 * dp).toInt()
                    setPadding(pad, (6 * dp).toInt(), pad, (6 * dp).toInt())
                    background = rounded(theme.keyColor)
                    addView(label(said, 15f, bold = true))
                    addView(label(p.my, 12f, alpha = .75f))
                    setOnClickListener {
                        InterestSignals.record(context, InterestSignals.Feature.ABROAD_PHRASE)
                        listener.onAbroadText(said)
                    }
                }, keyParams())
            }
        }
    }

    private fun money(c: Country): View {
        val rate = prefs.rate(c.currency)
        if (rate <= 0) return message(context.getString(R.string.abroad_need_rate_kb, c.symbol)) { listener.onAbroadSettings() }
        val col = column()
        val display = label("", 18f, bold = true).apply { gravity = Gravity.CENTER; setPadding(0, (4 * dp).toInt(), 0, (4 * dp).toInt()) }
        fun show() {
            val a = amount.toDoubleOrNull() ?: 0.0
            display.text = if (a <= 0) "1 ${c.symbol} = ${Abroad.kyat(rate)}" else Abroad.money(a)
        }
        col.addView(display)
        fun send(toKyat: Boolean) {
            val a = amount.toDoubleOrNull() ?: return
            if (a <= 0) return
            InterestSignals.record(context, InterestSignals.Feature.ABROAD_MONEY)
            listener.onAbroadText(if (toKyat) Abroad.toKyatLine(a, c, rate) else Abroad.fromKyatLine(a, c, rate))
            amount = ""
            show()
        }
        val row = LinearLayout(context).apply { orientation = HORIZONTAL }
        listOf("${c.symbol} → ကျပ်" to true, "ကျပ် → ${c.symbol}" to false).forEach { (t, toKyat) ->
            row.addView(label(t, 15f, bold = true).apply {
                gravity = Gravity.CENTER
                setTextColor(theme.accentText)
                background = rounded(theme.accent)
                setPadding(0, (7 * dp).toInt(), 0, (7 * dp).toInt())
                setOnClickListener { send(toKyat) }
            }, LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { val m = (3 * dp).toInt(); setMargins(m, m, m, m) })
        }
        col.addView(row)
        val grid = GridLayout(context).apply { columnCount = 4 }
        val keys = listOf("7", "8", "9", "⌫", "4", "5", "6", "C", "1", "2", "3", ".", "0", "00", "000", "")
        keys.forEach { k ->
            grid.addView(label(k, 18f).apply {
                gravity = Gravity.CENTER
                if (k.isNotEmpty()) background = rounded(if (k == "⌫" || k == "C") theme.specialKeyColor else theme.keyColor)
                setOnClickListener {
                    when (k) {
                        "⌫" -> amount = amount.dropLast(1)
                        "C" -> amount = ""
                        "." -> if ('.' !in amount) amount += if (amount.isEmpty()) "0." else "."
                        "" -> Unit
                        else -> if (amount.length < 12) amount += k
                    }
                    show()
                }
            }, GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED, 1f), GridLayout.spec(GridLayout.UNDEFINED, 1f)).apply {
                width = 0
                height = (36 * dp).toInt()
                val m = (3 * dp).toInt()
                setMargins(m, m, m, m)
            })
        }
        col.addView(grid, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        show()
        return col
    }

    private fun emergency(c: Country) = column().apply {
        addView(label("${c.flag} ${c.nameMy}", 14f, bold = true, alpha = .8f))
        c.emergency.forEach { (what, num) ->
            addView(LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                val pad = (10 * dp).toInt()
                setPadding(pad, pad, pad, pad)
                background = rounded(theme.keyColor)
                addView(label(what, 15f), LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                addView(label("📞 $num", 17f, bold = true))
                setOnClickListener { listener.onAbroadDial(num) }
            }, keyParams())
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (fixedHeight > 0) super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(fixedHeight, MeasureSpec.EXACTLY))
        else super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }
}
