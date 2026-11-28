package com.yitelite.keyboard

import android.view.inputmethod.InputConnection

class BurmeseComposer {
    private val pending = StringBuilder()
    private var trailingE = false

    fun reset() {
        pending.setLength(0)
        trailingE = false
    }

    fun type(text: String, ic: InputConnection) {
        if (text.length != 1) {
            reset()
            ic.commitText(text, 1)
            return
        }
        val c = text[0]

        if (c == E || (c == MEDIAL_RA && (pending.isNotEmpty() || !consonantBeforeCursor(ic)))) {
            if (c == E && pending.contains(E)) {
                reset()
                ic.commitText(text, 1)
                return
            }
            trailingE = false
            ic.commitText(text, 1)
            pending.append(c)
            return
        }

        if (isConsonant(c) && pending.isNotEmpty()) {
            val before = ic.getTextBeforeCursor(pending.length, 0)?.toString()
            if (before == pending.toString()) {
                val hasRa = pending.contains(MEDIAL_RA)
                val hasE = pending.contains(E)
                val out = StringBuilder().append(c)
                if (hasRa) out.append(MEDIAL_RA)
                if (hasE) out.append(E)
                ic.beginBatchEdit()
                ic.deleteSurroundingText(pending.length, 0)
                ic.commitText(out, 1)
                ic.endBatchEdit()
                pending.setLength(0)
                trailingE = hasE
                return
            }
            reset()
            ic.commitText(text, 1)
            return
        }

        if (trailingE && isMedial(c)) {
            val before = ic.getTextBeforeCursor(1, 0)?.toString()
            if (before == E.toString()) {
                ic.beginBatchEdit()
                ic.deleteSurroundingText(1, 0)
                ic.commitText("$c$E", 1)
                ic.endBatchEdit()
                return
            }
        }

        reset()
        ic.commitText(text, 1)
    }

    private fun consonantBeforeCursor(ic: InputConnection): Boolean {
        val before = ic.getTextBeforeCursor(1, 0)
        return !before.isNullOrEmpty() && isConsonant(before[before.length - 1])
    }

    companion object {
        const val E = 'ေ'
        const val MEDIAL_RA = 'ြ'

        fun isConsonant(c: Char) = c in 'က'..'အ' || c == 'ဿ'
        fun isMedial(c: Char) = c in 'ျ'..'ှ'
    }
}
