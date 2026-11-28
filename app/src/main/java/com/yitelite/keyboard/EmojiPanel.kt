package com.yitelite.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class EmojiCategory(val icon: String, val emojis: List<String>)

object EmojiData {
    private fun list(s: String) = s.trim().split(Regex("\\s+"))

    fun festivalPhrases(): List<String> {
        val next = Festivals.upcoming().first
        return next.greetings + Festivals.all.filter { it != next }.flatMap { it.greetings }
    }

    val categories = listOf(
        EmojiCategory("🎉", list("""
            🎉 🎊 🥳 🏮 🎈 🎆 🎇 ✨ 🌕 🪔 🕯️ 🙏 🌳 🍃 🌼 🌧️ ☂️ 🍚 🥥 🔥
            💦 💧 🌊 🌻 🌞 🔫 🪣 🎶 🥁 🪘 💃 🕺 🍧 🍹 🧊 😆 🤪 😎 🥶 😍
        """)),
        EmojiCategory("😊", list("""
            😀 😃 😄 😁 😆 😅 😂 🤣 🥲 😊 😇 🙂 🙃 😉 😌 😍 🥰 😘 😗 😙 😚 😋 😛 😝 😜 🤪 🤨 🧐 🤓 😎
            🥸 🤩 🥳 😏 😒 😞 😔 😟 😕 🙁 😣 😖 😫 😩 🥺 😢 😭 😤 😠 😡 🤬 🤯 😳 🥵 🥶 😱 😨 😰 😥 😓
            🤗 🤔 🫣 🤭 🫢 🤫 🤥 😶 😐 😑 😬 🙄 😯 😦 😧 😮 😲 🥱 😴 🤤 😪 😵 🤐 🥴 🤢 🤮 🤧 😷 🤒 🤕
        """)),
        EmojiCategory("🌸", list("""
            🌸 💮 🏵️ 🌹 🥀 🌺 🌻 🌼 🌷 🪷 🪻 💐 🌱 🪴 🌿 ☘️ 🍀 🍁 🍂 🍃 🌾 🌵 🌴 🌳 🌲 🍄 🌈 ☀️ 🌙 ⭐
            ❤️ 🩷 🧡 💛 💚 💙 🩵 💜 🤎 🖤 🩶 🤍 💕 💞 💓 💗 💖 💘 💝 💟 ❣️ 💌 💋 🫶 🥰 😍 😘 💑 💏 🌟
        """)),
        EmojiCategory("🐶", list("""
            🐶 🐱 🐭 🐹 🐰 🦊 🐻 🐼 🐻‍❄️ 🐨 🐯 🦁 🐮 🐷 🐸 🐵 🙈 🙉 🙊 🐔 🐧 🐦 🐤 🦆 🦅 🦉 🦇 🐺 🐗 🐴
            🦄 🐝 🪱 🐛 🦋 🐌 🐞 🐜 🪲 🐢 🐍 🦎 🐙 🦑 🦐 🦀 🐡 🐠 🐟 🐬 🐳 🐋 🦈 🐊 🐅 🐆 🦓 🐘 🦒 🦘
        """)),
        EmojiCategory("🍓", list("""
            🍏 🍎 🍐 🍊 🍋 🍌 🍉 🍇 🍓 🫐 🍈 🍒 🍑 🥭 🍍 🥥 🥝 🍅 🥑 🥦 🥬 🥒 🌶️ 🌽 🥕 🧄 🧅 🥔 🍠 🥐
            🍞 🥖 🧀 🥚 🍳 🥞 🧇 🥓 🍗 🍖 🌭 🍔 🍟 🍕 🥪 🌮 🌯 🥗 🍝 🍜 🍲 🍛 🍣 🍱 🥟 🍤 🍙 🍚 🍰 🎂
            🧁 🍮 🍭 🍬 🍫 🍿 🍩 🍪 ☕ 🍵 🧋 🥤 🧃 🍹 🍸
        """)),
        EmojiCategory("⚽", list("""
            ⚽ 🏀 🏈 ⚾ 🥎 🎾 🏐 🏉 🥏 🎱 🏓 🏸 🏒 🥊 🥋 ⛳ 🏹 🎣 🤿 🛹 ⛸️ 🎿 🏆 🥇 🥈 🥉 🏅 🎖️ 🎗️ 🎫
            🎪 🎭 🎨 🎬 🎤 🎧 🎼 🎹 🥁 🎷 🎺 🎸 🪕 🎻 🎲 ♟️ 🎯 🎳 🎮 🧩 🎉 🎊 🎈 🎁 🎀 🪅 🪄 🧸 🪁 🎏
        """)),
        EmojiCategory("🚗", list("""
            🚗 🚕 🚙 🚌 🚎 🏎️ 🚓 🚑 🚒 🚐 🛻 🚚 🚛 🚜 🛵 🏍️ 🚲 🛴 🚨 🚔 🚍 🚘 🚖 🚡 🚠 🚟 🚃 🚋 🚝 🚄
            ✈️ 🛫 🛬 🚀 🛸 🚁 ⛵ 🚤 🛳️ ⛴️ 🚢 ⚓ 🗼 🏰 🏯 🏟️ 🎡 🎢 🎠 ⛲ 🏖️ 🏝️ 🏜️ 🌋 ⛰️ 🏔️ 🗻 🏕️ 🛕 🌅
        """)),
        EmojiCategory("💡", list("""
            ⌚ 📱 💻 ⌨️ 🖥️ 🖨️ 🖱️ 💽 💾 💿 📀 📷 📸 📹 🎥 📞 ☎️ 📺 📻 ⏰ ⌛ ⏳ 📡 🔋 🔌 💡 🔦 🕯️ 💸 💵
            💰 💳 💎 ⚖️ 🔧 🔨 🛠️ 🔩 ⚙️ 🧲 🔫 💣 🔪 🛡️ 🔮 📿 🧿 💈 🔭 🔬 💊 💉 🧬 🧹 🧺 🧻 🧼 🛁 🔑 🗝️
            📚 📖 📝 ✏️ 🖊️ 🖌️ 🖍️ 📌 📎 ✂️ 📦 ✉️ 📩 📅 🗓️
        """)),
        EmojiCategory("❤️", list("""
            ✅ ☑️ ✔️ ❌ ❎ ➕ ➖ ➗ ✖️ ♾️ ‼️ ⁉️ ❓ ❔ ❕ ❗ 〰️ 💯 🔥 ✨ 💫 💥 💢 💤 💦 💨 🕊️ ☮️ ✝️ ☸️
            🕉️ ☯️ 🔆 🔅 ⚠️ 🚸 🔱 ⚜️ 🔰 ♻️ 🆗 🆕 🆒 🆓 🆙 🔝 🔜 ▶️ ⏸️ ⏹️ ⏺️ ⏭️ ⏮️ 🔀 🔁 🔂 🎵 🎶 💲 🔔
        """)),
    )
}

