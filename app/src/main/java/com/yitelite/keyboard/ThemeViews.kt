package com.yitelite.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class ThemePreviewView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {
    var theme: FlowerTheme? = null
        set(value) { field = value; invalidate() }

    private val flowerBg = FlowerBackground(context, scale = 0.6f)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val rect = RectF()
    private val dp = resources.displayMetrics.density

    override fun onDraw(canvas: Canvas) {
        val t = theme ?: return
        flowerBg.draw(canvas, t, width, height)

        if (t.id == Themes.PHOTO_ID && !Themes.photoFile(context).exists()) {
            textPaint.color = t.keyText
            textPaint.textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 15f, resources.displayMetrics)
            canvas.drawText("+ Add photo", width / 2f, height / 2f, textPaint)
            return
        }

        val counts = listOf(10, 9, 9)
        val top = height * 0.16f
        val rowH = (height - top - 4 * dp) / 4f
        val gap = 2.5f * dp
        val unit = width / 10f
        counts.forEachIndexed { r, n ->
            val offset = (width - n * unit) / 2f
            for (i in 0 until n) {
                val x = offset + i * unit
                val y = top + r * rowH
                rect.set(x + gap, y + gap, x + unit - gap, y + rowH - gap)
                paint.color = t.keyColor
                canvas.drawRoundRect(rect, 3 * dp, 3 * dp, paint)
            }
        }
        val y = top + 3 * rowH
        rect.set(unit * 1.5f + gap, y + gap, unit * 7.5f - gap, y + rowH - gap)
        paint.color = t.keyColor
        canvas.drawRoundRect(rect, 3 * dp, 3 * dp, paint)
        rect.set(unit * 8f + gap, y + gap, unit * 10f - gap, y + rowH - gap)
        paint.color = t.accent
        canvas.drawRoundRect(rect, 3 * dp, 3 * dp, paint)
        rect.set(gap, y + gap, unit * 1.5f - gap, y + rowH - gap)
        paint.color = t.specialKeyColor
        canvas.drawRoundRect(rect, 3 * dp, 3 * dp, paint)
    }
}

class ThemeAdapter(
    context: Context,
    private val prefs: Prefs,
    private val onShown: (HouseAd) -> Unit = {},
    private val onPick: (FlowerTheme) -> Unit,
) : RecyclerView.Adapter<ThemeAdapter.VH>() {
    private val app = context.applicationContext
    private var sponsored: List<Pair<HouseAd, FlowerTheme>> = emptyList()
    private var items: List<FlowerTheme> = build()

    private fun build(): List<FlowerTheme> {
        val live = sponsored.map { it.second }
        val saved = prefs.themeId.takeIf { it.startsWith(SponsoredThemes.PREFIX) && live.none { t -> t.id == it } }
            ?.let { Themes.resolve(app, it) }
            ?.takeIf { it.id == prefs.themeId }
        return listOfNotNull(saved) + live + Themes.cities + Themes.all + Themes.photo
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setSponsored(ads: List<HouseAd>) {
        sponsored = ads.mapNotNull { ad -> SponsoredThemes.theme(ad)?.let { ad to it } }
        items = build()
        notifyDataSetChanged()
    }

    fun sponsoredAd(themeId: String): HouseAd? = sponsored.firstOrNull { it.second.id == themeId }?.first

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val card = view as MaterialCardView
        val preview: ThemePreviewView = view.findViewById(R.id.preview)
        val name: TextView = view.findViewById(R.id.name)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_theme, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = items[position]
        val dp = holder.itemView.resources.displayMetrics.density
        holder.preview.theme = t
        holder.preview.invalidate()
        val selected = prefs.themeId == t.id
        holder.name.text = if (selected) "✓ ${t.name}" else t.name
        holder.card.strokeColor = t.accent
        holder.card.strokeWidth = if (selected) (3 * dp).toInt() else 0
        holder.itemView.setOnClickListener { onPick(t) }
        sponsored.firstOrNull { it.second.id == t.id }?.let { onShown(it.first) }
    }

    override fun getItemCount() = items.size

    @SuppressLint("NotifyDataSetChanged")
    fun refresh() {
        items = build()
        notifyDataSetChanged()
    }
}
