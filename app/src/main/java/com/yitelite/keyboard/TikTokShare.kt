package com.yitelite.keyboard

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File

object TikTokShare {
    private val PACKAGES = listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill")

    fun dir(context: Context) = File(context.cacheDir, "share").apply { mkdirs() }

    fun uriFor(context: Context, file: File): Uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)

    fun share(activity: Activity, uri: Uri, mime: String, caption: String) {
        (activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
            .setPrimaryClip(ClipData.newPlainText("caption", caption))
        val send = Intent(Intent.ACTION_SEND)
            .setType(mime)
            .putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(Intent.EXTRA_TEXT, caption)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val tiktok = PACKAGES.firstOrNull { installed(activity, it) }
        if (tiktok != null) {
            Toast.makeText(activity, R.string.caption_copied, Toast.LENGTH_LONG).show()
            try {
                activity.startActivity(Intent(send).setPackage(tiktok))
                return
            } catch (_: Exception) {  }
        }
        activity.startActivity(Intent.createChooser(send, activity.getString(R.string.share_with)))
    }

    private fun installed(context: Context, pkg: String) = try {
        context.packageManager.getPackageInfo(pkg, 0); true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }
}
