package com.yitelite.keyboard

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

class Country(
    val id: String,
    val nameMy: String,
    val flag: String,
    val lang: String,
    val currency: String,
    val symbol: String,
    val emergency: List<Pair<String, String>>,
)

class Phrase(val group: String, val my: String, val text: Map<String, Pair<String, String>>)

object Abroad {
    val countries = listOf(
        Country("th", "ထိုင်း", "🇹🇭", "th", "THB", "฿", listOf("ရဲ" to "191", "လူနာတင်ကား" to "1669", "မီးသတ်" to "199", "ခရီးသွား ရဲ" to "1155")),
        Country("my", "မလေးရှား", "🇲🇾", "ms", "MYR", "RM", listOf("ရဲ / လူနာတင်ကား" to "999", "မီးသတ်" to "994")),
        Country("sg", "စင်ကာပူ", "🇸🇬", "en", "SGD", "S$", listOf("ရဲ" to "999", "လူနာတင်ကား / မီးသတ်" to "995")),
        Country("jp", "ဂျပန်", "🇯🇵", "ja", "JPY", "¥", listOf("ရဲ" to "110", "လူနာတင်ကား / မီးသတ်" to "119")),
        Country("kr", "ကိုရီးယား", "🇰🇷", "ko", "KRW", "₩", listOf("ရဲ" to "112", "လူနာတင်ကား / မီးသတ်" to "119", "နိုင်ငံခြားသား အကူအညီ" to "1345")),
        Country("tw", "ထိုင်ဝမ်", "🇹🇼", "zh", "TWD", "NT$", listOf("ရဲ" to "110", "လူနာတင်ကား / မီးသတ်" to "119", "နိုင်ငံခြား အလုပ်သမား hotline" to "1955")),
        Country("ae", "ယူအေအီး (ဒူဘိုင်း)", "🇦🇪", "en", "AED", "AED", listOf("ရဲ" to "999", "လူနာတင်ကား" to "998", "မီးသတ်" to "997")),
        Country("us", "အမေရိကန်", "🇺🇸", "en", "USD", "$", listOf("ရဲ / လူနာတင်ကား / မီးသတ်" to "911")),
        Country("gb", "ယူကေ", "🇬🇧", "en", "GBP", "£", listOf("ရဲ / လူနာတင်ကား / မီးသတ်" to "999")),
        Country("au", "ဩစတြေးလျ", "🇦🇺", "en", "AUD", "A$", listOf("ရဲ / လူနာတင်ကား / မီးသတ်" to "000")),
    )

    fun byId(id: String?) = countries.firstOrNull { it.id == id }

    val groups = listOf("အခြေခံ", "အရေးပေါ်", "ကျန်းမာရေး", "နေ့စဉ်", "အလုပ်")

    private fun p(group: Int, my: String, vararg t: Pair<String, Pair<String, String>>) = Phrase(groups[group], my, mapOf(*t))

