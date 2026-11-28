package com.yitelite.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.Gravity
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.exifinterface.media.ExifInterface
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.io.File
import java.io.FileOutputStream
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

class FilterStudioActivity : AppCompatActivity() {
    private lateinit var view: FilterView
    private lateinit var status: TextView
    private lateinit var progress: ProgressBar
    private val state by lazy { FilterState(placeholder()) }
    private var hasPhoto = false
    private var busy = false
    private var cameraFile: File? = null

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let(::open) }
    private val takePhoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val f = cameraFile
        if (ok && f != null) open(Uri.fromFile(f))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildLayout())
        fitSystemBars()
        view.state = state
        InterestSignals.record(this, InterestSignals.Feature.FILTER_OPEN)
        status.setText(R.string.filter_hint_pick)
    }

    private fun buildLayout(): View {
        val dp = resources.displayMetrics.density
        val pad = (12 * dp).toInt()
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            setBackgroundColor(getColor(R.color.yitelite_bg))
        }
        col.addView(TextView(this).apply {
            setText(R.string.filter_title)
            textSize = 20f
            setTextColor(getColor(R.color.yitelite_text))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
        status = TextView(this).apply { setTextColor(getColor(R.color.yitelite_text)); alpha = .75f; textSize = 13f }
        col.addView(status)

        view = FilterView(this)
        col.addView(FrameLayout(this).apply {
            addView(view, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f).apply { topMargin = pad / 2; bottomMargin = pad / 2 })

        col.addView(chipRow(Looks.all.map { it.id to it.name }, single = true, checked = setOf(state.look.id)) { ids ->
            state.look = Looks.all.first { it.id == ids.first() }
        })
        val frames = Festivals.all.map { it.id to "${it.emoji} ${it.nameMy}" } + (NO_FRAME to getString(R.string.filter_no_frame))
        col.addView(chipRow(frames, single = true, checked = setOf(state.festival?.id ?: NO_FRAME)) { ids ->
            state.festival = ids.first().takeIf { it != NO_FRAME }?.let { Festivals.byId(it) }
        })
        col.addView(chipRow(FaceStickers.all.map { it.id to it.name }, single = false, checked = state.stickers) { ids ->
            if ("thanaka" in ids && "thanaka" !in state.stickers) InterestSignals.record(this, InterestSignals.Feature.FILTER_THANAKA)
            state.stickers.clear(); state.stickers.addAll(ids)
        })

        fun button(label: Int, tonal: Boolean, onClick: () -> Unit) = MaterialButton(
            this, null, if (tonal) com.google.android.material.R.attr.materialButtonOutlinedStyle else com.google.android.material.R.attr.materialButtonStyle
        ).apply { setText(label); setOnClickListener { onClick() } }
        fun row(vararg views: View) = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            views.forEachIndexed { i, v ->
                addView(v, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { if (i > 0) marginStart = pad / 2 })
            }
        }
        col.addView(row(
            button(R.string.filter_pick, true) { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            button(R.string.filter_camera, true) { launchCamera() },
        ))
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply { max = 100; visibility = View.GONE }
        col.addView(progress)
        col.addView(row(
            button(R.string.filter_video, false) { makeVideoAndShare() },
            button(R.string.filter_image, true) { shareImage() },
        ))
        return col
    }

    private fun chipRow(items: List<Pair<String, String>>, single: Boolean, checked: Set<String>, onChange: (List<String>) -> Unit): View {
        val group = ChipGroup(this).apply {
            isSingleLine = true
            isSingleSelection = single
            isSelectionRequired = single
        }
        items.forEach { (id, label) ->
            group.addView(Chip(this).apply {
                this.id = View.generateViewId()
                text = label
                tag = id
                isCheckable = true
                isChecked = id in checked
            })
        }
        group.setOnCheckedStateChangeListener { g, ids ->
            val tags = ids.mapNotNull { g.findViewById<Chip>(it)?.tag as? String }
            if (single && tags.isEmpty()) return@setOnCheckedStateChangeListener
            onChange(tags)
            view.invalidate()
        }
        return HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(group) }
    }

    private fun placeholder(): Bitmap {
        val bmp = Bitmap.createBitmap(720, 1280, Bitmap.Config.ARGB_8888)
        Festivals.upcoming().first.scene(Canvas(bmp), 720f, 1280f)
        return bmp
    }

    private fun launchCamera() {
        val f = File(File(cacheDir, "camera").apply { mkdirs() }, "photo.jpg")
        cameraFile = f
        takePhoto.launch(TikTokShare.uriFor(this, f))
    }

    private fun open(uri: Uri) {
        status.setText(R.string.filter_finding)
        Thread {
            val bmp = decode(uri)
            runOnUiThread {
                if (bmp == null) {
                    status.setText(R.string.filter_load_failed)
                    return@runOnUiThread
                }
                state.photo = bmp
                state.anchors.clear()
                hasPhoto = true
                view.restart()
                FaceFinder.find(bmp) { faces ->
                    state.anchors.clear()
                    if (faces.isEmpty()) {
                        state.anchors.add(FaceFinder.fallback(bmp))
                        status.setText(R.string.filter_no_face)
                    } else {
                        state.anchors.addAll(faces)
                        status.text = getString(R.string.filter_faces, faces.size)
                    }
                    view.invalidate()
                }
            }
        }.start()
    }

    private fun decode(uri: Uri): Bitmap? = try {
        val bmp = if (Build.VERSION.SDK_INT >= 28) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { dec, info, _ ->
                dec.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val k = min(1f, MAX_SIDE / max(info.size.width, info.size.height).toFloat())
                dec.setTargetSize(max(1, (info.size.width * k).toInt()), max(1, (info.size.height * k).toInt()))
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
            val raw = contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
            }
            raw?.let { upright(uri, it) }
        }
        when {
            bmp == null -> null
            bmp.config == Bitmap.Config.ARGB_8888 -> bmp
            else -> bmp.copy(Bitmap.Config.ARGB_8888, false)
        }
    } catch (_: Exception) {
        null
    } catch (_: OutOfMemoryError) {
        null
    }

    private fun upright(uri: Uri, bmp: Bitmap): Bitmap {
        val deg = contentResolver.openInputStream(uri)?.use { ExifInterface(it).rotationDegrees } ?: 0
        if (deg == 0) return bmp
        val m = Matrix().apply { postRotate(deg.toFloat()) }
        return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
    }

    private fun caption(): String {
        val f = state.festival
        val tags = buildList {
            add("#YiteLiteFilter")
            f?.let { add(it.hashtag) }
            if ("thanaka" in state.stickers && state.anchors.isNotEmpty()) add("#ThanakaChallenge")
            add("#Myanmar"); add("#fyp")
        }
        return listOfNotNull(f?.greetings?.first(), "📸", tags.joinToString(" ")).joinToString(" ")
    }

    private fun ready(): Boolean {
        if (busy) return false
        if (!hasPhoto) { Toast.makeText(this, R.string.filter_hint_pick, Toast.LENGTH_SHORT).show(); return false }
        return true
    }

    private fun makeVideoAndShare() {
        if (!ready()) return
        busy = true
        view.paused = true
        progress.progress = 0
        progress.visibility = View.VISIBLE
        Toast.makeText(this, R.string.making_video, Toast.LENGTH_SHORT).show()
        val file = File(TikTokShare.dir(this), "yitelite_filter.mp4")
        InterestSignals.record(this, InterestSignals.Feature.FILTER_VIDEO)
        Thread {
            val ok = try {
                val w = 720; val h = 1280; val fps = 30
                val frames = ((FilterRenderer.DURATION + 1f) * fps).toInt()
                VideoMaker.make(file, w, h, fps, frames, { pr -> runOnUiThread { progress.progress = (pr * 100).toInt() } }) { canvas, i ->
                    FilterRenderer.draw(canvas, state, w.toFloat(), h.toFloat(), i / fps.toFloat())
                }
                true
            } catch (_: Exception) {
                false
            }
            runOnUiThread {
                busy = false
                view.paused = false
                progress.visibility = View.GONE
                if (ok) TikTokShare.share(this, TikTokShare.uriFor(this, file), "video/mp4", caption())
                else shareImage()
            }
        }.start()
    }

    private fun shareImage() {
        if (!hasPhoto) { ready(); return }
        val w = 1080; val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        FilterRenderer.draw(Canvas(bmp), state, w.toFloat(), h.toFloat(), 2.5f)
        val file = File(TikTokShare.dir(this), "yitelite_filter.jpg")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        bmp.recycle()
        TikTokShare.share(this, TikTokShare.uriFor(this, file), "image/jpeg", caption())
    }

    companion object {
        private const val NO_FRAME = "none"
        private const val MAX_SIDE = 1600
    }
}

