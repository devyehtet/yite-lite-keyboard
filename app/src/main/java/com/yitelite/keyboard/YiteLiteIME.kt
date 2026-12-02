package com.yitelite.keyboard

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.content.SharedPreferences
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.SystemClock
import android.text.InputType
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import java.io.File
import java.io.FileOutputStream

class YiteLiteIME : InputMethodService(),
    KeyboardView.Listener,
    EmojiPanel.Listener,
    SharedPreferences.OnSharedPreferenceChangeListener {
    private lateinit var prefs: Prefs
    private lateinit var keyboardView: KeyboardView
    private lateinit var emojiPanel: EmojiPanel
    private lateinit var fancyPanel: FancyPanel
    private lateinit var abroadPanel: AbroadPanel
    private val clockTicker = android.os.Handler(android.os.Looper.getMainLooper())
    private val clockTick = object : Runnable {
        override fun run() {
            updateCenterText()
            clockTicker.postDelayed(this, 20_000)
        }
    }
    private var adBar: KeyboardAdBar? = null
    private var pendingPaste: String? = null
    private var handledClip = 0
    private var inputActive = false
    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener { checkClipboard() }
    private val burmese = BurmeseComposer()
    private val audio by lazy { getSystemService(AUDIO_SERVICE) as AudioManager }

    private var language = Prefs.LANG_EN
    private var symbols = false
    private var symbolsPage = 0
    private var shift = ShiftState.OFF
    private var lastShiftTime = 0L
    private var lastSpaceTime = 0L

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        prefs.sp.registerOnSharedPreferenceChangeListener(this)
        language = prefs.language
        Thread { MyanmarConverter.init(this) }.start()
        (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).addPrimaryClipChangedListener(clipListener)
    }

    override fun onDestroy() {
        adBar?.destroy()
        adBar = null
        clockTicker.removeCallbacks(clockTick)
        (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).removePrimaryClipChangedListener(clipListener)
        prefs.sp.unregisterOnSharedPreferenceChangeListener(this)
        super.onDestroy()
    }

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        adBar?.destroy()
        val ads = KeyboardAdBar(this).also { it.start() }
        adBar = ads
        root.addView(ads, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        val keys = FrameLayout(this)
        keyboardView = KeyboardView(this).also { it.listener = this }
        emojiPanel = EmojiPanel(this, this)
        abroadPanel = AbroadPanel(this, abroadListener)
        keys.addView(keyboardView, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        keys.addView(emojiPanel, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        fancyPanel = FancyPanel(this, fancyListener)
        keys.addView(fancyPanel, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        fancyPanel.visibility = View.GONE
        keys.addView(abroadPanel, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        abroadPanel.visibility = View.GONE
        root.addView(keys, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        emojiPanel.visibility = View.GONE
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            root.updatePadding(left = bars.left, right = bars.right)
            fitNavigationBar(bars.bottom)
            insets
        }
        applyPrefs()
        return root
    }

    private fun fitNavigationBar(inset: Int) {
        keyboardView.navigationInset = inset
        val height = keyboardView.preferredHeight()
        emojiPanel.updatePadding(bottom = inset)
        emojiPanel.fixedHeight = height
        abroadPanel.updatePadding(bottom = inset)
        abroadPanel.fixedHeight = height
        fancyPanel.updatePadding(bottom = inset)
        fancyPanel.fixedHeight = height
    }

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (!::keyboardView.isInitialized) return
        inputActive = true
        ViewCompat.requestApplyInsets(keyboardView)
        keyboardView.showPreview = !SensitiveField.isPassword(info)
        burmese.reset()
        val cls = info.inputType and InputType.TYPE_MASK_CLASS
        symbols = cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE || cls == InputType.TYPE_CLASS_DATETIME
        symbolsPage = 0
        shift = ShiftState.OFF
        showEmoji(false)
        showAbroad(false)
        showFancy(false)
        applyPrefs()
        keyboardView.enterLabel = enterLabel(info)
        adBar?.onField(info, packageName)
        SponsoredThemes.reportUse(this, prefs.themeId)
        clockTicker.removeCallbacks(clockTick)
        clockTicker.post(clockTick)
        checkClipboard()
        updateAutoShift()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        inputActive = false
        clearPendingPaste()
        clockTicker.removeCallbacks(clockTick)
        burmese.reset()
    }

    override fun onSharedPreferenceChanged(sp: SharedPreferences?, key: String?) {
        if (::keyboardView.isInitialized) applyPrefs()
    }

    private fun applyPrefs() {
        val enabled = prefs.languages
        if (language !in enabled) language = enabled.first()
        val theme = Themes.resolve(this, prefs.themeId)
        keyboardView.setTheme(theme)
        keyboardView.setKeyFont(KeyFonts.typeface(this, prefs.fontId), KeyFonts.scales[prefs.fontSize])
        emojiPanel.setTheme(theme)
        abroadPanel.setTheme(theme)
        fancyPanel.setTheme(theme)
        window?.window?.let {
            WindowCompat.getInsetsController(it, it.decorView).isAppearanceLightNavigationBars =
                ColorUtils.calculateLuminance(theme.bgBottom) > 0.4
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) it.isNavigationBarContrastEnforced = false
        }
        updateCenterText()
        refreshLayout()
    }

    private fun refreshLayout() {
        val showLanguage = prefs.languages.size > 1
        val myanmar = language == Prefs.LANG_MY
        val layout = when {
            symbols -> Layouts.symbols(symbolsPage, showLanguage, myanmar)
            myanmar -> Layouts.burmese(shift != ShiftState.OFF, showLanguage)
            else -> Layouts.english(shift != ShiftState.OFF, prefs.numberRow, showLanguage)
        }
        keyboardView.setKeyboard(layout)
        keyboardView.shiftState = if (symbols) ShiftState.OFF else shift
        val fancy = activeFancy()
        keyboardView.fancyActive = fancy != null
        keyboardView.labelTransform = fancy?.let { f -> { label: String -> f.apply(label) } }
        keyboardView.spaceLabel = if (myanmar) Layouts.MYANMAR_NAME else fancy?.apply("English") ?: "English"
    }

    override fun onKeyDown(key: Key) {
        if (prefs.vibrate) keyboardView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        if (prefs.sound) {
            val fx = when (key.type) {
                KeyType.DELETE -> AudioManager.FX_KEYPRESS_DELETE
                KeyType.SPACE -> AudioManager.FX_KEYPRESS_SPACEBAR
                KeyType.ENTER -> AudioManager.FX_KEYPRESS_RETURN
                else -> AudioManager.FX_KEYPRESS_STANDARD
            }
            audio.playSoundEffect(fx, -1f)
        }
    }

    override fun onKey(key: Key, longPress: Boolean) {
        when (key.type) {
            KeyType.CHAR -> typeText(if (longPress) key.longPress ?: key.output else key.output)
            KeyType.SPACE -> handleSpace()
            KeyType.DELETE -> deleteOne()
            KeyType.ENTER -> handleEnter()
            KeyType.SHIFT -> handleShift()
            KeyType.MODE_SYMBOLS -> {
                symbols = true; symbolsPage = 0; burmese.reset(); refreshLayout()
            }
            KeyType.MODE_LETTERS -> {
                symbols = false; refreshLayout(); updateAutoShift()
            }
            KeyType.LANGUAGE -> switchLanguage()
        }
    }

    override fun onDeleteRepeat() = deleteOne()

    override fun onSpaceLongPress() {
        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
    }

    override fun onToolbar(action: KeyboardView.ToolbarAction) {
        when (action) {
            KeyboardView.ToolbarAction.EMOJI -> showEmoji(true)
            KeyboardView.ToolbarAction.THEMES -> {
                startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                requestHideSelf(0)
            }
            KeyboardView.ToolbarAction.HIDE -> requestHideSelf(0)
            KeyboardView.ToolbarAction.CONVERT -> convertField()
            KeyboardView.ToolbarAction.HINT -> pasteAsUnicode()
            KeyboardView.ToolbarAction.ABROAD -> showAbroad(true)
            KeyboardView.ToolbarAction.FANCY -> showFancy(true)
        }
    }

    override fun onEmoji(text: String) {
        burmese.reset()
        currentInputConnection?.commitText(text, 1)
    }

    override fun onSticker(emoji: MyanmarEmoji.Item) {
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo ?: return
        val uri = try {
            val dir = File(cacheDir, "stickers").apply { mkdirs() }
            val file = File(dir, "${emoji.id}.png")
            if (!file.exists()) {
                val size = 320
                val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                emoji.draw(Canvas(bmp), size.toFloat())
                FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                bmp.recycle()
            }
            FileProvider.getUriForFile(this, "$packageName.files", file)
        } catch (e: Exception) {
            return
        }
        val accepted = EditorInfoCompat.getContentMimeTypes(info).any { ClipDescription.compareMimeTypes("image/png", it) }
        if (accepted) {
            val content = InputContentInfoCompat(uri, ClipDescription(emoji.label, arrayOf("image/png")), null)
            InputConnectionCompat.commitContent(ic, info, content, InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION, null)
        } else {
            val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newUri(contentResolver, emoji.label, uri))
            Toast.makeText(this, R.string.sticker_copied, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onEmojiBack() = showEmoji(false)

    override fun onEmojiDelete() = deleteOne()

    private fun checkClipboard() {
        if (!::keyboardView.isInitialized) return
        clearPendingPaste()
        if (!inputActive || SensitiveField.matches(currentInputEditorInfo)) return
        val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val text = try {
            cm.primaryClip
                ?.takeIf { it.itemCount > 0 && it.description.extras?.getBoolean(CLIP_SENSITIVE) != true }
                ?.getItemAt(0)?.text?.toString()
        } catch (e: SecurityException) {
            null
        }
        if (text.isNullOrBlank() || text.length > MAX_CONVERT || text.hashCode() == handledClip) return
        if (MyanmarConverter.detect(text) == MyanmarConverter.Encoding.ZAWGYI) {
            pendingPaste = text
            keyboardView.toolbarHint = getString(R.string.zg_paste_hint)
        }
    }

    private fun clearPendingPaste() {
        pendingPaste = null
        if (::keyboardView.isInitialized) keyboardView.toolbarHint = null
    }

    private fun pasteAsUnicode() {
        val text = pendingPaste ?: return
        val ic = currentInputConnection ?: return
        burmese.reset()
        ic.commitText(MyanmarConverter.toUnicode(this, text), 1)
        handledClip = text.hashCode()
        pendingPaste = null
        keyboardView.toolbarHint = null
    }

    private fun convertField() {
        val ic = currentInputConnection ?: return
        burmese.reset()
        val selected = ic.getSelectedText(0)?.toString()
        if (!selected.isNullOrEmpty()) {
            val (out, enc) = MyanmarConverter.toggle(this, selected)
            if (enc == MyanmarConverter.Encoding.NONE) toast(R.string.zg_none) else { ic.commitText(out, 1); toastDone(enc) }
            return
        }
        val before = ic.getTextBeforeCursor(MAX_CONVERT, 0)?.toString() ?: ""
        val after = ic.getTextAfterCursor(MAX_CONVERT, 0)?.toString() ?: ""
        val enc = MyanmarConverter.detect(before + after)
        if (enc == MyanmarConverter.Encoding.NONE) { toast(R.string.zg_none); return }
        val toUni = enc == MyanmarConverter.Encoding.ZAWGYI
        fun convert(t: String) = if (toUni) MyanmarConverter.toUnicode(this, t) else MyanmarConverter.toZawgyi(this, t)
        val newBefore = convert(before)
        val newAfter = convert(after)
        ic.beginBatchEdit()
        ic.deleteSurroundingText(before.length, after.length)
        ic.commitText(newBefore + newAfter, 1)
        ic.endBatchEdit()
        ic.getExtractedText(ExtractedTextRequest(), 0)?.let { et ->
            val pos = (et.selectionEnd - newAfter.length).coerceAtLeast(0)
            ic.setSelection(pos, pos)
        }
        toastDone(if (enc == MyanmarConverter.Encoding.ZAWGYI) MyanmarConverter.Encoding.UNICODE else MyanmarConverter.Encoding.ZAWGYI)
    }

    private fun toastDone(result: MyanmarConverter.Encoding) =
        toast(if (result == MyanmarConverter.Encoding.UNICODE) R.string.zg_to_uni else R.string.uni_to_zg)

    private fun toast(res: Int) = Toast.makeText(this, res, Toast.LENGTH_SHORT).show()

    private fun typeText(text: String) {
        val ic = currentInputConnection ?: return
        if (language == Prefs.LANG_MY && !symbols && prefs.burmeseVisualOrder) {
            burmese.type(text, ic)
        } else {
            burmese.reset()
            ic.commitText(activeFancy()?.apply(text) ?: text, 1)
        }
        if (!symbols && shift == ShiftState.ON) {
            shift = ShiftState.OFF
            refreshLayout()
        }
    }

    private fun handleSpace() {
        val ic = currentInputConnection ?: return
        burmese.reset()
        val now = SystemClock.uptimeMillis()
        val before = ic.getTextBeforeCursor(2, 0)?.toString() ?: ""
        if (language == Prefs.LANG_EN && !symbols && now - lastSpaceTime < 400 &&
            before.length == 2 && before[1] == ' ' && before[0].isLetterOrDigit()
        ) {
            ic.beginBatchEdit()
            ic.deleteSurroundingText(1, 0)
            ic.commitText(". ", 1)
            ic.endBatchEdit()
            lastSpaceTime = 0L
        } else {
            ic.commitText(" ", 1)
            lastSpaceTime = now
        }
        updateAutoShift()
    }

    private fun deleteOne() {
        val ic = currentInputConnection ?: return
        burmese.reset()
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) ic.commitText("", 1)
        else sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        updateAutoShift()
    }

    private fun handleEnter() {
        val ic = currentInputConnection ?: return
        burmese.reset()
        val info = currentInputEditorInfo
        val action = editorAction(info)
        if (action != null) ic.performEditorAction(action) else sendKeyChar('\n')
        updateAutoShift()
    }

    private fun handleShift() {
        if (symbols) {
            symbolsPage = 1 - symbolsPage
            refreshLayout()
            return
        }
        val now = SystemClock.uptimeMillis()
        shift = when (shift) {
            ShiftState.OFF -> ShiftState.ON
            ShiftState.ON -> if (now - lastShiftTime < 350) ShiftState.LOCKED else ShiftState.OFF
            ShiftState.LOCKED -> ShiftState.OFF
        }
        lastShiftTime = now
        refreshLayout()
    }

    private fun switchLanguage() {
        val langs = prefs.languages
        val next = langs[(langs.indexOf(language) + 1) % langs.size]
        language = next
        prefs.language = next
        shift = ShiftState.OFF
        symbols = false
        burmese.reset()
        refreshLayout()
        updateAutoShift()
    }

    private fun updateAutoShift() {
        if (language != Prefs.LANG_EN || symbols || shift == ShiftState.LOCKED) return
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo ?: return
        val caps = info.inputType != InputType.TYPE_NULL && ic.getCursorCapsMode(info.inputType) != 0
        val wanted = if (caps) ShiftState.ON else ShiftState.OFF
        if (wanted != shift) {
            shift = wanted
            refreshLayout()
        }
    }

    private fun updateCenterText() {
        if (!::keyboardView.isInitialized) return
        val c = Abroad.byId(prefs.abroadCountry)
        keyboardView.centerText = if (c != null && prefs.showMyanmarTime) "🇲🇲 ${Abroad.clock(Abroad.yangon)} · 🌏" else "❀ Yite Lite · 🌏"
    }

    private val abroadListener = object : AbroadPanel.Listener {
        override fun onAbroadText(text: String) {
            burmese.reset()
            currentInputConnection?.commitText(text, 1)
        }

        override fun onAbroadBack() = showAbroad(false)

        override fun onAbroadSettings() {
            startActivity(Intent(this@YiteLiteIME, AbroadActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            requestHideSelf(0)
        }

        override fun onAbroadDial(number: String) {
            startActivity(Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:$number")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            requestHideSelf(0)
        }
    }

    private fun activeFancy(): Fancy.Style? {
        if (language == Prefs.LANG_MY || symbols) return null
        val style = Fancy.byId(prefs.fancyStyle) ?: return null
        return if (fancyAllowed(currentInputEditorInfo)) style else null
    }

    private fun fancyAllowed(info: EditorInfo?): Boolean {
        if (info == null) return true
        val cls = info.inputType and InputType.TYPE_MASK_CLASS
        val variation = info.inputType and InputType.TYPE_MASK_VARIATION
        if (cls != InputType.TYPE_CLASS_TEXT) return false
        return variation !in setOf(
            InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_URI,
        )
    }

    private val fancyListener = object : FancyPanel.Listener {
        override fun onFancyPicked(id: String?) {
            prefs.fancyStyle = id
            if (id != null) InterestSignals.record(this@YiteLiteIME, InterestSignals.Feature.FANCY_TEXT)
            if (id != null && language == Prefs.LANG_MY && Prefs.LANG_EN in prefs.languages) {
                language = Prefs.LANG_EN
                prefs.language = Prefs.LANG_EN
            }
            symbols = false
            showFancy(false)
            refreshLayout()
        }
    }

    private fun showFancy(show: Boolean) {
        if (!::fancyPanel.isInitialized) return
        if (show) {
            burmese.reset()
            emojiPanel.visibility = View.GONE
            if (::abroadPanel.isInitialized) abroadPanel.visibility = View.GONE
            fancyPanel.currentId = prefs.fancyStyle
            fancyPanel.fixedHeight = keyboardView.preferredHeight()
            fancyPanel.rebuild()
            fancyPanel.visibility = View.VISIBLE
            keyboardView.visibility = View.INVISIBLE
        } else {
            fancyPanel.visibility = View.GONE
            keyboardView.visibility = View.VISIBLE
        }
    }

    private fun showAbroad(show: Boolean) {
        if (!::abroadPanel.isInitialized) return
        if (show) {
            burmese.reset()
            emojiPanel.visibility = View.GONE
            if (::fancyPanel.isInitialized) fancyPanel.visibility = View.GONE
            abroadPanel.fixedHeight = keyboardView.preferredHeight()
            abroadPanel.refresh()
            abroadPanel.visibility = View.VISIBLE
            keyboardView.visibility = View.INVISIBLE
        } else {
            abroadPanel.visibility = View.GONE
            keyboardView.visibility = View.VISIBLE
        }
    }

    private fun showEmoji(show: Boolean) {
        if (!::emojiPanel.isInitialized) return
        if (show) {
            if (::abroadPanel.isInitialized) abroadPanel.visibility = View.GONE
            if (::fancyPanel.isInitialized) fancyPanel.visibility = View.GONE
            burmese.reset()
            emojiPanel.fixedHeight = keyboardView.preferredHeight()
            emojiPanel.visibility = View.VISIBLE
            keyboardView.visibility = View.INVISIBLE
        } else {
            emojiPanel.visibility = View.GONE
            keyboardView.visibility = View.VISIBLE
        }
    }

    private fun editorAction(info: EditorInfo?): Int? {
        if (info == null) return null
        if ((info.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) return null
        val action = info.imeOptions and EditorInfo.IME_MASK_ACTION
        return when (action) {
            EditorInfo.IME_ACTION_GO, EditorInfo.IME_ACTION_SEARCH, EditorInfo.IME_ACTION_SEND,
            EditorInfo.IME_ACTION_NEXT, EditorInfo.IME_ACTION_DONE, EditorInfo.IME_ACTION_PREVIOUS -> action
            else -> null
        }
    }

    companion object {
        private const val CLIP_SENSITIVE = "android.content.extra.IS_SENSITIVE"
        private const val MAX_CONVERT = 5000
    }

    private fun enterLabel(info: EditorInfo): String = when (editorAction(info)) {
        EditorInfo.IME_ACTION_GO -> "Go"
        EditorInfo.IME_ACTION_SEARCH -> "🔍"
        EditorInfo.IME_ACTION_SEND -> "Send"
        EditorInfo.IME_ACTION_NEXT -> "Next"
        EditorInfo.IME_ACTION_DONE -> "Done"
        EditorInfo.IME_ACTION_PREVIOUS -> "Prev"
        else -> "↵"
    }
}