@SuppressLint("ViewConstructor")
class EmojiPanel(context: Context, private val listener: Listener) : LinearLayout(context) {
    interface Listener {
        fun onEmoji(text: String)
        fun onSticker(emoji: MyanmarEmoji.Item)
        fun onEmojiBack()
        fun onEmojiDelete()
    }

    private sealed class Item {
        class Text(val s: String) : Item()
        class Phrase(val s: String) : Item()
        class Sticker(val e: MyanmarEmoji.Item) : Item()
    }

    var fixedHeight = 0
        set(value) { field = value; requestLayout() }

    private val dp = resources.displayMetrics.density
    private var theme: FlowerTheme = Themes.all.first()
    private val flowerBg = FlowerBackground(context)
    private val tabs = LinearLayout(context)
    private val tabViews = ArrayList<View>()
    private val buttons = ArrayList<TextView>()
    private val adapter = EmojiAdapter()
    private var category = 0

    init {
        orientation = LinearLayout.VERTICAL
        setWillNotDraw(false)

        tabs.orientation = LinearLayout.HORIZONTAL
        addTab(EmojiIconView(context, MyanmarEmoji.all.first()))
        EmojiData.categories.forEach { cat ->
            addTab(TextView(context).apply {
                text = cat.icon
                textSize = 20f
                gravity = Gravity.CENTER
            })
        }
        addView(tabs, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (44 * dp).toInt()))

