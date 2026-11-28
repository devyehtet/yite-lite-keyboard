package com.yitelite.keyboard

object Fancy {
    class Style(
        val id: String,
        val name: String,
        private val upper: Int = 0,
        private val lower: Int = 0,
        private val digit: Int = 0,
        private val holes: Map<Char, String> = emptyMap(),
        private val table: Map<Char, String>? = null,
        private val capsOnly: Boolean = false,
    ) {
        fun map(c: Char): String {
            holes[c]?.let { return it }
            table?.let { return it[c] ?: c.toString() }
            return when (c) {
                in 'A'..'Z' -> if (upper != 0) cp(upper + (c - 'A')) else c.toString()
                in 'a'..'z' -> when {
                    capsOnly && upper != 0 -> cp(upper + (c - 'a'))
                    lower != 0 -> cp(lower + (c - 'a'))
                    else -> c.toString()
                }
                in '0'..'9' -> if (digit != 0) cp(digit + (c - '0')) else c.toString()
                else -> c.toString()
            }
        }

        fun apply(text: String): String = buildString { text.forEach { append(map(it)) } }
    }

    private fun cp(code: Int) = String(Character.toChars(code))

    private val smallCaps = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ".let { s ->
        ('a'..'z').mapIndexed { i, c -> c to s[i].toString() }.toMap() +
            ('A'..'Z').mapIndexed { i, c -> c to s[i].toString() }.toMap()
    }

    private val circledDigits = ("⓪①②③④⑤⑥⑦⑧⑨").let { s -> ('0'..'9').mapIndexed { i, c -> c to s[i].toString() }.toMap() }

    val all = listOf(
        Style("bold", "Bold", 0x1D400, 0x1D41A, 0x1D7CE),
        Style("italic", "Italic", 0x1D434, 0x1D44E, holes = mapOf('h' to "ℎ")),
        Style("bolditalic", "Bold Italic", 0x1D468, 0x1D482),
        Style("script", "Script", 0x1D4D0, 0x1D4EA),
        Style("fraktur", "Gothic", 0x1D56C, 0x1D586),
        Style("double", "Double", 0x1D538, 0x1D552, 0x1D7D8,
            holes = mapOf('C' to "ℂ", 'H' to "ℍ", 'N' to "ℕ", 'P' to "ℙ", 'Q' to "ℚ", 'R' to "ℝ", 'Z' to "ℤ")),
        Style("sans", "Sans Bold", 0x1D5D4, 0x1D5EE, 0x1D7EC),
        Style("mono", "Typewriter", 0x1D670, 0x1D68A, 0x1D7F6),
        Style("circled", "Bubble", 0x24B6, 0x24D0, holes = circledDigits),
        Style("bubble", "Dark Bubble", 0x1F150, capsOnly = true),
        Style("squared", "Squares", 0x1F130, capsOnly = true),
        Style("small", "Small Caps", table = smallCaps),
        Style("wide", "Wide", 0xFF21, 0xFF41, 0xFF10),
    )

    fun byId(id: String?): Style? = all.firstOrNull { it.id == id }
}
