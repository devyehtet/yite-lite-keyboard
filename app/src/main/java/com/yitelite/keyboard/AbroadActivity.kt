package com.yitelite.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.materialswitch.MaterialSwitch
import java.util.TimeZone

class AbroadActivity : AppCompatActivity() {
    private lateinit var prefs: Prefs
    private var moneyCounted = false
    private lateinit var body: LinearLayout
    private lateinit var mmClock: TextView
    private lateinit var localClock: TextView
    private lateinit var diff: TextView
    private val ticker = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            updateClocks()
            ticker.postDelayed(this, 15_000)
        }
    }
    private val dp by lazy { resources.displayMetrics.density }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        InterestSignals.record(this, InterestSignals.Feature.ABROAD_OPEN)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * dp).toInt()
            setPadding(pad, pad, pad, pad)
        }
        col.addView(text(getString(R.string.abroad_title), 22f, bold = true))
        col.addView(text(getString(R.string.abroad_pick_country), 13f).apply { alpha = .75f })

        val chips = ChipGroup(this).apply { isSingleLine = true; isSingleSelection = true; isSelectionRequired = true }
        Abroad.countries.forEach { c ->
            chips.addView(Chip(this).apply {
                id = View.generateViewId()
                text = "${c.flag} ${c.nameMy}"
                tag = c.id
                isCheckable = true
                isChecked = c.id == prefs.abroadCountry
            })
        }
        chips.setOnCheckedStateChangeListener { g, ids ->
            val id = ids.firstOrNull()?.let { g.findViewById<Chip>(it)?.tag as? String } ?: return@setOnCheckedStateChangeListener
            prefs.abroadCountry = id
            render()
        }
        col.addView(HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(chips) })

        val clocks = card()
        mmClock = text("", 20f, bold = true)
        localClock = text("", 16f)
        diff = text("", 13f).apply { alpha = .75f }
        clocks.addView(mmClock); clocks.addView(localClock); clocks.addView(diff)
        clocks.addView(MaterialSwitch(this).apply {
            setText(R.string.abroad_mm_time_keyboard)
            isChecked = prefs.showMyanmarTime
            setOnCheckedChangeListener { _, on -> prefs.showMyanmarTime = on }
        })
        col.addView(clocks)

        body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(body)
        setContentView(ScrollView(this).apply { setBackgroundColor(getColor(R.color.yitelite_bg)); addView(col) })
        fitSystemBars()
        render()
    }

    override fun onResume() { super.onResume(); ticker.post(tick) }
    override fun onPause() { super.onPause(); ticker.removeCallbacks(tick) }

    private fun updateClocks() {
        mmClock.text = "🇲🇲 မြန်မာ  ${Abroad.clock(Abroad.yangon)}"
        val c = Abroad.byId(prefs.abroadCountry)
        localClock.text = "${c?.flag ?: "📍"} ဒီမှာ  ${Abroad.clock(TimeZone.getDefault())}"
        diff.text = Abroad.difference()
    }

    private fun render() {
        body.removeAllViews()
        updateClocks()
        val c = Abroad.byId(prefs.abroadCountry)
        if (c == null) {
            body.addView(text(getString(R.string.abroad_no_country), 15f).apply { setPadding(0, (12 * dp).toInt(), 0, 0) })
            return
        }
        body.addView(moneyCard(c))
        body.addView(emergencyCard(c))
        body.addView(phrasebook(c))
    }

    private fun moneyCard(c: Country) = card().apply {
        addView(text("💱 ငွေလဲနှုန်း တွက်မယ်", 17f, bold = true))
        addView(text(getString(R.string.abroad_rate_note), 12.5f).apply { alpha = .75f })
        val rate = number(if (prefs.rate(c.currency) > 0) Abroad.money(prefs.rate(c.currency)) else "", "1 ${c.symbol} = ? ကျပ်")
        val amount = number("", getString(R.string.abroad_amount_hint, c.symbol))
        val out = text("", 16f, bold = true)
        fun update() {
            val r = parse(rate.text.toString())
            val a = parse(amount.text.toString())
            if (r > 0) prefs.setRate(c.currency, r)
            out.text = when {
                r <= 0 -> getString(R.string.abroad_need_rate)
                a <= 0 -> "1 ${c.symbol} = ${Abroad.kyat(r)}"
                else -> {
                    if (!moneyCounted) { moneyCounted = true; InterestSignals.record(this@AbroadActivity, InterestSignals.Feature.ABROAD_MONEY) }
                    Abroad.toKyatLine(a, c, r) + "\n" + Abroad.fromKyatLine(a, c, r)
                }
            }
        }
        listOf(rate, amount).forEach { it.addTextChangedListener(after { update() }) }
        addView(row(text("1 ${c.symbol} =", 15f), rate, text("ကျပ်", 15f)))
        addView(amount)
        addView(out)
        addView(text(getString(R.string.abroad_both_ways), 12f).apply { alpha = .6f })
        update()
    }

    private fun parse(s: String): Double =
        s.map { if (it in '၀'..'၉') '0' + (it - '၀') else it }.joinToString("").replace(",", "").trim().toDoubleOrNull() ?: 0.0

    private fun number(value: String, hint: String) = EditText(this).apply {
        setText(value)
        this.hint = hint
        inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        textSize = 16f
    }

    private fun emergencyCard(c: Country) = card().apply {
        addView(text("🆘 ${c.nameMy} အရေးပေါ် ဖုန်း", 17f, bold = true))
        c.emergency.forEach { (what, num) ->
            addView(row(
                text(what, 15f),
                MaterialButton(this@AbroadActivity).apply {
                    text = "📞 $num"
                    setOnClickListener { startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$num"))) }
                },
            ))
        }
        addView(text(getString(R.string.abroad_embassy_note), 12f).apply { alpha = .6f })
    }

    private fun phrasebook(c: Country) = card().apply {
        addView(text("💬 စကားပြော (${langName(c.lang)})", 17f, bold = true))
        addView(text(getString(R.string.abroad_phrase_tip), 12.5f).apply { alpha = .75f })
        Abroad.groups.forEach { g ->
            addView(text(g, 13f, bold = true).apply { setPadding(0, (10 * dp).toInt(), 0, (2 * dp).toInt()); alpha = .7f })
            Abroad.phrases.filter { it.group == g }.forEach { p ->
                val (said, sound) = Abroad.textFor(p, c)
                val item = LinearLayout(this@AbroadActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    val pad = (8 * dp).toInt()
                    setPadding(pad, pad, pad, pad)
                    background = GradientDrawable().apply { cornerRadius = 10 * dp; setColor(0x14000000) }
                    addView(text(said, 17f, bold = true))
                    addView(text(if (sound.isEmpty()) p.my else "${p.my} · $sound", 13f).apply { alpha = .75f })
                    setOnClickListener { showBig(said, p.my) }
                }
                addView(item, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = (6 * dp).toInt() })
            }
        }
    }

    private fun showBig(said: String, my: String) {
        InterestSignals.record(this, InterestSignals.Feature.ABROAD_PHRASE)
        val v = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (24 * dp).toInt()
            setPadding(pad, pad, pad, pad)
            addView(text(said, 34f, bold = true).apply { gravity = Gravity.CENTER })
            addView(text(my, 15f).apply { gravity = Gravity.CENTER; alpha = .7f; setPadding(0, (12 * dp).toInt(), 0, 0) })
        }
        AlertDialog.Builder(this)
            .setView(v)
            .setPositiveButton(R.string.converter_copy) { _, _ ->
                (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("phrase", said))
                Toast.makeText(this, R.string.converter_copied, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun langName(lang: String) = when (lang) {
        "th" -> "ထိုင်း"; "ms" -> "မလေး"; "ja" -> "ဂျပန်"; "ko" -> "ကိုရီးယား"; "zh" -> "တရုတ်"; else -> "English"
    }

    private fun text(s: String, size: Float, bold: Boolean = false) = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(getColor(R.color.yitelite_text))
        if (bold) setTypeface(typeface, Typeface.BOLD)
        setLineSpacing(0f, 1.15f)
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        val pad = (14 * dp).toInt()
        setPadding(pad, pad, pad, pad)
        background = GradientDrawable().apply { cornerRadius = 16 * dp; setColor(0xFFFFFFFF.toInt()) }
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = (12 * dp).toInt() }
    }

    private fun row(vararg views: View) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        views.forEachIndexed { i, v ->
            val grow = v is EditText || (i == 0 && views.size == 2)
            addView(v, LinearLayout.LayoutParams(if (grow) 0 else LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT, if (grow) 1f else 0f)
                .apply { marginEnd = (6 * dp).toInt() })
        }
    }

    private fun after(f: () -> Unit) = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
        override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
        override fun afterTextChanged(s: Editable?) = f()
    }
}
