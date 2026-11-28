package com.yitelite.keyboard

import android.Manifest
import android.app.WallpaperManager
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.tabs.TabLayout

class EditorActivity : AppCompatActivity() {
    private lateinit var designView: DesignView
    private lateinit var design: Design
    private var exportW = 1080
    private var exportH = 2340

    private val askStorage = registerForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) saveToGallery() else toast(getString(R.string.failed))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editor)
        fitSystemBars()

        val dm = DisplayMetrics()
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getRealMetrics(dm)
        exportW = minOf(dm.widthPixels, dm.heightPixels)
        exportH = maxOf(dm.widthPixels, dm.heightPixels)

        design = Design(intent.getStringExtra(EXTRA_WALLPAPER) ?: Wallpapers.all.first().id)
        design.myanmarClock = Prefs(this).sp.getBoolean(HomeActivity.KEY_MY_CLOCK, false)
        design.captionColor = Wallpapers.byId(design.wallpaperId).textColor
        designView = findViewById(R.id.designView)
        designView.aspect = exportH.toFloat() / exportW
        designView.design = design

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnSave).setOnClickListener { onSave() }
        findViewById<View>(R.id.btnSet).setOnClickListener { onSetWallpaper() }

        setUpBackgrounds()
        setUpStickers()
        setUpText()
        setUpTabs()
    }

    private fun setUpTabs() {
        val tabs = findViewById<TabLayout>(R.id.tabs)
        val panels = listOf<View>(findViewById(R.id.backgroundList), findViewById(R.id.stickerList), findViewById(R.id.textPanel))
        listOf(R.string.tab_background, R.string.tab_sticker, R.string.tab_text).forEach { tabs.addTab(tabs.newTab().setText(it)) }
        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                panels.forEachIndexed { i, v -> v.visibility = if (i == tab.position) View.VISIBLE else View.GONE }
            }
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })
    }

    private fun setUpBackgrounds() {
        val list = findViewById<RecyclerView>(R.id.backgroundList)
        list.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        val dp = resources.displayMetrics.density
        list.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val card = WallpaperCardView(parent.context).apply {
                    showClock = false
                    layoutParams = RecyclerView.LayoutParams((78 * dp).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                        marginEnd = (8 * dp).toInt()
                    }
                }
                return object : RecyclerView.ViewHolder(card) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val wp = Wallpapers.all[position]
                val card = holder.itemView as WallpaperCardView
                card.wallpaper = wp
                card.alpha = if (wp.id == design.wallpaperId) 1f else .85f
                card.setOnClickListener {
                    val oldDefault = Wallpapers.byId(design.wallpaperId).textColor
                    if (design.captionColor == oldDefault) design.captionColor = wp.textColor
                    design.wallpaperId = wp.id
                    designView.invalidate()
                    notifyDataSetChanged()
                }
            }

            override fun getItemCount() = Wallpapers.all.size
        }
    }

    private fun setUpStickers() {
        val list = findViewById<RecyclerView>(R.id.stickerList)
        list.layoutManager = GridLayoutManager(this, 5)
        val dp = resources.displayMetrics.density
        val types = StickerType.entries
        list.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val v = StickerTileView(parent.context).apply {
                    layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (64 * dp).toInt())
                }
                return object : RecyclerView.ViewHolder(v) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val tile = holder.itemView as StickerTileView
                tile.type = types[position]
                tile.contentDescription = types[position].label
                tile.setOnClickListener { designView.addSticker(types[position]) }
            }

            override fun getItemCount() = types.size
        }
    }

    private fun setUpText() {
        val input = findViewById<EditText>(R.id.captionInput)
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                design.caption = s?.toString() ?: ""
                designView.invalidate()
            }
        })

        val dp = resources.displayMetrics.density
        val row = findViewById<LinearLayout>(R.id.colorRow)
        val colors = listOf("#FFFFFF", "#2B2420", "#FFD54F", "#FF5C8A", "#EC6A92", "#8E6CCF", "#3FA37B", "#4FC3F7", "#E53935")
        for (hex in colors) {
            val color = Color.parseColor(hex)
            val swatch = View(this).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(color)
                    setStroke((1 * dp).toInt(), Color.parseColor("#33000000"))
                }
                setOnClickListener { design.captionColor = color; designView.invalidate() }
            }
            row.addView(swatch, LinearLayout.LayoutParams((32 * dp).toInt(), (32 * dp).toInt()).apply {
                marginEnd = (8 * dp).toInt()
                gravity = Gravity.CENTER_VERTICAL
            })
        }

        val fonts = findViewById<ChipGroup>(R.id.fontChips)
        listOf("Sans", "Serif", "Script").forEachIndexed { i, name ->
            fonts.addView(Chip(this).apply {
                id = View.generateViewId()
                text = name
                isCheckable = true
                isChecked = i == 0
                typeface = DesignRenderer.typeface(i)
                setOnClickListener { design.captionFont = i; designView.invalidate() }
            })
        }

        findViewById<CompoundButton>(R.id.swClock).apply {
            isChecked = design.showClock
            setOnCheckedChangeListener { _, c -> design.showClock = c; designView.invalidate() }
        }
        findViewById<CompoundButton>(R.id.swClockMy).apply {
            isChecked = design.myanmarClock
            setOnCheckedChangeListener { _, c -> design.myanmarClock = c; designView.invalidate() }
        }
    }

    private fun renderExport(): Bitmap {
        val bmp = Bitmap.createBitmap(exportW, exportH, Bitmap.Config.ARGB_8888)
        DesignRenderer.draw(Canvas(bmp), design, exportW.toFloat(), exportH.toFloat(), null, export = true)
        return bmp
    }

    private fun onSave() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        ) {
            askStorage.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            saveToGallery()
        }
    }

    private fun saveToGallery() {
        Thread {
            val ok = try {
                val bmp = renderExport()
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "yitelite_${System.currentTimeMillis()}.png")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/YiteLite")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }
                val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("insert failed")
                contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    contentResolver.update(uri, values, null, null)
                }
                bmp.recycle()
                true
            } catch (e: Exception) {
                false
            }
            runOnUiThread { toast(getString(if (ok) R.string.saved else R.string.failed)) }
        }.start()
    }

    private fun onSetWallpaper() {
        val options = arrayOf(getString(R.string.where_home), getString(R.string.where_lock), getString(R.string.where_both))
        AlertDialog.Builder(this)
            .setTitle(R.string.set_where)
            .setItems(options) { _, which ->
                val flags = when (which) {
                    0 -> WallpaperManager.FLAG_SYSTEM
                    1 -> WallpaperManager.FLAG_LOCK
                    else -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                }
                Thread {
                    val ok = try {
                        val bmp = renderExport()
                        WallpaperManager.getInstance(this).setBitmap(bmp, null, true, flags)
                        InterestSignals.record(this, InterestSignals.Feature.WALLPAPER)
                        bmp.recycle()
                        true
                    } catch (e: Exception) {
                        false
                    }
                    runOnUiThread { toast(getString(if (ok) R.string.set_done else R.string.failed)) }
                }.start()
            }
            .show()
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    companion object {
        const val EXTRA_WALLPAPER = "wallpaper"
    }
}

class StickerTileView(context: android.content.Context) : View(context) {
    var type: StickerType? = null
        set(value) { field = value; invalidate() }

    override fun onDraw(canvas: Canvas) {
        val t = type ?: return
        val r = minOf(width, height) * .32f
        StickerPainter.draw(canvas, t, width / 2f, height / 2f, r)
    }
}
