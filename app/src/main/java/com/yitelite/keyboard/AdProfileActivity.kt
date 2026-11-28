package com.yitelite.keyboard

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.materialswitch.MaterialSwitch

class AdProfileActivity : AppCompatActivity() {
    private lateinit var prefs: Prefs
    private lateinit var body: LinearLayout
    private val dp by lazy { resources.displayMetrics.density }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val p = (16 * dp).toInt()
            setPadding(p, p, p, p)
        }
        col.addView(text(getString(R.string.adp_title), 22f, bold = true))
        col.addView(text(getString(R.string.adp_intro), 14f).apply { alpha = .8f })

        col.addView(card().apply {
            addView(MaterialSwitch(this@AdProfileActivity).apply {
                setText(R.string.adp_switch)
                textSize = 16f
                isChecked = prefs.adPersonalized
                setOnCheckedChangeListener { _, on ->
                    prefs.adPersonalized = on
                    if (!on) {
                        prefs.adGender = null
                        prefs.adAge = null
                        prefs.adInterests = emptySet()
                        InterestSignals.reset(this@AdProfileActivity)
                    }
                    render()
                    AdServer.refresh(this@AdProfileActivity, force = true)
                }
            })
            addView(text(getString(R.string.adp_switch_hint), 12.5f).apply { alpha = .7f })
        })

        body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(body)

        col.addView(card().apply {
            addView(text(getString(R.string.adp_never_title), 15f, bold = true))
            addView(text(getString(R.string.adp_never), 13.5f).apply { alpha = .8f })
        })

        setContentView(ScrollView(this).apply { setBackgroundColor(getColor(R.color.yitelite_bg)); addView(col) })
        fitSystemBars()
        render()
    }

    private fun render() {
        body.removeAllViews()
        if (!prefs.adPersonalized) return

        body.addView(card().apply {
            addView(text(getString(R.string.adp_auto_title), 15f, bold = true))
            addView(text(getString(R.string.adp_auto_how), 12.5f).apply { alpha = .7f })
            val inferred = InterestSignals.inferred(this@AdProfileActivity)
            if (inferred.isEmpty()) {
                addView(text(getString(R.string.adp_auto_none), 13.5f).apply { setPadding(0, (8 * dp).toInt(), 0, 0) })
            } else {
                addView(ChipGroup(this@AdProfileActivity).apply {
                    inferred.forEach { id ->
                        addView(Chip(this@AdProfileActivity).apply {
                            text = AdSegments.interests.firstOrNull { it.first == id }?.second ?: id
                            isClickable = false
                        })
                    }
                })
            }
            addView(MaterialButton(this@AdProfileActivity, null, com.google.android.material.R.attr.borderlessButtonStyle).apply {
                setText(R.string.adp_auto_reset)
                setOnClickListener {
                    InterestSignals.reset(this@AdProfileActivity)
                    render()
                    AdServer.refresh(this@AdProfileActivity, force = true)
                }
            })
        })

        if (!SHOW_MANUAL_PROFILE) return
        val extras = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val hasExtras = prefs.adGender != null || prefs.adAge != null || prefs.adInterests.isNotEmpty()
        extras.visibility = if (hasExtras) View.VISIBLE else View.GONE
        body.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            setText(R.string.adp_extra_btn)
            setOnClickListener { extras.visibility = if (extras.visibility == View.VISIBLE) View.GONE else View.VISIBLE }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = (12 * dp).toInt() }
        })
        extras.addView(card().apply {
            addView(text(getString(R.string.adp_extra_hint), 12.5f).apply { alpha = .7f })
            addView(text(getString(R.string.adp_gender), 15f, bold = true).apply { setPadding(0, (8 * dp).toInt(), 0, 0) })
            addView(single(AdSegments.genders, prefs.adGender) { prefs.adGender = it })
            addView(text(getString(R.string.adp_age), 15f, bold = true).apply { setPadding(0, (12 * dp).toInt(), 0, 0) })
            addView(single(AdSegments.ages, prefs.adAge) { prefs.adAge = it })
            addView(text(getString(R.string.adp_under18), 12f).apply { alpha = .65f })
            addView(text(getString(R.string.adp_interests), 15f, bold = true).apply { setPadding(0, (12 * dp).toInt(), 0, 0) })
            addView(ChipGroup(this@AdProfileActivity).apply {
                AdSegments.interests.forEach { (id, label) ->
                    addView(Chip(this@AdProfileActivity).apply {
                        text = label
                        isCheckable = true
                        isChecked = id in prefs.adInterests
                        setOnCheckedChangeListener { _, on ->
                            prefs.adInterests = if (on) prefs.adInterests + id else prefs.adInterests - id
                            AdServer.refresh(this@AdProfileActivity, force = true)
                        }
                    })
                }
            })
        })
        body.addView(extras)
    }

    companion object {
        private const val SHOW_MANUAL_PROFILE = false
    }

    private fun single(options: List<Pair<String, String>>, current: String?, save: (String?) -> Unit) =
        ChipGroup(this).apply {
            isSingleSelection = true
            options.forEach { (id, label) ->
                addView(Chip(this@AdProfileActivity).apply {
                    this.id = View.generateViewId()
                    tag = id
                    text = label
                    isCheckable = true
                    isChecked = id == current
                })
            }
            setOnCheckedStateChangeListener { g, ids ->
                save(ids.firstOrNull()?.let { g.findViewById<Chip>(it)?.tag as? String })
                AdServer.refresh(this@AdProfileActivity, force = true)
            }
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
        val p = (14 * dp).toInt()
        setPadding(p, p, p, p)
        background = GradientDrawable().apply { cornerRadius = 16 * dp; setColor(0xFFFFFFFF.toInt()) }
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = (12 * dp).toInt() }
    }
}