        val grid = RecyclerView(context)
        val glm = GridLayoutManager(context, 8)
        glm.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int) = when (adapter.items.getOrNull(position)) {
                is Item.Phrase -> 8
                is Item.Sticker -> 2
                else -> 1
            }
        }
        grid.layoutManager = glm
        grid.adapter = adapter
        grid.overScrollMode = View.OVER_SCROLL_NEVER
        addView(grid, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        val bottom = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(button("ABC") { listener.onEmojiBack() }, buttonParams(1.5f))
        bottom.addView(button(" ") { listener.onEmoji(" ") }, buttonParams(5f))
        bottom.addView(button("⌫") { listener.onEmojiDelete() }, buttonParams(1.5f))
        addView(bottom, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (50 * dp).toInt()))

        select(0)
    }

    private fun addTab(v: View) {
        val index = tabViews.size
        v.setOnClickListener { select(index) }
        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        lp.setMargins((2 * dp).toInt(), (4 * dp).toInt(), (2 * dp).toInt(), (4 * dp).toInt())
        tabs.addView(v, lp)
        tabViews.add(v)
    }

    private fun buttonParams(weight: Float) =
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
            val m = (3 * dp).toInt()
            setMargins(m, m, m, (6 * dp).toInt())
        }

    private fun button(text: String, onClick: () -> Unit) = TextView(context).apply {
        this.text = text
        textSize = 16f
        gravity = Gravity.CENTER
        setOnClickListener { onClick() }
        buttons.add(this)
    }

    private fun rounded(color: Int) = GradientDrawable().apply {
        cornerRadius = 9 * dp
        setColor(color)
    }

    fun setTheme(t: FlowerTheme) {
        theme = t
        buttons.forEach {
            it.background = rounded(t.specialKeyColor)
            it.setTextColor(t.keyText)
        }
        updateTabs()
        adapter.refresh()
        invalidate()
    }

    private fun select(i: Int) {
        category = i
        adapter.items = when (i) {
            0 -> MyanmarEmoji.all.map { Item.Sticker(it) }
            1 -> EmojiData.festivalPhrases().map { Item.Phrase(it) } + EmojiData.categories[0].emojis.map { Item.Text(it) }
            else -> EmojiData.categories[i - 1].emojis.map { Item.Text(it) }
        }
        updateTabs()
    }

    private fun updateTabs() {
        tabViews.forEachIndexed { i, tv ->
            tv.background = if (i == category) rounded(theme.keyColor) else null
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (fixedHeight > 0) {
            super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(fixedHeight, MeasureSpec.EXACTLY))
        } else {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        }
    }

    override fun onDraw(canvas: Canvas) {
        flowerBg.draw(canvas, theme, width, height)
        canvas.drawColor(ColorUtils.setAlphaComponent(theme.bgTop, 120))
    }

    private inner class EmojiAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        var items: List<Item> = emptyList()
            set(value) { field = value; refresh() }

        @SuppressLint("NotifyDataSetChanged")
        fun refresh() = notifyDataSetChanged()

        override fun getItemViewType(position: Int) = if (items[position] is Item.Sticker) 1 else 0

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val v: View = if (viewType == 1) {
                EmojiIconView(parent.context, MyanmarEmoji.all.first()).apply {
                    layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (76 * dp).toInt())
                }
            } else {
                TextView(parent.context).apply {
                    gravity = Gravity.CENTER
                    layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (46 * dp).toInt())
                }
            }
            return object : RecyclerView.ViewHolder(v) {}
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            when (val item = items[position]) {
                is Item.Sticker -> {
                    val v = holder.itemView as EmojiIconView
                    v.emoji = item.e
                    v.contentDescription = item.e.label
                    v.setOnClickListener { listener.onSticker(item.e) }
                }
                is Item.Text -> {
                    val tv = holder.itemView as TextView
                    tv.text = item.s
                    tv.textSize = 26f
                    tv.background = null
                    tv.setOnClickListener { listener.onEmoji(item.s) }
                }
                is Item.Phrase -> {
                    val tv = holder.itemView as TextView
                    tv.text = item.s
                    tv.textSize = 16f
                    tv.setTextColor(theme.keyText)
                    tv.background = rounded(theme.keyColor)
                    tv.setOnClickListener { listener.onEmoji(item.s + " ") }
                }
            }
        }

        override fun getItemCount() = items.size
    }
}

@SuppressLint("ViewConstructor")
class EmojiIconView(context: Context, initial: MyanmarEmoji.Item) : View(context) {
    var emoji: MyanmarEmoji.Item = initial
        set(value) { field = value; invalidate() }

    override fun onDraw(canvas: Canvas) {
        val s = minOf(width, height) * .9f
        canvas.save()
        canvas.translate((width - s) / 2f, (height - s) / 2f)
        emoji.draw(canvas, s)
        canvas.restore()
    }
}
