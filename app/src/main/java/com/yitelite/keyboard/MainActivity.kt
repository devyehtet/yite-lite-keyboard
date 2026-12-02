package com.yitelite.keyboard

import android.content.Intent
import com.google.android.material.button.MaterialButtonToggleGroup
import android.widget.LinearLayout
import android.view.View
import android.view.Gravity
import android.graphics.drawable.GradientDrawable
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.io.FileOutputStream
import kotlin.math.max

class MainActivity : AppCompatActivity() {
    private lateinit var prefs: Prefs
    private lateinit var adapter: ThemeAdapter
    private val seenSponsored = mutableSetOf<Int>()
    private val onFeed: () -> Unit = { adapter.setSponsored(AdServer.themes()) }
    private lateinit var step1: TextView
    private lateinit var step2: TextView

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) importPhoto(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        fitSystemBars()
        prefs = Prefs(this)

        step1 = findViewById(R.id.step1Status)
        step2 = findViewById(R.id.step2Status)
        findViewById<MaterialButton>(R.id.btnEnable).setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        findViewById<MaterialButton>(R.id.btnSelect).setOnClickListener {
            getSystemService(InputMethodManager::class.java).showInputMethodPicker()
        }

        adapter = ThemeAdapter(this, prefs, onShown = { ad ->
            if (seenSponsored.add(ad.id)) AdServer.report(this, ad, "impression")
        }) { theme ->
            val sponsor = adapter.sponsoredAd(theme.id)
            if (theme.id == Themes.PHOTO_ID && !Themes.photoFile(this).exists()) {
                pickImage.launch("image/*")
            } else if (sponsor != null) {
                SponsoredThemes.choose(this, sponsor)
                AdServer.report(this, sponsor, "click")
                adapter.refresh()
            } else {
                prefs.themeId = theme.id
                if (theme.id.startsWith("city_")) InterestSignals.record(this, InterestSignals.Feature.CITY_THEME)
                adapter.refresh()
            }
        }
        findViewById<RecyclerView>(R.id.themeList).apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            isNestedScrollingEnabled = false
            adapter = this@MainActivity.adapter
        }
        findViewById<MaterialButton>(R.id.btnPhoto).setOnClickListener { pickImage.launch("image/*") }

        buildFontPicker()
        findViewById<MaterialButton>(R.id.btnAdChoices).setOnClickListener {
            startActivity(Intent(this, AdProfileActivity::class.java))
        }

        bindLanguage(R.id.cbEnglish, Prefs.LANG_EN)
        bindLanguage(R.id.cbBurmese, Prefs.LANG_MY)

        bindSwitch(R.id.swSound, prefs.sound) { prefs.sound = it }
        bindSwitch(R.id.swVibrate, prefs.vibrate) { prefs.vibrate = it }
        bindSwitch(R.id.swNumberRow, prefs.numberRow) { prefs.numberRow = it }
        bindSwitch(R.id.swVisual, prefs.burmeseVisualOrder) { prefs.burmeseVisualOrder = it }
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
        AdServer.listeners.add(onFeed)
        adapter.setSponsored(AdServer.themes())
        AdServer.refresh(this)
    }

    override fun onPause() {
        super.onPause()
        AdServer.listeners.remove(onFeed)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) updateStatus()
    }

    private fun updateStatus() {
        val imm = getSystemService(InputMethodManager::class.java)
        val enabled = imm.enabledInputMethodList.any { it.packageName == packageName }
        val current = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD) ?: ""
        val selected = current.startsWith("$packageName/")
        step1.text = if (enabled) "✓ 1. Yite Lite - Keyboard is turned on" else getString(R.string.step1)
        step2.text = if (selected) "✓ 2. Yite Lite - Keyboard is your keyboard" else getString(R.string.step2)
        findViewById<MaterialButton>(R.id.btnSelect).isEnabled = enabled
    }

    private val fontCards = ArrayList<Pair<String, View>>()

    private fun buildFontPicker() {
        val dp = resources.displayMetrics.density
        val list = findViewById<LinearLayout>(R.id.fontList)
        KeyFonts.all.forEach { style ->
            val face = KeyFonts.typeface(this, style.id)
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                val pad = (8 * dp).toInt()
                setPadding(pad, pad, pad, pad)
                addView(TextView(this@MainActivity).apply {
                    text = "ကခဂ Aa"
                    typeface = face
                    textSize = 21f
                    maxLines = 1
                    setTextColor(getColor(R.color.yitelite_text))
                    gravity = Gravity.CENTER
                })
                addView(TextView(this@MainActivity).apply {
                    text = "${style.nameMy} · ${style.nameEn}"
                    textSize = 12f
                    alpha = .75f
                    setTextColor(getColor(R.color.yitelite_text))
                    gravity = Gravity.CENTER
                    setPadding(0, (4 * dp).toInt(), 0, 0)
                })
                setOnClickListener {
                    prefs.fontId = style.id
                    if (style.id != "system") InterestSignals.record(this@MainActivity, InterestSignals.Feature.KEY_FONT)
                    refreshFontCards()
                }
            }
            list.addView(card, LinearLayout.LayoutParams((118 * dp).toInt(), (96 * dp).toInt()).apply {
                marginStart = (6 * dp).toInt()
                marginEnd = (2 * dp).toInt()
            })
            fontCards.add(style.id to card)
        }
        refreshFontCards()

        val sizes = listOf(R.id.fontSmall, R.id.fontNormal, R.id.fontLarge)
        val group = findViewById<MaterialButtonToggleGroup>(R.id.fontSize)
        group.check(sizes[prefs.fontSize])
        group.addOnButtonCheckedListener { _, id, checked ->
            if (checked) prefs.fontSize = sizes.indexOf(id).coerceAtLeast(0)
        }
    }

    private fun refreshFontCards() {
        val dp = resources.displayMetrics.density
        val current = KeyFonts.byId(prefs.fontId).id
        fontCards.forEach { (id, card) ->
            val on = id == current
            card.background = GradientDrawable().apply {
                cornerRadius = 16 * dp
                setColor(0xFFFFFFFF.toInt())
                setStroke((if (on) 2.5f * dp else 1f * dp).toInt(), if (on) getColor(R.color.yitelite_pink) else 0x22000000)
            }
        }
    }

    private fun bindSwitch(id: Int, value: Boolean, onChange: (Boolean) -> Unit) {
        val sw = findViewById<CompoundButton>(id)
        sw.isChecked = value
        sw.setOnCheckedChangeListener { _, checked -> onChange(checked) }
    }

    private fun bindLanguage(id: Int, lang: String) {
        val cb = findViewById<CheckBox>(id)
        cb.isChecked = lang in prefs.languages
        cb.setOnCheckedChangeListener { button, checked ->
            val current = prefs.languages.toMutableSet()
            if (checked) current.add(lang) else current.remove(lang)
            if (current.isEmpty()) {
                button.isChecked = true
                Toast.makeText(this, R.string.need_one_lang, Toast.LENGTH_SHORT).show()
                return@setOnCheckedChangeListener
            }
            prefs.languages = current.toList()
        }
    }

    private fun importPhoto(uri: Uri) {
        Thread {
            val ok = try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                var sample = 1
                while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1440) sample *= 2
                val bmp = contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
                }
                if (bmp == null) {
                    false
                } else {
                    FileOutputStream(Themes.photoFile(this)).use { bmp.compress(Bitmap.CompressFormat.JPEG, 90, it) }
                    bmp.recycle()
                    true
                }
            } catch (e: Exception) {
                false
            }
            runOnUiThread {
                if (ok) {
                    prefs.photoVersion = prefs.photoVersion + 1
                    prefs.themeId = Themes.PHOTO_ID
                    adapter.refresh()
                } else {
                    Toast.makeText(this, "Couldn't open that picture", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
}
