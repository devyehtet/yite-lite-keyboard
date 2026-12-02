package com.yitelite.keyboard

import android.content.Context
import java.io.File

enum class FlowerStyle { FIVE_PETAL, DAISY, ROSE, LAVENDER, PEONY, LOTUS, TULIP, NONE }

class FlowerTheme(
    val id: String,
    val name: String,
    val bgTop: Int,
    val bgBottom: Int,
    val style: FlowerStyle,
    val petals: List<Int>,
    val center: Int,
    val leaf: Int,
    val keyColor: Int,
    val specialKeyColor: Int,
    val keyText: Int,
    val accent: Int,
    val accentText: Int,
    val shadow: Int,
    val scene: String? = null,
    val cropTop: Float = 0f,
    val cropBottom: Float = 1f,
)

private fun c(v: Long): Int = v.toInt()

object Themes {
    const val PHOTO_ID = "photo"

    val all: List<FlowerTheme> = listOf(
        FlowerTheme(
            "sakura", "Sakura Blush", c(0xFFFFF0F5), c(0xFFF9C6D6), FlowerStyle.FIVE_PETAL,
            listOf(c(0xFFF48FB1), c(0xFFF8BBD0), c(0xFFFFFFFF), c(0xFFF06292)),
            c(0xFFFFE082), c(0xFF9CCC9C),
            c(0xC8FFFFFF), c(0xB3F8D7E3), c(0xFF6B2C45), c(0xFFEC6A92), c(0xFFFFFFFF), c(0x26A0446A),
        ),
        FlowerTheme(
            "lavender", "Lavender Field", c(0xFFF3EEFF), c(0xFFCDBBF0), FlowerStyle.LAVENDER,
            listOf(c(0xFF9575CD), c(0xFFB39DDB), c(0xFF7E57C2), c(0xFFD1C4E9)),
            c(0xFFFFFFFF), c(0xFF8FB996),
            c(0xC8FFFFFF), c(0xB3E6DCFA), c(0xFF41306A), c(0xFF8E6CCF), c(0xFFFFFFFF), c(0x263C2A6E),
        ),
        FlowerTheme(
            "sunflower", "Sunflower", c(0xFFFFF8E1), c(0xFFFFD54F), FlowerStyle.DAISY,
            listOf(c(0xFFFFC107), c(0xFFFFB300), c(0xFFFFD740)),
            c(0xFF6D4C41), c(0xFF7CB342),
            c(0xCCFFFFFF), c(0xB3FFF0C2), c(0xFF5A3E00), c(0xFFF4A100), c(0xFFFFFFFF), c(0x268A6100),
        ),
        FlowerTheme(
            "midnight_rose", "Midnight Rose", c(0xFF1A1024), c(0xFF3B1734), FlowerStyle.ROSE,
            listOf(c(0xFFC2185B), c(0xFFE91E63), c(0xFF880E4F), c(0xFFF06292)),
            c(0xFFFFCDD2), c(0xFF2E5D3A),
            c(0x26FFFFFF), c(0x14FFFFFF), c(0xFFFBE9EF), c(0xFFE91E63), c(0xFFFFFFFF), c(0x40000000),
        ),
        FlowerTheme(
            "mint_daisy", "Mint Daisy", c(0xFFEFFBF5), c(0xFFA8E6CF), FlowerStyle.DAISY,
            listOf(c(0xFFFFFFFF), c(0xFFFDFDFD), c(0xFFF1F8E9)),
            c(0xFFFFD54F), c(0xFF66BB6A),
            c(0xC8FFFFFF), c(0xB3D6F2E5), c(0xFF1E4D3B), c(0xFF3FA37B), c(0xFFFFFFFF), c(0x261E4D3B),
        ),
        FlowerTheme(
            "peony", "Peach Peony", c(0xFFFFF1E8), c(0xFFFFC4A8), FlowerStyle.PEONY,
            listOf(c(0xFFFF8A80), c(0xFFFFAB91), c(0xFFF48FB1), c(0xFFFF7043)),
            c(0xFFFFF3E0), c(0xFF9CCC65),
            c(0xC8FFFFFF), c(0xB3FFE0D0), c(0xFF6B3524), c(0xFFF2735A), c(0xFFFFFFFF), c(0x268A3B22),
        ),
        FlowerTheme(
            "ocean_lotus", "Ocean Lotus", c(0xFF0E2A43), c(0xFF1D6A86), FlowerStyle.LOTUS,
            listOf(c(0xFFF8BBD0), c(0xFFF48FB1), c(0xFFFFE0EC)),
            c(0xFFFFF59D), c(0xFF2E7D6B),
            c(0x26FFFFFF), c(0x14FFFFFF), c(0xFFF1FAFF), c(0xFFF48FB1), c(0xFF3A1028), c(0x40000000),
        ),
        FlowerTheme(
            "tulip", "Tulip Garden", c(0xFFFFF5F7), c(0xFFF8D3DD), FlowerStyle.TULIP,
            listOf(c(0xFFE53935), c(0xFFFB8C00), c(0xFFEC407A), c(0xFFFFB300)),
            c(0xFFFFFFFF), c(0xFF66A35A),
            c(0xC8FFFFFF), c(0xB3FBE1E8), c(0xFF5A1F2B), c(0xFFE04E5E), c(0xFFFFFFFF), c(0x268A2E3E),
        ),
    )

