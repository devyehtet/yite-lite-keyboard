package com.yitelite.keyboard

import android.graphics.Canvas
import android.graphics.Color
import java.util.Calendar

class Festival(
    val id: String,
    val name: String,
    val nameMy: String,
    val emoji: String,
    val hashtag: String,
    val endMonth: Int,
    val endDay: Int,
    val header: String,
    val cta: String,
    val titles: List<String>,
    val blessings: List<String>,
    val greetings: List<String>,
    val particles: FestivalPainter.Particles,
    val accent: Int,
    val ink: Int,
    val scene: (Canvas, Float, Float) -> Unit,
)

object Festivals {
    private fun c(hex: String) = Color.parseColor(hex)

    val all: List<Festival> = listOf(
        Festival(
            "htamane", "Htamane", "ထမနဲပွဲ", "🍚", "#YiteLiteHtamane", Calendar.MARCH, 10,
            "တပို့တွဲ ထမနဲ ဆုမင်္ဂလာ", "မင်းရဲ့ ထမနဲ ဆုကော? 👇",
            listOf("ထမနဲ ထိုးသူ 💪", "နှမ်းလေး ပေါက်ပေါက် ✨", "အုန်းသီးလေး 🥥", "ဂျင်းစပ်စပ် 🔥", "ထမနဲ ချက်ဆရာကြီး 👨‍🍳", "ကောက်ညှင်း ချိုချို 🍚"),
            listOf("ထမနဲလို ပူးကပ်တဲ့ မိတ်ဆွေတွေ ရမယ် 🤝", "ချိုမြိန်တဲ့ နှစ်တစ်နှစ် ဖြစ်မယ် 🍯", "ကြိုးစားသလောက် ပြန်ရမယ် 💪",
                "မိသားစု စုစုစည်းစည်း ရှိမယ် 🏡", "ငွေကြေး ပြည့်ပြည့်လျှံလျှံ ရှိမယ် 💰", "ကျန်းမာရေး ပူပူနွေးနွေး ကောင်းမယ် 🔥"),
            listOf("ထမနဲ လာစားကြနော် 🍚", "တပို့တွဲလပြည့် ပျော်ရွှင်ပါစေ 🌕", "ထမနဲထိုးပွဲ လာကူကြနော် 💪"),
            FestivalPainter.Particles.SPARKS, c("#BF360C"), c("#4E342E"), FestivalPainter::htamane,
        ),
        Festival(
            "thingyan", "Thingyan", "သင်္ကြန်", "💦", "#YiteLiteThingyan", Calendar.APRIL, 17,
            "သင်္ကြန် ကံကြမ္မာ", "မင်းရဲ့ ကံကြမ္မာကော? 👇",
            listOf("ရေပက်ဘုရင် 👑💦", "ပိတောက်ပန်းလေး 🌼", "သနပ်ခါး ချောချော ✨", "ရေသေနတ် စစ်သူကြီး 🔫", "မဏ္ဍပ် DJ 🎶",
                "မုန့်လုံးရေပေါ် ချစ်စရာ 🍡", "ငွေဖလား ကံထူးရှင် 🥣", "ရေစိုမှာကြောက်သူ 🙈", "ရေပုံးကြီး အရှင် 🪣", "သင်္ကြန် Dancer 💃"),
            listOf("ဒီနှစ် ငွေကြေးတွေ ရေလိုစီးဝင်မယ့်နှစ် 💰", "အချစ်ရေး ပိတောက်လို ပွင့်လန်းမယ့်နှစ် 💕", "ခရီးတွေ အများကြီး ထွက်ရမယ့်နှစ် ✈️",
                "ကျန်းမာပြီး စိတ်ချမ်းသာမယ့်နှစ် 💪", "အလုပ်မှာ ရာထူးတက်မယ့်နှစ် 📈", "သူငယ်ချင်းကောင်းတွေ တိုးလာမယ့်နှစ် 🤝",
                "စာမေးပွဲတွေ အောင်မြင်မယ့်နှစ် 🎓", "ထီပေါက်လောက်အောင် ကံထူးမယ့်နှစ် 🍀", "မိသားစု သာယာပျော်ရွှင်မယ့်နှစ် 🏡", "အိပ်မက်တွေ အကောင်အထည်ပေါ်မယ့်နှစ် 🌈"),
            listOf("မင်္ဂလာနှစ်သစ်ပါ 🌼💦", "သင်္ကြန် ပျော်ပျော်နော် 💦", "ရေလာပက်မယ်နော် 🔫💦", "ပိတောက်ပွင့်ပြီ 🌼", "နှစ်သစ်မှာ ကံကောင်းပါစေ 🍀"),
            FestivalPainter.Particles.THINGYAN, c("#E53935"), c("#0D47A1"), ThingyanPainter::scene,
        ),
        Festival(
            "kason", "Kason", "ကဆုန်", "🌳", "#YiteLiteKason", Calendar.MAY, 31,
            "ကဆုန် ညောင်ရေသွန်း ဆုမင်္ဂလာ", "မင်းရဲ့ ကဆုန်ဆုကော? 👇",
            listOf("ညောင်ပင်လေး 🌳", "ရေအိုးလှလှ 🏺", "စိတ်အေး ဗောဓိ 🍃", "ကဆုန်လပြည့် လမင်း 🌕", "ကုသိုလ်ရှင် ✨", "နေပူထဲက ရေအေး 💧"),
            listOf("ညောင်ပင်လို ရှင်သန်ကြီးထွားမယ့်နှစ် 🌳", "ပူတဲ့ရက်တွေမှာ အေးချမ်းမှုတွေ ရမယ် 💧", "ကုသိုလ်ကံတွေ ပွင့်လန်းမယ် ✨",
                "မိသားစု ကျန်းမာချမ်းသာမယ် 🏡", "ရည်ရွယ်ထားတာ အောင်မြင်မယ် 🎯", "ဘဝမှာ အရိပ်ကောင်းကောင်း ရမယ် 🍃"),
            listOf("ကဆုန်လပြည့် ညောင်ရေသွန်းပွဲ သွားကြရအောင် 🌳💧", "ကုသိုလ်ယူကြရအောင် 🙏", "ညောင်ရေအိုးလေး ကိုင်ပြီး လာခဲ့နော် 🏺"),
            FestivalPainter.Particles.LEAVES, c("#2E7D32"), c("#5D4037"), FestivalPainter::kason,
        ),
        Festival(
            "waso", "Waso", "ဝါဆို", "🌼", "#YiteLiteWaso", Calendar.JULY, 31,
            "ဝါဆို ဆုမင်္ဂလာ", "မင်းရဲ့ ဝါဆိုဆုကော? 👇",
            listOf("ဝါဆိုပန်းလေး 🌼", "မိုးစက်လေး 🌧️", "သင်္ကန်းကပ်ရှင် 🙏", "မိုးရာသီ ကဗျာဆရာ 📝", "ထီးလှလှ ☂️", "ကုသိုလ်ရှင် ✨"),
            listOf("မိုးလို ကံကောင်းတွေ ရွာမယ့် ဝါတွင်း 🌧️", "ဝါတွင်းမှာ ကောင်းတဲ့အကျင့်တစ်ခု စတင်ရမယ် 🌱", "စိတ်ငြိမ်ငြိမ်နဲ့ အောင်မြင်မှု ရမယ် 🙏",
                "ချစ်ရသူဆီက သတင်းကောင်း ရမယ် 💌", "ပညာရေးမှာ တိုးတက်မယ် 📚", "ငွေကြေး မိုးရေလို စီးဝင်မယ် 💰"),
            listOf("ဝါဆိုသင်္ကန်း ကပ်လှူကြရအောင် 🙏", "ဝါဆိုပန်းလေးတွေ ပွင့်ပြီ 🌼", "ဝါတွင်း ကုသိုလ်တွေ ယူကြရအောင် ✨"),
            FestivalPainter.Particles.RAIN, c("#E8892B"), c("#2F4F3A"), FestivalPainter::waso,
        ),
        Festival(
            "thadingyut", "Thadingyut", "သီတင်းကျွတ်", "🏮", "#YiteLiteThadingyut", Calendar.OCTOBER, 31,
            "သီတင်းကျွတ် မီးထွန်း ဆုမင်္ဂလာ", "မင်းရဲ့ မီးထွန်းဆုကော? 👇",
            listOf("ဆီမီးလေး ✨", "မီးပုံးလှလှ 🏮", "ကန်တော့ခံ ကံကောင်းရှင် 🙏", "လမင်းလေး 🌕", "ကြယ်မီးအိမ် ⭐", "အလင်းဆောင်သူ 💡"),
            listOf("အိမ်ထဲကို အလင်းနဲ့ ကံကောင်းတွေ ဝင်လာမယ် ✨", "ကန်တော့တဲ့သူတိုင်းဆီက ဆုမင်္ဂလာ ရမယ် 🙏", "အလုပ်ကိစ္စတွေ လင်းလင်းချင်းချင်း ဖြစ်မယ် 💡",
                "ချစ်ရသူနဲ့ အတူ မီးထွန်းရမယ် 💕", "ငွေကြေး ထိန်ထိန်လင်းမယ် 💰", "စိတ်အေးချမ်းမှု ရမယ် 🌕"),
            listOf("မင်္ဂလာ သီတင်းကျွတ်ပါ 🏮", "မီးထွန်းပွဲ ပျော်ရွှင်ပါစေ ✨", "ကန်တော့ပါတယ် 🙏 ကျန်းမာပါစေ"),
            FestivalPainter.Particles.LIGHTS, c("#8E24AA"), c("#3A1F6E"), FestivalPainter::thadingyut,
        ),
        Festival(
            "tazaungdaing", "Tazaungdaing", "တန်ဆောင်တိုင်", "🎈", "#YiteLiteTazaungdaing", Calendar.NOVEMBER, 30,
            "တန်ဆောင်တိုင် ဆုတောင်း မီးပုံးပျံ", "မင်းရဲ့ မီးပုံးပျံ ဆုကော? 👇",
            listOf("ကံကောင်း မီးပုံးပျံ 🎈", "ကြယ်ဖောက် မီးပုံး 🎆", "လမင်း ဆုတောင်းရှင် 🌕", "မသိုးသင်္ကန်း ရက်သူ 🧵", "တောင်ကြီးမီးပုံး ချန်ပီယံ 🏆", "ညမီးရှူး ပန်းချီဆရာ ✨"),
            listOf("ဆုတောင်းတိုင်း မီးပုံးလို မြင့်မြင့်တက်မယ် 🎈", "လိုချင်တာတွေ ကောင်းကင်ကနေ ကြွေကျလာမယ် ✨", "ဒီနှစ်ကုန်မှာ အိပ်မက်တစ်ခု ပြည့်မယ် 🌕",
                "ချစ်သူနဲ့ မီးပုံးအတူ လွှတ်ရမယ် 💕", "ကံတရားက မီးပန်းလို ပေါက်ကွဲမယ် 🎆", "ခရီးဝေးကနေ သတင်းကောင်း ရမယ် ✈️"),
            listOf("မင်္ဂလာ တန်ဆောင်တိုင်ပါ 🎈", "မီးပုံးပျံ လွှတ်ပွဲ သွားကြမလား 🎆", "ဆုတောင်းတိုင်း ပြည့်ပါစေ 🌕✨"),
            FestivalPainter.Particles.RISE, c("#D84315"), c("#1A237E"), FestivalPainter::tazaungdaing,
        ),
    )

    fun byId(id: String) = all.firstOrNull { it.id == id } ?: all.first()

    fun upcoming(cal: Calendar = Calendar.getInstance()): Pair<Festival, Int> {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH)
        val d = cal.get(Calendar.DAY_OF_MONTH)
        for (f in all) if (m < f.endMonth || (m == f.endMonth && d <= f.endDay)) return f to y
        return all.first() to y + 1
    }

    fun yearFor(f: Festival, cal: Calendar = Calendar.getInstance()): Int {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH)
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return if (m < f.endMonth || (m == f.endMonth && d <= f.endDay)) y else y + 1
    }
}