    val phrases = listOf(
        p(0, "မင်္ဂလာပါ",
            "th" to ("สวัสดีครับ/ค่ะ" to "sawatdee khrap/kha"), "ms" to ("Hai, apa khabar?" to ""), "ja" to ("こんにちは" to "konnichiwa"),
            "ko" to ("안녕하세요" to "annyeonghaseyo"), "zh" to ("你好" to "nǐ hǎo"), "en" to ("Hello" to "")),
        p(0, "ကျေးဇူးတင်ပါတယ်",
            "th" to ("ขอบคุณครับ/ค่ะ" to "khop khun khrap/kha"), "ms" to ("Terima kasih" to ""), "ja" to ("ありがとうございます" to "arigatou gozaimasu"),
            "ko" to ("감사합니다" to "gamsahamnida"), "zh" to ("謝謝" to "xièxie"), "en" to ("Thank you" to "")),
        p(0, "တောင်းပန်ပါတယ် / ခွင့်ပြုပါ",
            "th" to ("ขอโทษครับ/ค่ะ" to "kho thot khrap/kha"), "ms" to ("Maaf" to ""), "ja" to ("すみません" to "sumimasen"),
            "ko" to ("죄송합니다" to "joesonghamnida"), "zh" to ("對不起" to "duìbuqǐ"), "en" to ("Sorry / Excuse me" to "")),
        p(0, "နားမလည်ဘူး၊ ဖြည်းဖြည်း ပြောပေးပါ",
            "th" to ("ไม่เข้าใจ ช่วยพูดช้าๆ หน่อยครับ/ค่ะ" to "mai khao jai, chuay phut cha cha noi"), "ms" to ("Saya tidak faham. Tolong cakap perlahan-lahan." to ""),
            "ja" to ("わかりません。ゆっくり話してください。" to "wakarimasen. yukkuri hanashite kudasai"), "ko" to ("잘 모르겠어요. 천천히 말해 주세요." to "jal moreugesseoyo. cheoncheonhi malhae juseyo"),
            "zh" to ("我聽不懂，請說慢一點。" to "wǒ tīng bù dǒng, qǐng shuō màn yìdiǎn"), "en" to ("I don't understand. Please speak slowly." to "")),
        p(0, "မြန်မာနိုင်ငံက လာတာပါ",
            "th" to ("ผม/ฉันมาจากเมียนมา" to "phom/chan ma jak Myanmar"), "ms" to ("Saya dari Myanmar." to ""), "ja" to ("ミャンマーから来ました。" to "Myanmā kara kimashita"),
            "ko" to ("저는 미얀마에서 왔어요." to "jeoneun miyanma-eseo wasseoyo"), "zh" to ("我是從緬甸來的。" to "wǒ shì cóng Miǎndiàn lái de"), "en" to ("I am from Myanmar." to "")),
        p(0, "ရေးပြပေးပါ",
            "th" to ("ช่วยเขียนให้หน่อยครับ/ค่ะ" to "chuay khian hai noi"), "ms" to ("Tolong tulis." to ""), "ja" to ("書いてください。" to "kaite kudasai"),
            "ko" to ("써 주세요." to "sseo juseyo"), "zh" to ("請寫下來。" to "qǐng xiě xiàlái"), "en" to ("Please write it down." to "")),

        p(1, "ကူညီပါဦး!",
            "th" to ("ช่วยด้วย!" to "chuay duay"), "ms" to ("Tolong saya!" to ""), "ja" to ("助けてください！" to "tasukete kudasai"),
            "ko" to ("도와주세요!" to "dowajuseyo"), "zh" to ("請幫幫我！" to "qǐng bāngbang wǒ"), "en" to ("Please help me!" to "")),
        p(1, "လူနာတင်ကား ခေါ်ပေးပါ",
            "th" to ("ช่วยเรียกรถพยาบาลหน่อย" to "chuay riak rot phayaban noi"), "ms" to ("Tolong panggil ambulans." to ""), "ja" to ("救急車を呼んでください。" to "kyūkyūsha o yonde kudasai"),
            "ko" to ("구급차를 불러 주세요." to "gugeupchareul bulleo juseyo"), "zh" to ("請叫救護車。" to "qǐng jiào jiùhùchē"), "en" to ("Please call an ambulance." to "")),
        p(1, "ရဲ ခေါ်ပေးပါ",
            "th" to ("ช่วยเรียกตำรวจหน่อย" to "chuay riak tamruat noi"), "ms" to ("Tolong panggil polis." to ""), "ja" to ("警察を呼んでください。" to "keisatsu o yonde kudasai"),
            "ko" to ("경찰을 불러 주세요." to "gyeongchareul bulleo juseyo"), "zh" to ("請叫警察。" to "qǐng jiào jǐngchá"), "en" to ("Please call the police." to "")),
        p(1, "လမ်းပျောက်နေတယ်",
            "th" to ("ผม/ฉันหลงทาง" to "phom/chan long thang"), "ms" to ("Saya sesat." to ""), "ja" to ("道に迷いました。" to "michi ni mayoimashita"),
            "ko" to ("길을 잃었어요." to "gireul ilheosseoyo"), "zh" to ("我迷路了。" to "wǒ mílù le"), "en" to ("I'm lost." to "")),
        p(1, "ပတ်စ်ပို့ ပျောက်သွားတယ်",
            "th" to ("ผม/ฉันทำพาสปอร์ตหาย" to "phom/chan tham passport hai"), "ms" to ("Pasport saya hilang." to ""), "ja" to ("パスポートをなくしました。" to "pasupōto o nakushimashita"),
            "ko" to ("여권을 잃어버렸어요." to "yeogwoneul ilheobeoryeosseoyo"), "zh" to ("我的護照不見了。" to "wǒ de hùzhào bú jiàn le"), "en" to ("I lost my passport." to "")),
        p(1, "ဒီဖုန်းနံပါတ်ကို ဆက်ပေးပါ",
            "th" to ("ช่วยโทรเบอร์นี้หน่อย" to "chuay tho ber nee noi"), "ms" to ("Tolong telefon nombor ini." to ""), "ja" to ("この番号に電話してください。" to "kono bangō ni denwa shite kudasai"),
            "ko" to ("이 번호로 전화해 주세요." to "i beonhoro jeonhwahae juseyo"), "zh" to ("請打這個電話號碼。" to "qǐng dǎ zhège diànhuà hàomǎ"), "en" to ("Please call this number." to "")),

        p(2, "နေမကောင်းဘူး",
            "th" to ("ผม/ฉันไม่สบาย" to "phom/chan mai sabai"), "ms" to ("Saya tidak sihat." to ""), "ja" to ("体の調子が悪いです。" to "karada no chōshi ga warui desu"),
            "ko" to ("몸이 아파요." to "momi apayo"), "zh" to ("我身體不舒服。" to "wǒ shēntǐ bù shūfu"), "en" to ("I don't feel well." to "")),
        p(2, "ဆေးရုံ ဘယ်မှာလဲ",
            "th" to ("โรงพยาบาลอยู่ที่ไหน" to "rong phayaban yu thi nai"), "ms" to ("Di mana hospital?" to ""), "ja" to ("病院はどこですか？" to "byōin wa doko desu ka"),
            "ko" to ("병원이 어디예요?" to "byeongwoni eodiyeyo"), "zh" to ("醫院在哪裡？" to "yīyuàn zài nǎlǐ"), "en" to ("Where is the hospital?" to "")),
        p(2, "ဒီနေရာ နာတယ်",
            "th" to ("เจ็บตรงนี้" to "jep trong nee"), "ms" to ("Sakit di sini." to ""), "ja" to ("ここが痛いです。" to "koko ga itai desu"),
            "ko" to ("여기가 아파요." to "yeogiga apayo"), "zh" to ("這裡痛。" to "zhèlǐ tòng"), "en" to ("It hurts here." to "")),
        p(2, "ဆရာဝန် ပြချင်တယ်",
            "th" to ("ผม/ฉันอยากพบหมอ" to "phom/chan yak phop mo"), "ms" to ("Saya perlu jumpa doktor." to ""), "ja" to ("医者に診てもらいたいです。" to "isha ni mite moraitai desu"),
            "ko" to ("의사를 만나고 싶어요." to "uisareul mannago sipeoyo"), "zh" to ("我要看醫生。" to "wǒ yào kàn yīshēng"), "en" to ("I need to see a doctor." to "")),

        p(3, "အိမ်သာ ဘယ်မှာလဲ",
            "th" to ("ห้องน้ำอยู่ที่ไหน" to "hong nam yu thi nai"), "ms" to ("Di mana tandas?" to ""), "ja" to ("トイレはどこですか？" to "toire wa doko desu ka"),
            "ko" to ("화장실이 어디예요?" to "hwajangsiri eodiyeyo"), "zh" to ("廁所在哪裡？" to "cèsuǒ zài nǎlǐ"), "en" to ("Where is the toilet?" to "")),
        p(3, "ဒါ ဘယ်လောက်လဲ",
            "th" to ("อันนี้เท่าไหร่" to "an nee thao rai"), "ms" to ("Berapa harga ini?" to ""), "ja" to ("これはいくらですか？" to "kore wa ikura desu ka"),
            "ko" to ("이거 얼마예요?" to "igeo eolmayeyo"), "zh" to ("這個多少錢？" to "zhège duōshǎo qián"), "en" to ("How much is this?" to "")),
        p(3, "ဈေးလျှော့ပေးလို့ ရမလား",
            "th" to ("ลดได้ไหม" to "lot dai mai"), "ms" to ("Boleh kurang sikit?" to ""), "ja" to ("少し安くなりますか？" to "sukoshi yasuku narimasu ka"),
            "ko" to ("좀 깎아 주세요." to "jom kkakka juseyo"), "zh" to ("可以便宜一點嗎？" to "kěyǐ piányi yìdiǎn ma"), "en" to ("Can you give me a discount?" to "")),
        p(3, "ရေ/မီး ပျက်နေတယ်",
            "th" to ("น้ำ/ไฟเสีย" to "nam/fai sia"), "ms" to ("Air/elektrik rosak." to ""), "ja" to ("水／電気が使えません。" to "mizu/denki ga tsukaemasen"),
            "ko" to ("물이 안 나와요 / 전기가 안 들어와요." to "muri an nawayo / jeongiga an deureowayo"), "zh" to ("沒有水／沒有電。" to "méiyǒu shuǐ / méiyǒu diàn"), "en" to ("The water / electricity is not working." to "")),
        p(3, "ဘူတာ ဘယ်မှာလဲ",
            "th" to ("สถานีอยู่ที่ไหน" to "sathani yu thi nai"), "ms" to ("Di mana stesen?" to ""), "ja" to ("駅はどこですか？" to "eki wa doko desu ka"),
            "ko" to ("역이 어디예요?" to "yeogi eodiyeyo"), "zh" to ("車站在哪裡？" to "chēzhàn zài nǎlǐ"), "en" to ("Where is the station?" to "")),

        p(4, "လစာ ဘယ်နေ့ ထုတ်ပေးမလဲ",
            "th" to ("เงินเดือนออกวันไหน" to "ngern duean ok wan nai"), "ms" to ("Bila gaji dibayar?" to ""), "ja" to ("給料日はいつですか？" to "kyūryōbi wa itsu desu ka"),
            "ko" to ("월급날이 언제예요?" to "wolgeumnari eonjeyeyo"), "zh" to ("什麼時候發薪水？" to "shénme shíhòu fā xīnshuǐ"), "en" to ("When is payday?" to "")),
        p(4, "လစာ မရသေးဘူး",
            "th" to ("ยังไม่ได้รับเงินเดือน" to "yang mai dai rap ngern duean"), "ms" to ("Saya belum terima gaji." to ""), "ja" to ("まだ給料をもらっていません。" to "mada kyūryō o moratte imasen"),
            "ko" to ("아직 월급을 못 받았어요." to "ajik wolgeubeul mot badasseoyo"), "zh" to ("我還沒有拿到薪水。" to "wǒ hái méiyǒu ná dào xīnshuǐ"), "en" to ("I haven't received my salary yet." to "")),
        p(4, "မနက်ဖြန် ခွင့်ယူလို့ ရမလား",
            "th" to ("พรุ่งนี้ขอลาหยุดได้ไหม" to "phrung nee kho la yut dai mai"), "ms" to ("Boleh saya cuti esok?" to ""), "ja" to ("明日休んでもいいですか？" to "ashita yasunde mo ii desu ka"),
            "ko" to ("내일 쉬어도 될까요?" to "naeil swieodo doelkkayo"), "zh" to ("明天可以請假嗎？" to "míngtiān kěyǐ qǐngjià ma"), "en" to ("Can I take a day off tomorrow?" to "")),
    )