    private fun city(
        id: String, name: String, top: Long, bottom: Long, crop: Pair<Float, Float>,
        key: Long, special: Long, text: Long, accent: Long, accentText: Long, shadow: Long,
    ) = FlowerTheme(
        "city_$id", name, c(top), c(bottom), FlowerStyle.NONE, listOf(c(0xFFFFFFFF)), c(0xFFFFFFFF), c(0xFFFFFFFF),
        c(key), c(special), c(text), c(accent), c(accentText), c(shadow),
        scene = id, cropTop = crop.first, cropBottom = crop.second,
    )

    val cities: List<FlowerTheme> = listOf(
        city("thingyan", "Thingyan · သင်္ကြန်", 0xFF29B6F6, 0xFF0277BD, .36f to .86f,
            0x8CFFFFFF, 0x66FFFFFF, 0xFF0D47A1, 0xFFE53935, 0xFFFFFFFF, 0x26000000),
        city("tazaungdaing", "Tazaungdaing · တန်ဆောင်တိုင်", 0xFF060A24, 0xFF6E2C4F, .25f to .75f,
            0x29FFFFFF, 0x1AFFFFFF, 0xFFFFE7C2, 0xFFE53935, 0xFFFFFFFF, 0x40000000),
        city("thadingyut", "Thadingyut · သီတင်းကျွတ်", 0xFF0B0D2E, 0xFF5B2A6E, .45f to .95f,
            0x26FFFFFF, 0x17FFFFFF, 0xFFFFF3D6, 0xFFFFB300, 0xFF2A1B5C, 0x40000000),
        city("kason", "Kason · ကဆုန်", 0xFFFFB74D, 0xFFFFF6E0, .3f to .85f,
            0x8CFFFFFF, 0x66FFFFFF, 0xFF4E342E, 0xFF2E7D32, 0xFFFFFFFF, 0x26000000),
        city("waso", "Waso · ဝါဆို", 0xFF5E7A8C, 0xFF3F7A3A, .5f to .95f,
            0x80FFFFFF, 0x59FFFFFF, 0xFF1F3A2B, 0xFFE8892B, 0xFFFFFFFF, 0x26000000),
        city("htamane", "Htamane · ထမနဲ", 0xFF1A1A3A, 0xFF6B4226, .45f to .95f,
            0x29FFFFFF, 0x1AFFFFFF, 0xFFFFE0B2, 0xFFFF7A1A, 0xFFFFFFFF, 0x40000000),
        city("yangon", "Shwedagon · ရွှေတိဂုံ", 0xFF241645, 0xFFE8635A, .3f to .86f,
            0x2EFFFFFF, 0x1FFFFFFF, 0xFFFFF4D6, 0xFFE8A33D, 0xFF3B2140, 0x40000000),
        city("bagan", "Bagan · ပုဂံ", 0xFF8EC5E8, 0xFFFBD38D, .2f to .9f,
            0x8CFFFFFF, 0x66FFFFFF, 0xFF5A2E1E, 0xFFD84315, 0xFFFFFFFF, 0x26000000),
        city("mandalay", "Mandalay · မန္တလေး", 0xFF0D1638, 0xFF9A5A8A, .36f to .82f,
            0x29FFFFFF, 0x1AFFFFFF, 0xFFFFE7C2, 0xFFB23A3A, 0xFFFFFFFF, 0x40000000),
        city("inle", "Inle Lake · အင်းလေး", 0xFF7CC8F0, 0xFF3A86A8, .4f to .84f,
            0x80FFFFFF, 0x59FFFFFF, 0xFF14425A, 0xFF3A86A8, 0xFFFFFFFF, 0x26000000),
        city("goldenrock", "Golden Rock · ကျိုက်ထီးရိုး", 0xFF3B2A78, 0xFFF2A7C3, .36f to .92f,
            0x4D3B2A78, 0x663B2A78, 0xFFFFFFFF, 0xFFF2B829, 0xFF3B2A78, 0x40000000),
        city("yangon_night", "Yangon Night · ရန်ကုန်", 0xFF070B22, 0xFF3A2A63, .4f to .9f,
            0x24FFFFFF, 0x17FFFFFF, 0xFFFFE9B0, 0xFFFFC14D, 0xFF151633, 0x40000000),
    )

    val flowers: List<FlowerTheme> get() = all.filter { it.scene == null }

    val photo = FlowerTheme(
        PHOTO_ID, "Your photo", c(0xFF3A3A3A), c(0xFF161616), FlowerStyle.NONE,
        listOf(c(0xFFFFFFFF)), c(0xFFFFFFFF), c(0xFFFFFFFF),
        c(0x38FFFFFF), c(0x22FFFFFF), c(0xFFFFFFFF), c(0xFFEC6A92), c(0xFFFFFFFF), c(0x40000000),
    )

    /** Like [byId], but also knows the sponsored theme saved on this phone. */
    fun resolve(context: Context, id: String): FlowerTheme =
        if (id.startsWith(SponsoredThemes.PREFIX)) SponsoredThemes.saved(context, id) ?: all.first() else byId(id)

    fun byId(id: String): FlowerTheme =
        if (id == PHOTO_ID) photo else (all + cities).firstOrNull { it.id == id } ?: all.first()

    fun photoFile(context: Context) = File(context.filesDir, "keyboard_bg.jpg")
}
