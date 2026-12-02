package com.yitelite.keyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.LruCache
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.Executors
import kotlin.random.Random

class HouseAd(
    val id: Int,
    val advertiser: String,
    val title: String,
    val body: String?,
    val cta: String,
    val url: String,
    val image: String?,
    val icon: String?,
    val color: Int,
    val weight: Int,
    val dailyCap: Int? = null,
    val theme: ThemeColors? = null,
)

object AdServer {
    private val io = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private val images = LruCache<String, Bitmap>(12)

    @Volatile private var ads: List<HouseAd> = emptyList()
    @Volatile private var sponsored: List<HouseAd> = emptyList()
    @Volatile private var loadedQuery: String? = null
    @Volatile private var loadedAt = 0L
    @Volatile private var refreshMs = 30 * 60_000L
    @Volatile private var loading = false

    val listeners = CopyOnWriteArraySet<() -> Unit>()

    private fun base() = BuildConfig.AD_SERVER_URL.trimEnd('/')

    private class Audience(val gender: String?, val age: String?, val interests: Set<String>, val country: String?)

    private fun audience(context: Context, prefs: Prefs): Audience {
        if (!prefs.adPersonalized || prefs.adAge == AdSegments.UNDER_18) return Audience(null, null, emptySet(), null)
        val interests = (prefs.adInterests + InterestSignals.inferred(context)).toSet()
        return Audience(prefs.adGender, prefs.adAge, interests, prefs.abroadCountry)
    }

    fun allowedUrl(url: String): Boolean = Uri.parse(url).let { it.scheme == "https" && !it.host.isNullOrEmpty() }

    private fun allowedServerUrl(url: String): Boolean =
        allowedUrl(url) || (BuildConfig.DEBUG && url.startsWith("http://"))

    private fun query(context: Context): String {
        val prefs = Prefs(context)
        val a = audience(context, prefs)
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val b = Uri.Builder().appendQueryParameter("lang", prefs.language)
            .appendQueryParameter("hour", hour.toString())
        a.gender?.let { b.appendQueryParameter("g", it) }
        a.age?.let { b.appendQueryParameter("age", it) }
        if (a.interests.isNotEmpty()) b.appendQueryParameter("i", a.interests.sorted().joinToString(","))
        a.country?.let { b.appendQueryParameter("country", it) }
        return b.build().encodedQuery ?: ""
    }

    fun current(): List<HouseAd> = ads

    fun themes(): List<HouseAd> = sponsored

    fun refresh(context: Context, force: Boolean = false) {
        if (!allowedServerUrl(base())) return
        val app = context.applicationContext
        val q = query(app)
        if (ads.isEmpty() && loadedQuery == null) loadFromDisk(app, q)
        val fresh = q == loadedQuery && SystemClock.elapsedRealtime() - loadedAt < refreshMs
        if ((!force && fresh) || loading) return
        loading = true
        io.execute {
            try {
                val json = get("${base()}/api/v1/ads?$q")
                if (json != null) {
                    apply(json, q)
                    File(app.filesDir, FEED_FILE).writeText(JSONObject().put("query", q).put("feed", JSONObject(json)).toString())
                }
            } catch (_: Exception) {
            } finally {
                loading = false
            }
        }
    }

    private fun loadFromDisk(context: Context, q: String) {
        try {
            val saved = JSONObject(File(context.filesDir, FEED_FILE).readText())
            if (noHour(saved.optString("query")) == noHour(q)) {
                apply(saved.getJSONObject("feed").toString(), q, notify = false)
                loadedQuery = null
            }
        } catch (_: Exception) {
        }
    }

    private fun apply(json: String, q: String, notify: Boolean = true) {
        val root = JSONObject(json)
        refreshMs = root.optInt("refresh_minutes", 30).coerceIn(5, 24 * 60) * 60_000L
        ads = parse(root.optJSONArray("ads"))
        sponsored = parse(root.optJSONArray("themes")).filter { it.theme != null }
        loadedQuery = q
        loadedAt = SystemClock.elapsedRealtime()
        if (notify) main.post { listeners.forEach { it() } }
    }

    private fun parse(list: org.json.JSONArray?): List<HouseAd> {
        if (list == null) return emptyList()
        return (0 until list.length()).mapNotNull { i ->
            val o = list.getJSONObject(i)
            val url = o.optString("url")
            if (!allowedUrl(url)) return@mapNotNull null
            HouseAd(
                id = o.getInt("id"),
                advertiser = o.optString("advertiser"),
                title = o.optString("title"),
                body = o.optString("body").takeIf { it.isNotBlank() && it != "null" },
                cta = o.optString("cta", "Open"),
                url = url,
                image = o.optString("image").takeIf { it.isNotBlank() && it != "null" && allowedServerUrl(it) },
                icon = o.optString("icon").takeIf { it.isNotBlank() && it != "null" },
                color = try { Color.parseColor(o.optString("color", "#EC6A92")) } catch (_: Exception) { 0xFFEC6A92.toInt() },
                weight = o.optInt("weight", 10).coerceAtLeast(1),
                dailyCap = o.optInt("daily_cap", 0).takeIf { it > 0 },
                theme = ThemeColors.from(o.optJSONObject("theme")),
            )
        }
    }