    fun textFor(p: Phrase, c: Country): Pair<String, String> = p.text[c.lang] ?: p.text.getValue("en")

    val yangon: TimeZone = TimeZone.getTimeZone("Asia/Yangon")

    private fun period(hour: Int) = when (hour) {
        in 4..11 -> "မနက်"
        in 12..15 -> "နေ့လည်"
        in 16..18 -> "ညနေ"
        else -> "ည"
    }

    fun clock(tz: TimeZone, now: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(tz).apply { timeInMillis = now }
        val h = cal.get(Calendar.HOUR_OF_DAY)
        val h12 = if (h % 12 == 0) 12 else h % 12
        return "${period(h)} " + ClockText.myanmarDigits("%d:%02d".format(Locale.ENGLISH, h12, cal.get(Calendar.MINUTE)))
    }

    fun difference(now: Long = System.currentTimeMillis()): String {
        val diff = (TimeZone.getDefault().getOffset(now) - yangon.getOffset(now)) / 60_000
        if (diff == 0) return "မြန်မာနဲ့ အချိန်တူတယ်"
        val h = abs(diff) / 60
        val m = abs(diff) % 60
        val span = listOfNotNull(
            if (h > 0) "${ClockText.myanmarDigits(h.toString())} နာရီ" else null,
            if (m > 0) "${ClockText.myanmarDigits(m.toString())} မိနစ်" else null,
        ).joinToString(" ")
        return if (diff > 0) "ဒီမှာက မြန်မာထက် $span စောတယ်" else "ဒီမှာက မြန်မာထက် $span နောက်ကျတယ်"
    }

    private val fmt = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.ENGLISH))

    fun money(v: Double, myanmarDigits: Boolean = false): String {
        val s = fmt.format(v)
        return if (myanmarDigits) ClockText.myanmarDigits(s) else s
    }

    fun kyat(v: Double): String {
        val base = "${money(Math.round(v).toDouble())} ကျပ်"
        return if (v >= 100_000) "$base (သိန်း ${money(Math.round(v / 10_000) / 10.0)})" else base
    }

    fun toKyatLine(amount: Double, c: Country, rate: Double) = "${money(amount)} ${c.symbol} ≈ ${kyat(amount * rate)}"

    fun fromKyatLine(kyat: Double, c: Country, rate: Double) = "${money(kyat)} ကျပ် ≈ ${money(kyat / rate)} ${c.symbol}"
}
