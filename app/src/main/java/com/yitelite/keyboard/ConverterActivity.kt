package com.yitelite.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class ConverterActivity : AppCompatActivity() {
    private lateinit var input: EditText
    private lateinit var output: TextView
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MyanmarConverter.init(this)

        val processText = if (intent?.action == Intent.ACTION_PROCESS_TEXT) {
            intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
        } else null
        val readOnly = intent?.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false) ?: false
        if (processText != null && !readOnly) {
            val (out, _) = MyanmarConverter.toggle(this, processText)
            setResult(RESULT_OK, Intent().putExtra(Intent.EXTRA_PROCESS_TEXT, out))
            finish()
            return
        }

        setContentView(buildLayout())
        fitSystemBars()
        input.setText(processText ?: intent?.getStringExtra(Intent.EXTRA_TEXT) ?: "")
        refresh()
    }

    private fun buildLayout(): View {
        val dp = resources.displayMetrics.density
        val pad = (16 * dp).toInt()
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        col.addView(TextView(this).apply {
            text = getString(R.string.converter_title)
            textSize = 24f
            setTextColor(getColor(R.color.yitelite_text))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
        input = EditText(this).apply {
            hint = getString(R.string.converter_hint)
            minLines = 4
            gravity = Gravity.TOP
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
                override fun afterTextChanged(s: Editable?) = refresh()
            })
        }
        col.addView(input)
        status = TextView(this).apply { setTextColor(getColor(R.color.yitelite_text)); alpha = .75f }
        col.addView(status)

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun button(label: Int, onClick: () -> Unit) = MaterialButton(this).apply {
            text = getString(label)
            setOnClickListener { onClick() }
        }
        val lp = { LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = (8 * dp).toInt() } }
        row.addView(button(R.string.converter_to_uni) { show(MyanmarConverter.toUnicode(this, input.text.toString())) }, lp())
        row.addView(button(R.string.converter_to_zg) { show(MyanmarConverter.toZawgyi(this, input.text.toString())) }, lp())
        col.addView(row)

        output = TextView(this).apply {
            textSize = 17f
            setTextIsSelectable(true)
            setPadding(0, pad / 2, 0, pad / 2)
            setTextColor(getColor(R.color.yitelite_text))
        }
        col.addView(output)
        col.addView(button(R.string.converter_copy) {
            val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("converted", output.text))
            Toast.makeText(this, R.string.converter_copied, Toast.LENGTH_SHORT).show()
        })
        return ScrollView(this).apply { addView(col) }
    }

    private fun refresh() {
        val text = input.text.toString()
        if (!MyanmarConverter.hasMyanmar(text)) {
            status.text = ""
            output.text = ""
            return
        }
        val p = MyanmarConverter.zawgyiProbability(text)
        status.text = getString(R.string.converter_detect_zg, (p * 100).toInt())
        show(if (p > .95) MyanmarConverter.toUnicode(this, text) else text)
    }

    private fun show(text: String) { output.text = text }
}