    fun pick(context: Context, notId: Int? = null): HouseAd? {
        val open = ads.filter { AdCaps.allowed(context, it) }
        val pool = open.filter { it.id != notId }.ifEmpty { open }
        if (pool.isEmpty()) return null
        var r = Random.nextInt(pool.sumOf { it.weight })
        for (ad in pool) {
            r -= ad.weight
            if (r < 0) return ad
        }
        return pool.last()
    }

    fun image(context: Context, ad: HouseAd, done: (Bitmap?) -> Unit) {
        val url = ad.image ?: return done(null)
        images.get(url)?.let { return done(it) }
        val dir = File(context.applicationContext.cacheDir, "ad_images").apply { mkdirs() }
        io.execute {
            val file = File(dir, sha1(url))
            val bmp = try {
                if (!file.exists()) download(url, file)
                decode(file)
            } catch (_: Exception) { null }
            if (bmp != null) images.put(url, bmp)
            main.post { done(bmp) }
        }
    }

    /** Adds a new random click ID to the ad's link, so the advertiser's site can report a lead for this tap. */
    fun withClickId(url: String, cid: String): String {
        val hash = url.indexOf('#')
        val base = if (hash >= 0) url.substring(0, hash) else url
        val fragment = if (hash >= 0) url.substring(hash) else ""
        return base + (if ('?' in base) "&" else "?") + "ytl_cid=" + cid + fragment
    }

    fun report(context: Context, ad: HouseAd, event: String, cid: String? = null) {
        val a = audience(context, Prefs(context))
        val body = JSONObject().put("ad_id", ad.id).put("event", event)
        cid?.let { body.put("cid", it) }
        a.gender?.let { body.put("g", it) }
        a.age?.let { body.put("age", it) }
        a.country?.let { body.put("country", it) }
        io.execute {
            try { post("${base()}/api/v1/events", body.toString()) } catch (_: Exception) { }
        }
    }

    private fun open(url: String): HttpURLConnection = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 8_000
        readTimeout = 8_000
        instanceFollowRedirects = false
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", "YiteLiteKeyboard/${BuildConfig.VERSION_NAME}")
    }

    private fun get(url: String): String? {
        val c = open(url)
        return try {
            if (c.responseCode == 200) readLimited(c.inputStream) else null
        } finally { c.disconnect() }
    }

    private fun readLimited(input: InputStream): String? = input.use {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8 * 1024)
        while (true) {
            val n = it.read(buf)
            if (n < 0) break
            if (out.size() + n > MAX_FEED_BYTES) return null
            out.write(buf, 0, n)
        }
        out.toString("UTF-8")
    }

    private fun decode(file: File): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        val side = maxOf(bounds.outWidth, bounds.outHeight)
        if (side <= 0 || side > MAX_IMAGE_SIDE) return null
        var sample = 1
        while (side / (sample * 2) >= ICON_SIDE) sample *= 2
        return BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
    }

    private fun post(url: String, json: String) {
        val c = open(url).apply {
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
        }
        try {
            c.outputStream.use { it.write(json.toByteArray()) }
            c.responseCode
        } finally { c.disconnect() }
    }

    private fun download(url: String, to: File) {
        val c = open(url)
        try {
            if (c.responseCode != 200) return
            val tmp = File(to.path + ".part")
            c.inputStream.use { input ->
                tmp.outputStream().use { out ->
                    val buf = ByteArray(16 * 1024)
                    var total = 0
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        total += n
                        if (total > MAX_IMAGE_BYTES) { tmp.delete(); return }
                        out.write(buf, 0, n)
                    }
                }
            }
            tmp.renameTo(to)
        } finally { c.disconnect() }
    }

    private fun noHour(q: String) = q.replace(Regex("(^|&)hour=\\d+"), "")

    private fun sha1(s: String) = MessageDigest.getInstance("SHA-1").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }

    private const val FEED_FILE = "ad_feed.json"
    private const val MAX_FEED_BYTES = 256 * 1024
    private const val MAX_IMAGE_SIDE = 4_096
    private const val ICON_SIDE = 256
    private const val MAX_IMAGE_BYTES = 1_500_000
}
