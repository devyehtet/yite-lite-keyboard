package com.yitelite.keyboard

import android.view.ViewGroup
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import kotlin.math.max

fun AppCompatActivity.fitSystemBars() {
    val content = findViewById<ViewGroup>(android.R.id.content)
    val page = content.getChildAt(0)
    val left = page.paddingLeft
    val top = page.paddingTop
    val right = page.paddingRight
    val bottom = page.paddingBottom
    val pans = window.attributes.softInputMode and WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST ==
        WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN

    ViewCompat.setOnApplyWindowInsetsListener(content) { _, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
        val keyboard = if (pans) 0 else insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
        content.updatePadding(bottom = keyboard)
        page.updatePadding(
            left = left + bars.left,
            top = top + bars.top,
            right = right + bars.right,
            bottom = bottom + max(bars.bottom - keyboard, 0),
        )
        WindowInsetsCompat.CONSUMED
    }
}
