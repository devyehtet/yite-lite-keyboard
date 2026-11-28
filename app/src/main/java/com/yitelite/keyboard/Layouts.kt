package com.yitelite.keyboard

enum class KeyType { CHAR, SHIFT, DELETE, ENTER, SPACE, MODE_SYMBOLS, MODE_LETTERS, LANGUAGE }

data class Key(
    val type: KeyType,
    val label: String,
    val output: String = label,
    val width: Float = 1f,
    val longPress: String? = null,
)

class KeyboardLayout(val rows: List<List<Key>>) {
    val maxUnits: Float = rows.maxOf { row -> row.fold(0f) { acc, k -> acc + k.width } }
}

object Layouts {
    const val MYANMAR_NAME = "မြန်မာ"
    private const val MYANMAR_ABC = "ကခဂ"

    private fun isMark(ch: Char): Boolean {
        val t = Character.getType(ch)
        return t == Character.NON_SPACING_MARK.toInt() || t == Character.COMBINING_SPACING_MARK.toInt()
    }

    fun labelFor(s: String): String =
        if (s.length == 1 && isMark(s[0])) "◌$s" else s

    private fun ch(s: String, longPress: String? = null) =
        Key(KeyType.CHAR, labelFor(s), s, 1f, longPress)

    private fun row(s: String): List<Key> =
        s.codePoints().toArray().map { ch(String(Character.toChars(it))) }

    private fun shiftKey(label: String = "", width: Float = 1.5f) = Key(KeyType.SHIFT, label, width = width)
    private fun deleteKey(width: Float = 1.5f) = Key(KeyType.DELETE, "⌫", width = width)

    private fun bottomRow(modeKey: Key, left: String, right: String, totalUnits: Float, showLanguage: Boolean): List<Key> {
        val enterWidth = if (totalUnits >= 11f) 2f else 1.5f
        val fixed = modeKey.width + 1f + 1f + enterWidth + (if (showLanguage) 1f else 0f)
        val keys = ArrayList<Key>()
        keys.add(modeKey)
        if (showLanguage) keys.add(Key(KeyType.LANGUAGE, "🌐"))
        keys.add(ch(left))
        keys.add(Key(KeyType.SPACE, "", " ", totalUnits - fixed))
        keys.add(ch(right))
        keys.add(Key(KeyType.ENTER, "", width = enterWidth))
        return keys
    }

    fun english(shifted: Boolean, numberRow: Boolean, showLanguage: Boolean): KeyboardLayout {
        fun c(s: String) = if (shifted) s.uppercase() else s
        val digits = "1234567890"
        val rows = ArrayList<List<Key>>()
        if (numberRow) rows.add(row(digits))
        rows.add(c("qwertyuiop").mapIndexed { i, letter ->
            ch(letter.toString(), if (numberRow) null else digits[i].toString())
        })
        rows.add(row(c("asdfghjkl")))
        rows.add(listOf(shiftKey()) + row(c("zxcvbnm")) + deleteKey())
        rows.add(bottomRow(Key(KeyType.MODE_SYMBOLS, "?123", width = 1.5f), ",", ".", 10f, showLanguage))
        return KeyboardLayout(rows)
    }

    fun symbols(page: Int, showLanguage: Boolean, myanmar: Boolean): KeyboardLayout {
        val rows = ArrayList<List<Key>>()
        if (page == 0) {
            rows.add(row("1234567890"))
            rows.add(row("@#\$_&-+()/"))
            rows.add(listOf(shiftKey("=\\<")) + row("*\"':;!?") + deleteKey())
        } else {
            rows.add(row("~`|•√π÷×¶∆"))
            rows.add(row("£¢€¥^°={}\\"))
            rows.add(listOf(shiftKey("?123")) + row("%©®™✓[]") + deleteKey())
        }
        val lettersKey = Key(KeyType.MODE_LETTERS, if (myanmar) MYANMAR_ABC else "ABC", width = 1.5f)
        rows.add(bottomRow(lettersKey, ",", ".", 10f, showLanguage))
        return KeyboardLayout(rows)
    }

    fun burmese(shifted: Boolean, showLanguage: Boolean): KeyboardLayout {
        val rows = ArrayList<List<Key>>()
        if (!shifted) {
            rows.add(row("၁၂၃၄၅၆၇၈၉၀"))
            rows.add(row("ဆတနမအပကငသစဟ"))
            rows.add(row("ေျိ်ါ့ြုူး"))
            rows.add(listOf(shiftKey(width = 1f)) +
                row("ဖထခလဘညာယရ") + deleteKey(1f))
        } else {
            rows.add(row("ဋဌဍဎဏဠဣဤဥဦ"))
            rows.add(row("ဈဝဧ") +
                Key(KeyType.CHAR, "၎", "၎င်း") +
                row("ဩဪဒဓဂဃဿ"))
            rows.add(row("ဗှီ္ွံဲဇဉ၏"))
            rows.add(listOf(shiftKey(width = 1f)) + row("၌၍?!()-\"'") + deleteKey(1f))
        }
        rows.add(bottomRow(Key(KeyType.MODE_SYMBOLS, "?123", width = 1.5f), "၊", "။", 11f, showLanguage))
        return KeyboardLayout(rows)
    }
}
