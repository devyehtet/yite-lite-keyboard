package com.yitelite.keyboard

import android.graphics.Canvas

object MyanmarEmoji {
    class Item(val id: String, val label: String, val draw: (Canvas, Float) -> Unit)

    val all: List<Item> =
        ThingyanPainter.Emoji.entries.map { e -> Item("t_${e.name.lowercase()}", e.label) { c, s -> ThingyanPainter.emoji(c, e, s) } } +
            FestivalPainter.Emoji.entries.map { e -> Item("f_${e.name.lowercase()}", e.label) { c, s -> FestivalPainter.emoji(c, e, s) } }
}
