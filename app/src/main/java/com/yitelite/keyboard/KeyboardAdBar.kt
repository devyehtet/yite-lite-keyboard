package com.yitelite.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.SystemClock
import android.text.InputType
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

@SuppressLint("ViewConstructor")
class KeyboardAdBar(context: Context) : FrameLayout(context) {
    private val dp = resources.displayMetrics.density
    private var hiddenUntil = 0L
    private var wantVisible = false
    private var shown: HouseAd? = null
    private var started = false

    private val icon = TextView(context).apply {
        gravity = Gravity.CENTER
        textSize = 20f
        setTextColor(Color.WHITE)
    }
    private val image = ImageView(context).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
    private val iconBox = FrameLayout(context).apply {
        addView(icon, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(image, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        clipToOutline = true
    }
    private val title = TextView(context).apply {
        textSize = 14f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(0xFF2B1A22.toInt())
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }
    private val body = TextView(context).apply {
        textSize = 11.5f
        setTextColor(0xFF7A6470.toInt())
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }
    private val cta = TextView(context).apply {
        textSize = 12.5f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        val p = (12 * dp).toInt()
        setPadding(p, 0, p, 0)
        maxLines = 1
    }

    private val label = TextView(context).apply {
        text = context.getString(R.string.ad_label)
        textSize = 9f
        setPadding((4 * dp).toInt(), 0, (4 * dp).toInt(), 0)
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.argb(140, 0, 0, 0))
        setOnClickListener { openSettings() }
    }

    private val close = TextView(context).apply {
        text = "✕"
        textSize = 12f
        gravity = Gravity.CENTER
        setTextColor(0xFF7A6470.toInt())
        contentDescription = context.getString(R.string.ad_close)
        setOnClickListener {
            hiddenUntil = SystemClock.elapsedRealtime() + HIDE_MS
            update()
        }
    }

    private val onFeed: () -> Unit = { if (shown == null) showNext() }

    init {
        visibility = View.GONE
        setBackgroundColor(Color.WHITE)
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding((8 * dp).toInt(), 0, (30 * dp).toInt(), 0)
            setOnClickListener { click() }
        }
        val s = (38 * dp).toInt()
        row.addView(iconBox, LinearLayout.LayoutParams(s, s))
        val texts = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((10 * dp).toInt(), 0, (8 * dp).toInt(), 0)
            addView(title)
            addView(body)
        }
        row.addView(texts, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(cta, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, (30 * dp).toInt()))
        cta.setOnClickListener { click() }
        addView(row, LayoutParams(LayoutParams.MATCH_PARENT, (52 * dp).toInt()))
        addView(label, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.START))
        val c = (28 * dp).toInt()
        addView(close, LayoutParams(c, c, Gravity.TOP or Gravity.END))
    }

    fun start() {
        if (started) return
        started = true
        AdServer.listeners.add(onFeed)
        AdServer.refresh(context)
    }

    fun onField(info: EditorInfo?, packageName: String) {
        wantVisible = allowedFor(info, packageName) && SystemClock.elapsedRealtime() >= hiddenUntil
        AdServer.refresh(context)
        if (wantVisible) showNext() else update()
    }

    fun destroy() {
        AdServer.listeners.remove(onFeed)
        started = false
    }

    private fun showNext() {
        val ad = AdServer.pick(context, notId = shown?.id)
        shown = ad
        if (ad != null) {
            bind(ad)
            if (wantVisible) {
                AdServer.report(context, ad, "impression")
                AdCaps.add(context, ad)
            }
        }
        update()
    }

    private fun bind(ad: HouseAd) {
        title.text = ad.title
        body.text = ad.body ?: ad.advertiser
        body.visibility = View.VISIBLE
        cta.text = ad.cta
        cta.background = GradientDrawable().apply { cornerRadius = 15 * dp; setColor(ad.color) }
        iconBox.background = GradientDrawable().apply { cornerRadius = 9 * dp; setColor(ad.color) }
        icon.text = ad.icon ?: "❀"
        image.setImageDrawable(null)
        image.visibility = View.GONE
        AdServer.image(context, ad) { bmp ->
            if (bmp != null && shown?.id == ad.id) {
                image.setImageBitmap(bmp)
                image.visibility = View.VISIBLE
            }
        }
    }

    private fun click() {
        val ad = shown ?: return
        if (!AdServer.allowedUrl(ad.url)) return
        val cid = java.util.UUID.randomUUID().toString()
        val uri = Uri.parse(AdServer.withClickId(ad.url, cid))
        AdServer.report(context, ad, "click", cid)
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }

    private fun openSettings() {
        context.startActivity(Intent(context, AdProfileActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun update() {
        val show = wantVisible && shown != null && SystemClock.elapsedRealtime() >= hiddenUntil
        visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun allowedFor(info: EditorInfo?, ownPackage: String): Boolean {
        if (info == null) return false
        if (info.packageName == ownPackage) return false
        val type = info.inputType
        val cls = type and InputType.TYPE_MASK_CLASS
        val variation = type and InputType.TYPE_MASK_VARIATION
        if (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE || cls == InputType.TYPE_CLASS_DATETIME) return false
        if (cls == InputType.TYPE_CLASS_TEXT && variation in SENSITIVE_TEXT) return false
        if ((info.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0) return false
        return true
    }

    companion object {
        private const val HIDE_MS = 30 * 60 * 1000L
        private val SENSITIVE_TEXT = setOf(
            InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
        )
    }
}
