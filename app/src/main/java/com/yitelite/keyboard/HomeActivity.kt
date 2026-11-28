package com.yitelite.keyboard

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class HomeActivity : AppCompatActivity() {
    private lateinit var adapter: WallpaperAdapter
    private var category = Category.FESTIVAL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        fitSystemBars()
        val prefs = Prefs(this)

        findViewById<View>(R.id.btnAbroad).setOnClickListener {
            startActivity(Intent(this, AbroadActivity::class.java))
        }
        findViewById<View>(R.id.btnFilter).setOnClickListener {
            startActivity(Intent(this, FilterStudioActivity::class.java))
        }
        findViewById<View>(R.id.btnConvert).setOnClickListener {
            startActivity(Intent(this, ConverterActivity::class.java))
        }
        findViewById<View>(R.id.btnKeyboard).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        adapter = WallpaperAdapter { wp ->
            startActivity(Intent(this, EditorActivity::class.java).putExtra(EditorActivity.EXTRA_WALLPAPER, wp.id))
        }
        adapter.myanmarClock = prefs.sp.getBoolean(KEY_MY_CLOCK, false)
        findViewById<RecyclerView>(R.id.grid).apply {
            layoutManager = GridLayoutManager(this@HomeActivity, 2)
            adapter = this@HomeActivity.adapter
        }

        val chips = findViewById<ChipGroup>(R.id.chips)
        Category.entries.forEach { cat ->
            val chip = Chip(this).apply {
                id = View.generateViewId()
                text = "${cat.label} · ${cat.labelMy}"
                isCheckable = true
                isChecked = cat == category
                tag = cat
            }
            chips.addView(chip)
        }
        chips.setOnCheckedStateChangeListener { group, ids ->
            val chip = ids.firstOrNull()?.let { group.findViewById<Chip>(it) } ?: return@setOnCheckedStateChangeListener
            showCategory(chip.tag as Category)
        }

        val (festival, _) = Festivals.upcoming()
        findViewById<TextView>(R.id.banner).apply {
            text = getString(R.string.banner_festival, festival.emoji, festival.nameMy, festival.hashtag)
            setOnClickListener {
                startActivity(Intent(this@HomeActivity, FestivalActivity::class.java).putExtra(FestivalActivity.EXTRA_FESTIVAL, festival.id))
            }
        }

        findViewById<CompoundButton>(R.id.swMyanmarClock).apply {
            isChecked = adapter.myanmarClock
            setOnCheckedChangeListener { _, checked ->
                prefs.sp.edit().putBoolean(KEY_MY_CLOCK, checked).apply()
                adapter.myanmarClock = checked
                adapter.refresh()
            }
        }
        showCategory(category)
    }

    override fun onResume() {
        super.onResume()
        adapter.refresh()
    }

    private fun showCategory(c: Category) {
        category = c
        adapter.items = Wallpapers.byCategory(c)
        adapter.refresh()
    }

    companion object {
        const val KEY_MY_CLOCK = "myanmar_clock"
    }
}

class WallpaperAdapter(private val onPick: (Wallpaper) -> Unit) : RecyclerView.Adapter<WallpaperAdapter.VH>() {
    var items: List<Wallpaper> = emptyList()
    var myanmarClock = false

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val card: WallpaperCardView = v.findViewById(R.id.card)
        val name: TextView = v.findViewById(R.id.name)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_wallpaper, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val wp = items[position]
        holder.card.myanmarClock = myanmarClock
        holder.card.wallpaper = wp
        holder.name.text = if (wp.category == Category.MYANMAR) "${wp.name} · ${wp.nameMy}" else wp.name
        holder.itemView.setOnClickListener { onPick(wp) }
    }

    override fun getItemCount() = items.size

    @SuppressLint("NotifyDataSetChanged")
    fun refresh() = notifyDataSetChanged()
}
