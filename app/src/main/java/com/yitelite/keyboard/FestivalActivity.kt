package com.yitelite.keyboard

import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.io.File
import java.io.FileOutputStream

class FestivalActivity : AppCompatActivity() {
    private lateinit var fortuneView: FortuneView
    private lateinit var progress: ProgressBar
    private var fortune: Fortune? = null
    private var festival: Festival = Festivals.upcoming().first
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_festival)
        fitSystemBars()
        InterestSignals.record(this, InterestSignals.Feature.FESTIVAL)
        fortuneView = findViewById(R.id.fortuneView)
        progress = findViewById(R.id.progress)
        val input = findViewById<EditText>(R.id.nameInput)
        val title = findViewById<TextView>(R.id.festTitle)
        intent.getStringExtra(EXTRA_FESTIVAL)?.let { festival = Festivals.byId(it) }

        val chips = findViewById<ChipGroup>(R.id.festChips)
        Festivals.all.forEach { f ->
            chips.addView(Chip(this).apply {
                id = View.generateViewId()
                text = "${f.emoji} ${f.nameMy}"
                isCheckable = true
                isChecked = f == festival
                tag = f.id
            })
        }
        fun showTitle() { title.text = "${festival.emoji} ${festival.header}" }
        showTitle()

        val tell: () -> Unit = {
            val name = input.text.toString().trim()
            if (name.isEmpty()) {
                input.error = getString(R.string.fortune_need_name)
            } else {
                val f = FortuneTeller.tell(name, festival)
                fortune = f
                fortuneView.fortune = f
                fortuneView.visibility = View.VISIBLE
                findViewById<View>(R.id.shareRow).visibility = View.VISIBLE
            }
        }
        findViewById<View>(R.id.btnTell).setOnClickListener { tell() }
        chips.setOnCheckedStateChangeListener { group, ids ->
            val chip = ids.firstOrNull()?.let { group.findViewById<Chip>(it) } ?: return@setOnCheckedStateChangeListener
            festival = Festivals.byId(chip.tag as String)
            showTitle()
            if (fortune != null) tell()
        }
        input.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_GO) { tell(); true } else false
        }
        findViewById<View>(R.id.btnReplay).setOnClickListener { fortuneView.fortune = fortune }
        findViewById<View>(R.id.btnTikTok).setOnClickListener { makeVideoAndShare() }
        findViewById<View>(R.id.btnImage).setOnClickListener { shareImage() }
    }

    private fun shareDir() = TikTokShare.dir(this)
    private fun uriFor(file: File): Uri = TikTokShare.uriFor(this, file)

    private fun makeVideoAndShare() {
        val f = fortune ?: return
        if (busy) return
        busy = true
        progress.progress = 0
        progress.visibility = View.VISIBLE
        toast(getString(R.string.making_video))
        Thread {
            val file = File(shareDir(), "yitelite_${f.festival.id}.mp4")
            val ok = try {
                val w = 720
                val h = 1280
                val fps = 30
                val bg = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                f.festival.scene(Canvas(bg), w.toFloat(), h.toFloat())
                val frames = ((FortuneRenderer.DURATION + 1.5f) * fps).toInt()
                VideoMaker.make(file, w, h, fps, frames, { pr -> runOnUiThread { progress.progress = (pr * 100).toInt() } }) { canvas, i ->
                    FortuneRenderer.draw(canvas, f, w.toFloat(), h.toFloat(), bg, i / fps.toFloat())
                }
                bg.recycle()
                true
            } catch (e: Exception) {
                false
            }
            runOnUiThread {
                busy = false
                progress.visibility = View.GONE
                if (ok) share(uriFor(file), "video/mp4", f)
                else shareImage()
            }
        }.start()
    }

    private fun shareImage() {
        val f = fortune ?: return
        val w = 1080
        val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        FortuneRenderer.draw(Canvas(bmp), f, w.toFloat(), h.toFloat(), null, 100f)
        val file = File(shareDir(), "yitelite_${f.festival.id}.png")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bmp.recycle()
        share(uriFor(file), "image/png", f)
    }

    private fun share(uri: Uri, mime: String, f: Fortune) = TikTokShare.share(this, uri, mime, FortuneTeller.caption(f))

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_LONG).show()

    companion object {
        const val EXTRA_FESTIVAL = "festival"
    }
}