@SuppressLint("ViewConstructor")
class FilterView(context: Context) : View(context) {
    var state: FilterState? = null
        set(v) { field = v; restart() }
    var paused = false
        set(v) {
            if (v && !field && width > 0 && height > 0) {
                snapshot = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { render(Canvas(it)) }
            }
            field = v
            if (!v) { snapshot?.recycle(); snapshot = null }
            invalidate()
        }
    private var snapshot: Bitmap? = null

    private var start = SystemClock.uptimeMillis()
    private var time = 0f
    private val inv = Matrix()
    private val pt = FloatArray(2)
    private var dragging: FaceAnchor? = null
    private var lastX = 0f
    private var lastY = 0f

    fun restart() { start = SystemClock.uptimeMillis(); invalidate() }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = MeasureSpec.getSize(heightMeasureSpec)
        if (w * 16 <= h * 9) setMeasuredDimension(w, w * 16 / 9) else setMeasuredDimension(h * 9 / 16, h)
    }

    override fun onDraw(canvas: Canvas) {
        if (paused) { snapshot?.let { canvas.drawBitmap(it, 0f, 0f, null) }; return }
        time = ((SystemClock.uptimeMillis() - start) / 1000f) % (FilterRenderer.DURATION + 1.5f)
        render(canvas)
        postInvalidateOnAnimation()
    }

    private fun render(canvas: Canvas) {
        val st = state ?: return
        canvas.save()
        canvas.scale(width / 360f, width / 360f)
        FilterRenderer.draw(canvas, st, 360f, 360f * height / width, time)
        canvas.restore()
    }

    private fun toPhoto(x: Float, y: Float): FloatArray {
        val st = state!!
        val k = 360f / width
        FilterRenderer.photoMatrix(st.photo, 360f, 360f * height / width, time).invert(inv)
        pt[0] = x * k; pt[1] = y * k
        inv.mapPoints(pt)
        return pt
    }

    private val scaler = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(d: ScaleGestureDetector): Boolean {
            dragging?.let { it.scale = (it.scale * d.scaleFactor).coerceIn(.4f, 3f) }
            return true
        }
    })

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val st = state ?: return false
        if (paused || st.anchors.isEmpty()) return false
        scaler.onTouchEvent(e)
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val p = toPhoto(e.x, e.y)
                dragging = st.anchors.minByOrNull { hypot(it.cx - p[0], it.cy - p[1]) }
                lastX = p[0]; lastY = p[1]
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> if (!scaler.isInProgress && e.pointerCount == 1) {
                val p = toPhoto(e.x, e.y)
                dragging?.moveBy(p[0] - lastX, p[1] - lastY)
                lastX = p[0]; lastY = p[1]
            }
            MotionEvent.ACTION_POINTER_UP -> {
                val i = if (e.actionIndex == 0) 1 else 0
                val p = toPhoto(e.getX(i), e.getY(i))
                lastX = p[0]; lastY = p[1]
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> dragging = null
        }
        return true
    }
}
