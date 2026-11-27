package com.example.eduplatform

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.security.MessageDigest
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlin.random.Random

// ============================================================
//  MAVZU (rang, qorong'i rejim, alifbo)
// ============================================================

class Pal(val name: String, val accent: Color, val dark: Color)

val palettes = listOf(
    Pal("Binafsha", Color(0xFF6C47FF), Color(0xFF3F1FD1)),
    Pal("Ko'k", Color(0xFF2563EB), Color(0xFF1E3A8A)),
    Pal("Yashil", Color(0xFF059669), Color(0xFF065F46)),
    Pal("To'q sariq", Color(0xFFEA580C), Color(0xFF9A3412)),
    Pal("Pushti", Color(0xFFDB2777), Color(0xFF9D174D))
)

object Th {
    var idx by mutableIntStateOf(0)
    var dark by mutableStateOf(false)
    var neo by mutableStateOf(false)
}

private val Violet: Color get() = palettes[Th.idx].accent
private val VioletDark: Color get() = palettes[Th.idx].dark
private val Bg: Color get() = if (Th.dark) Color(0xFF12101C) else lerp(Color.White, Violet, 0.07f)
private val Surf: Color get() = if (Th.dark) Color(0xFF1F1C30) else Color.White
private val Ink: Color get() = if (Th.dark) Color(0xFFF1EFFF) else Color(0xFF1B1840)
private val Muted: Color get() = if (Th.dark) Color(0xFFA8A5C8) else Color(0xFF6B6890)
private val Green = Color(0xFF16A34A)
private val Red = Color(0xFFDC2626)
private val Amber = Color(0xFFF59E0B)
private val YouTubeRed = Color(0xFFE62117)
private val headerBrush: Brush get() = Brush.linearGradient(listOf(VioletDark, Violet))

// ============================================================
//  HOZIRGI LOTIN -> YANGI LOTIN ALIFBOSI (2026-yil qonuni)
//  o' -> Ö, g' -> Ğ, sh -> Ş, ch -> Ç   (28 ta harf + tutuq belgisi)
//  `...` ichidagi matn (ingliz so'zlari, formulalar) o'zgarmaydi
// ============================================================

private fun neoPart(src: String): String {
    var s = src.replace('ʻ', '\'').replace('ʼ', '\'').replace('‘', '\'').replace('’', '\'')
    s = s.replace("o'", "ö").replace("O'", "Ö").replace("g'", "ğ").replace("G'", "Ğ")
    s = s.replace("sh", "ş").replace("Sh", "Ş").replace("SH", "Ş")
        .replace("ch", "ç").replace("Ch", "Ç").replace("CH", "Ç")
    return s.replace('\'', 'ʼ') // qolgan apostrof: tutuq belgisi
}

private fun latPart(s: String): String =
    s.replace("o'", "o\u02BB").replace("O'", "O\u02BB")
        .replace("g'", "g\u02BB").replace("G'", "G\u02BB")
        .replace('\'', '\u02BC')

private fun convert(s: String, neo: Boolean): String =
    s.split('`').mapIndexed { i, p ->
        if (i % 2 == 1) p else if (neo) neoPart(p) else latPart(p)
    }.joinToString("")

@Composable
fun L(s: String): String = convert(s, Th.neo)

private fun matches(s: String, key: String, neo: Boolean): Boolean =
    s.contains(key, true) || convert(s, neo).contains(key, true)

private fun todayEpoch(): Long {
    val now = System.currentTimeMillis()
    return (now + java.util.TimeZone.getDefault().getOffset(now)) / 86_400_000L
}

// ============================================================
//  MA'LUMOTLAR
// ============================================================

data class Lesson(
    val title: String,
    val minutes: Int,
    val text: String,
    val videoQuery: String
)

data class Question(val text: String, val options: List<String>, val correct: Int)

data class Course(
    val id: Int,
    val title: String,
    val emoji: String,
    val color: Color,
    val desc: String,
    val lessons: List<Lesson>,
    val quiz: List<Question>
)

val courses = listOf(
    // ---------------------------------------------------- 1
    Course(
        id = 1, title = "Dasturlash", emoji = "💻", color = Color(0xFF6C47FF),
        desc = "Kotlin tilining asoslari va Android dasturlashga kirish.",
        lessons = listOf(
            Lesson("Kirish", 5, "Kotlin — JetBrains kompaniyasi yaratgan zamonaviy dasturlash tili. Google uni Android ilovalarini yozish uchun asosiy til sifatida tavsiya qiladi. Kotlin qisqa, xavfsiz va o'qishga qulay. Dastur `fun main()` funksiyasidan boshlanadi.", "kotlin kirish o'zbek tilida"),
            Lesson("O'zgaruvchilar", 8, "`val` — o'zgarmas, `var` — o'zgaruvchan qiymat uchun ishlatiladi. Masalan: `val name = \"Ali\"` va `var age = 20`. Qiymat turi ko'pincha avtomatik aniqlanadi. Asosiy turlar: `Int`, `Double`, `String`, `Boolean`.", "kotlin o'zgaruvchilar darsi"),
            Lesson("Funksiyalar", 10, "Funksiya `fun` kalit so'zi bilan e'lon qilinadi: `fun sum(a: Int, b: Int): Int { return a + b }`. Funksiyalar kodni qayta ishlatishga yordam beradi. Natija qaytarmaydigan funksiya `Unit` turida bo'ladi.", "kotlin funksiyalar darsi"),
            Lesson("Shart va sikllar", 12, "`if (age >= 18) println(\"Katta\")` — shart to'g'ri bo'lsa bajariladi. `for (i in 1..5) { println(i) }` 1 dan 5 gacha sonlarni chiqaradi. `while` sikli esa shart to'g'ri bo'lguncha takrorlanadi.", "kotlin if for while darsi"),
            Lesson("Ro'yxatlar", 9, "`val list = listOf(1, 2, 3)` — o'zgarmas ro'yxat. O'zgartiriladigani uchun `mutableListOf()` ishlatiladi. `list.size` uzunlikni, `list[0]` birinchi elementni beradi.", "kotlin list darsi"),
            Lesson("Null xavfsizlik", 8, "Kotlinda oddiy tur `null` bo'la olmaydi. Qiymat `null` bo'lishi mumkin bo'lsa, tur oxiriga `?` qo'yiladi: `var s: String? = null`. `s?.length` — xavfsiz chaqiruv. `s ?: \"nol\"` — Elvis operatori: `s` null bo'lsa, o'ng tomon olinadi.", "kotlin null safety darsi")
        ),
        quiz = listOf(
            Question("Kotlinda o'zgarmas o'zgaruvchi qaysi kalit so'z bilan e'lon qilinadi?", listOf("`var`", "`val`", "`let`", "`const`"), 1),
            Question("Kotlinda funksiya qaysi kalit so'z bilan e'lon qilinadi?", listOf("`func`", "`function`", "`fun`", "`def`"), 2),
            Question("Kotlin tilini qaysi kompaniya yaratgan?", listOf("Google", "JetBrains", "Microsoft", "Oracle"), 1),
            Question("`1..5` oralig'ida nechta son bor?", listOf("4", "5", "6", "3"), 1),
            Question("Jetpack Compose nima uchun ishlatiladi?", listOf("Interfeys yozish uchun", "Ma'lumotlar bazasi uchun", "Tarmoq uchun", "Rasm tahrirlash uchun"), 0),
            Question("`listOf(1, 2, 3).size` nechaga teng?", listOf("2", "3", "4", "1"), 1),
            Question("`String?` turi nimani anglatadi?", listOf("Qiymat `null` bo'lishi mumkin", "Faqat matn bo'lishi shart", "Xato tur", "Ro'yxat turi"), 0),
            Question("`?:` operatori qanday ataladi?", listOf("Elvis operatori", "Tenglik operatori", "Oraliq operatori", "Shart operatori"), 0)
        )
    ),
    // ---------------------------------------------------- 2
    Course(
        id = 2, title = "Matematika", emoji = "📐", color = Color(0xFF059669),
        desc = "Amallar, kasrlar, foizlar, tenglamalar, geometriya va darajalar.",
        lessons = listOf(
            Lesson("Butun sonlar", 6, "Butun sonlar manfiy sonlar, nol va musbat sonlardan iborat. Amallar tartibi: avval qavs, keyin ko'paytirish va bo'lish, so'ng qo'shish va ayirish. Masalan: 12 + 8 × 2 = 28.", "butun sonlar matematika darsi"),
            Lesson("Kasrlar", 8, "Kasr butunning bir qismini bildiradi. Maxraji bir xil kasrlar qo'shilganda suratlar qo'shiladi: 1/4 + 2/4 = 3/4. Maxrajlar har xil bo'lsa, avval umumiy maxrajga keltiriladi: 1/2 + 1/4 = 2/4 + 1/4 = 3/4.", "kasrlar matematika darsi"),
            Lesson("Foizlar", 7, "1 foiz — sonning yuzdan bir qismi. 200 ning 10 foizi: 200 × 10 / 100 = 20. 50 foiz — yarmi, 25 foiz — choragi.", "foizlar matematika darsi"),
            Lesson("Tenglamalar", 9, "Tenglamada noma'lum son topiladi. `x + 7 = 15` bo'lsa, `x = 15 − 7 = 8`. Tenglikning ikki tomoniga bir xil amal qo'llanadi. `3x = 12` bo'lsa, ikki tomonni 3 ga bo'lamiz: `x = 4`.", "tenglamalar matematika darsi"),
            Lesson("Yuza va perimetr", 8, "To'rtburchakning yuzi: uzunlik × kenglik. Perimetri: 2 × (uzunlik + kenglik). Masalan, tomonlari 5 va 3 bo'lgan to'rtburchak yuzi 15, perimetri 16. Kvadratning yuzi tomonining kvadratiga teng. Uchburchak yuzi: asos × balandlik / 2. Uchburchak burchaklari yig'indisi 180 gradus.", "yuza perimetr geometriya darsi"),
            Lesson("Darajalar", 7, "Daraja bir sonni o'ziga necha marta ko'paytirishni bildiradi. 2 ning 3-darajasi: 2 × 2 × 2 = 8. 5 ning kvadrati (2-darajasi): 5 × 5 = 25. Har qanday sonning nolinchi darajasi 1 ga teng.", "darajalar matematika darsi")
        ),
        quiz = listOf(
            Question("12 + 8 × 2 = ?", listOf("40", "28", "32", "24"), 1),
            Question("1/2 + 1/4 = ?", listOf("3/4", "2/6", "1/6", "2/4"), 0),
            Question("200 ning 15 foizi nechaga teng?", listOf("20", "30", "25", "15"), 1),
            Question("`x + 7 = 15` bo'lsa, `x` nechaga teng?", listOf("6", "7", "8", "9"), 2),
            Question("Qaysi son toq?", listOf("12", "18", "21", "30"), 2),
            Question("Tomoni 6 bo'lgan kvadratning yuzi nechaga teng?", listOf("12", "24", "36", "18"), 2),
            Question("`3x = 12` bo'lsa, `x` nechaga teng?", listOf("3", "4", "6", "9"), 1),
            Question("2 ning 3-darajasi nechaga teng?", listOf("6", "8", "9", "16"), 1),
            Question("Uchburchak burchaklari yig'indisi nechaga teng?", listOf("90°", "180°", "270°", "360°"), 1)
        )
    ),
    // ---------------------------------------------------- 3
    Course(
        id = 3, title = "Ingliz tili", emoji = "🌍", color = Color(0xFFEA580C),
        desc = "Salomlashish, o'zini tanishtirish, zamonlar va kundalik so'zlar.",
        lessons = listOf(
            Lesson("Salomlashish", 5, "`Hello` — salom, `Good morning` — xayrli tong, `Goodbye` — xayr. Tanishganda: `Nice to meet you` (tanishganimdan xursandman).", "english greetings for beginners"),
            Lesson("O'zim haqimda", 8, "`My name is Ali. I am 20 years old. I am a student.` O'zingiz haqingizda gapirishda `to be` fe'li (`am`, `is`, `are`) ishlatiladi: `I am`, `he is`, `we are`.", "english introduce yourself"),
            Lesson("Present Simple", 10, "Odatiy harakatlar uchun ishlatiladi: `I work`, `She works`. `he`, `she`, `it` bilan fe'lga `-s` qo'shiladi. Inkor shakli: `He does not work`.", "present simple english lesson"),
            Lesson("Present Continuous", 9, "Hozir davom etayotgan harakat uchun: `I am reading`, `She is playing`, `They are running`. Shakl: `to be` + fe'l + `-ing`.", "present continuous english lesson"),
            Lesson("Kundalik so'zlar", 6, "`Thank you` — rahmat, `Please` — iltimos, `Sorry` — kechirasiz, `Welcome` — xush kelibsiz, `Yes` — ha, `No` — yo'q.", "english daily words"),
            Lesson("Oila a'zolari", 6, "`mother` — ona, `father` — ota, `brother` — aka yoki uka, `sister` — opa yoki singil, `family` — oila.", "english family members"),
            Lesson("Sonlar va ranglar", 7, "Sonlar: `one` — 1, `two` — 2, `three` — 3, `ten` — 10. Ranglar: `red` — qizil, `blue` — ko'k, `green` — yashil, `white` — oq, `black` — qora.", "english numbers and colors")
        ),
        quiz = listOf(
            Question("\"Salom\" inglizcha qanday?", listOf("`Hello`", "`Bye`", "`Thanks`", "`Sorry`"), 0),
            Question("`I ___ a student.`", listOf("`am`", "`is`", "`are`", "`be`"), 0),
            Question("`She ___ to school every day.`", listOf("`go`", "`goes`", "`going`", "`gone`"), 1),
            Question("\"Rahmat\" inglizcha qanday?", listOf("`Please`", "`Sorry`", "`Thank you`", "`Welcome`"), 2),
            Question("`Apple` qanday ma'noni bildiradi?", listOf("Olma", "Nok", "Uzum", "Banan"), 0),
            Question("`blue` qaysi rang?", listOf("Qizil", "Ko'k", "Yashil", "Qora"), 1),
            Question("`He ___ reading now.`", listOf("`am`", "`is`", "`are`", "`be`"), 1),
            Question("`Mother` o'zbekcha qanday?", listOf("Ota", "Ona", "Opa", "Aka"), 1)
        )
    ),
    // ---------------------------------------------------- 4
    Course(
        id = 4, title = "Tarix va madaniyat", emoji = "🏛️", color = Color(0xFF9333EA),
        desc = "Buyuk allomalar va O'zbekiston tarixidan asosiy bilimlar.",
        lessons = listOf(
            Lesson("Amir Temur", 6, "Amir Temur 1336-yilda Kesh (hozirgi Shahrisabz) yaqinida tug'ilgan. U Movarounnahrda markazlashgan davlat qurib, poytaxtini Samarqandga qo'ygan. Temuriylar davri ilm-fan va me'morchilik rivoji bilan mashhur.", "amir temur hayoti"),
            Lesson("Mirzo Ulug'bek", 7, "Mirzo Ulug'bek — Amir Temurning nabirasi, buyuk astronom. U Samarqandda rasadxona qurdirgan va yulduzlar jadvalini tuzgan. Bu jadval asrlar davomida olimlar uchun muhim manba bo'lgan.", "mirzo ulug'bek rasadxona"),
            Lesson("Al-Xorazmiy", 7, "Muhammad al-Xorazmiy IX asrda yashagan buyuk olim. U algebra fanining asoschilaridan biri hisoblanadi. \"Algoritm\" so'zi uning ismidan kelib chiqqan.", "al xorazmiy hayoti"),
            Lesson("Ibn Sino", 7, "Abu Ali ibn Sino (980–1037) Buxoro yaqinida tug'ilgan buyuk tabib va faylasuf. Uning \"Tib qonunlari\" asari asrlar davomida tibbiyot darsligi bo'lib kelgan.", "ibn sino hayoti"),
            Lesson("Alisher Navoiy", 7, "Alisher Navoiy 1441-yilda Hirotda tug'ilgan buyuk shoir va mutafakkir. U eng mashhur asari — \"Xamsa\" (beshlik)ni yaratgan. Navoiy o'zbek tilini yuksak badiiy til darajasiga ko'targan.", "alisher navoiy hayoti"),
            Lesson("Bobur", 7, "Zahiriddin Muhammad Bobur 1483-yilda Andijonda tug'ilgan. U shoir, sarkarda va davlat arbobi bo'lgan. Hindistonda Boburiylar davlatiga asos solgan. Xotiralari \"Boburnoma\" nomi bilan mashhur.", "zahiriddin muhammad bobur hayoti"),
            Lesson("Mustaqillik", 6, "O'zbekiston 1991-yil 1-sentabrda mustaqilligini e'lon qildi. Har yili 1-sentabr — Mustaqillik kuni. Davlat tili — o'zbek tili, poytaxti — Toshkent.", "o'zbekiston mustaqilligi tarixi")
        ),
        quiz = listOf(
            Question("Amir Temur poytaxtini qaysi shaharga qo'ygan?", listOf("Buxoro", "Samarqand", "Xiva", "Toshkent"), 1),
            Question("Samarqandda rasadxonani kim qurdirgan?", listOf("Mirzo Ulug'bek", "Ibn Sino", "Al-Xorazmiy", "Navoiy"), 0),
            Question("\"Algoritm\" so'zi qaysi olim ismidan kelib chiqqan?", listOf("Ibn Sino", "Beruniy", "Al-Xorazmiy", "Farobiy"), 2),
            Question("Ibn Sinoning mashhur tibbiy asari qaysi?", listOf("Tib qonunlari", "Boburnoma", "Xamsa", "Hayot daftari"), 0),
            Question("Navoiyning mashhur asari qaysi?", listOf("Xamsa", "Boburnoma", "Tib qonunlari", "Qutadg'u bilig"), 0),
            Question("Bobur qaysi shaharda tug'ilgan?", listOf("Samarqand", "Andijon", "Xiva", "Qo'qon"), 1),
            Question("O'zbekiston mustaqilligi qaysi yili e'lon qilindi?", listOf("1989", "1990", "1991", "1992"), 2),
            Question("O'zbekiston poytaxti qaysi shahar?", listOf("Samarqand", "Toshkent", "Buxoro", "Namangan"), 1)
        )
    ),
    // ---------------------------------------------------- 5
    Course(
        id = 5, title = "Fizika", emoji = "⚡", color = Color(0xFF2563EB),
        desc = "Mexanika asoslari: tezlik, kuch, ish, quvvat, zichlik va bosim.",
        lessons = listOf(
            Lesson("Tezlik", 6, "Tezlik jism bosib o'tgan yo'lning vaqtga nisbatiga teng: `v = s / t`. Masalan, avtomobil 2 soatda 120 km yurgan bo'lsa, tezligi 60 km/soat. Tezlik birligi: `m/s` yoki km/soat.", "fizika tezlik darsi"),
            Lesson("Inersiya", 7, "Nyutonning birinchi qonuni: jismga boshqa jismlar ta'sir qilmasa yoki ta'sirlar muvozanatlashsa, jism tinch turadi yoki to'g'ri chiziqli tekis harakatlanadi. Bu hodisa inersiya deyiladi. Avtobus keskin tormoz bersa, yo'lovchilar oldinga og'adi.", "nyuton birinchi qonuni inersiya"),
            Lesson("Kuch va tezlanish", 8, "Nyutonning ikkinchi qonuni: `F = m × a`. Kuch birligi — nyuton (`N`). Massasi 5 kg jismga 2 `m/s²` tezlanish berish uchun `F = 5 × 2 = 10 N` kuch kerak.", "nyuton ikkinchi qonuni darsi"),
            Lesson("Ish va quvvat", 8, "Mexanik ish: `A = F × s`. Birligi — joul (`J`). Quvvat ishning bajarilish vaqtiga nisbati: `P = A / t`, birligi — vatt (`W`). 1 vatt = 1 joul / 1 sekund.", "mexanik ish va quvvat darsi"),
            Lesson("Zichlik va bosim", 9, "Zichlik: `ρ = m / V`. Suvning zichligi taxminan 1000 `kg/m³`. Bosim: `p = F / S`, birligi — paskal (`Pa`). Yuza kichik bo'lsa, bosim kattalashadi, shuning uchun pichoq o'tkir qilinadi.", "zichlik va bosim fizika darsi")
        ),
        quiz = listOf(
            Question("120 km yo'lni 2 soatda bosgan avtomobil tezligi nechaga teng?", listOf("40 km/soat", "60 km/soat", "80 km/soat", "240 km/soat"), 1),
            Question("Nyutonning ikkinchi qonuni formulasi qaysi?", listOf("`F = m × a`", "`F = m / a`", "`F = a / m`", "`F = m + a`"), 0),
            Question("Massasi 5 kg jismga 10 `m/s²` tezlanish berish uchun qancha kuch kerak?", listOf("`5 N`", "`15 N`", "`50 N`", "`2 N`"), 2),
            Question("Mexanik ish birligi qaysi?", listOf("Nyuton", "Joul", "Vatt", "Paskal"), 1),
            Question("Quvvat birligi qaysi?", listOf("Joul", "Paskal", "Vatt", "Nyuton"), 2),
            Question("Suvning zichligi taxminan qancha?", listOf("`100 kg/m³`", "`1000 kg/m³`", "`10 kg/m³`", "`10000 kg/m³`"), 1),
            Question("Bosim formulasi qaysi?", listOf("`p = F / S`", "`p = m × a`", "`p = A / t`", "`p = v × t`"), 0),
            Question("Avtobus keskin tormoz bersa, yo'lovchilar nega oldinga og'adi?", listOf("Inersiya tufayli", "Og'irlik tufayli", "Ishqalanish tufayli", "Bosim tufayli"), 0)
        )
    ),
    // ---------------------------------------------------- 6
    Course(
        id = 6, title = "Kimyo", emoji = "🧪", color = Color(0xFFDB2777),
        desc = "Atom, davriy jadval, suv, kislota va ishqor, kimyoviy reaksiyalar.",
        lessons = listOf(
            Lesson("Atom va molekula", 7, "Atom — moddaning kimyoviy bo'linmas eng kichik zarrasi. Atom yadrosida musbat zaryadli protonlar va zaryadsiz neytronlar bor, atrofida manfiy zaryadli elektronlar aylanadi. Atomlar birikib molekulalarni hosil qiladi.", "atom va molekula kimyo darsi"),
            Lesson("Davriy jadval", 8, "Elementlar davriy jadvalini 1869-yilda rus olimi D. I. Mendeleyev yaratgan. Eng yengil element — vodorod (`H`), kislorodning belgisi — `O`, uglerodniki — `C`.", "mendeleyev davriy jadval darsi"),
            Lesson("Suv va tuz", 7, "Suv molekulasi ikki vodorod va bitta kislorod atomidan iborat: `H2O`. Osh tuzining formulasi — `NaCl`. Karbonat angidrid gazining formulasi — `CO2`. O'simliklar uni fotosintezda ishlatadi.", "suv va tuz kimyo darsi"),
            Lesson("Kislota va ishqor", 8, "Eritmaning kislotali yoki ishqoriy ekanini `pH` ko'rsatadi. `pH = 7` — neytral (toza suv). 7 dan kichik bo'lsa kislotali (limon sharbati), 7 dan katta bo'lsa ishqoriy (sovun).", "kislota va ishqor ph darsi"),
            Lesson("Kimyoviy reaksiya", 8, "Kimyoviy reaksiyada bir moddalar boshqa moddalarga aylanadi: masalan, temirning zanglashi yoki olovning yonishi. Massaning saqlanish qonuni: reaksiyagacha va reaksiyadan keyin moddalar massasi o'zgarmaydi.", "kimyoviy reaksiya darsi")
        ),
        quiz = listOf(
            Question("Suvning kimyoviy formulasi qaysi?", listOf("`CO2`", "`H2O`", "`NaCl`", "`O2`"), 1),
            Question("Osh tuzining formulasi qaysi?", listOf("`NaCl`", "`H2O`", "`CO2`", "`HCl`"), 0),
            Question("Atomdagi manfiy zaryadli zarra qaysi?", listOf("Proton", "Neytron", "Elektron", "Yadro"), 2),
            Question("Davriy jadvalni 1869-yilda kim yaratgan?", listOf("Nyuton", "Mendeleyev", "Eynshteyn", "Beruniy"), 1),
            Question("Eng yengil element qaysi?", listOf("Kislorod", "Vodorod", "Uglerod", "Temir"), 1),
            Question("Toza suvning `pH` qiymati nechaga teng?", listOf("`1`", "`7`", "`10`", "`14`"), 1),
            Question("Karbonat angidrid gazining formulasi qaysi?", listOf("`CO2`", "`CO`", "`H2`", "`N2`"), 0)
        )
    ),
    // ---------------------------------------------------- 7
    Course(
        id = 7, title = "Geografiya", emoji = "🗺️", color = Color(0xFF0D9488),
        desc = "O'zbekiston: joylashuvi, daryolari, tog'lari, cho'llari va iqlimi.",
        lessons = listOf(
            Lesson("Joylashuvi", 6, "O'zbekiston Markaziy Osiyoda joylashgan. U Qozog'iston, Qirg'iziston, Tojikiston, Afg'oniston va Turkmaniston bilan chegaradosh. Mamlakat dengizga chiqish yo'liga ega emas, qo'shni davlatlarning ham dengizga chiqishi yo'q. Shu sababli O'zbekiston ikki karra dengizsiz davlat hisoblanadi.", "o'zbekiston geografik joylashuvi"),
            Lesson("Hududiy bo'linish", 6, "O'zbekiston 12 ta viloyat, Qoraqalpog'iston Respublikasi va Toshkent shahridan iborat. Poytaxt — Toshkent. Mamlakat maydoni taxminan 449 ming kvadrat kilometr.", "o'zbekiston viloyatlari"),
            Lesson("Daryolar", 7, "Eng yirik daryolar — Amudaryo va Sirdaryo. Ular Orol dengiziga quyilgan. Sug'orish uchun suv ko'p olinishi tufayli Orol dengizi keskin qurib qolgan va bu katta ekologik muammoga aylangan.", "amudaryo sirdaryo orol dengizi"),
            Lesson("Tog'lar va cho'llar", 7, "Mamlakatning katta qismi tekislik. Eng yirik cho'l — Qizilqum. Sharqda Tyanshan va Pomir-Oloy tog' tizmalarining tarmoqlari bor. Eng baland cho'qqi — Xazrat Sulton (taxminan 4643 metr), Hisor tizmasida joylashgan.", "o'zbekiston tog'lari va cho'llari"),
            Lesson("Iqlim", 6, "Iqlim keskin kontinental: yozi issiq va quruq, qishi nisbatan sovuq. Yog'ingarchilik asosan qish va bahorda bo'ladi. Shu sababli dehqonchilik asosan sug'orishga tayanadi. Paxta va bug'doy muhim ekinlardir.", "o'zbekiston iqlimi")
        ),
        quiz = listOf(
            Question("O'zbekistonda nechta viloyat bor?", listOf("10", "12", "14", "16"), 1),
            Question("O'zbekistondagi eng yirik cho'l qaysi?", listOf("Qoraqum", "Qizilqum", "Sahro", "Gobi"), 1),
            Question("Qaysi daryolar Orol dengiziga quyilgan?", listOf("Amudaryo va Sirdaryo", "Zarafshon va Chirchiq", "Volga va Ural", "Irtish va Ob"), 0),
            Question("O'zbekistonning eng baland cho'qqisi qaysi?", listOf("Xazrat Sulton", "Everest", "Belukha", "Elbrus"), 0),
            Question("O'zbekiston iqlimi qanday?", listOf("Keskin kontinental", "Dengiz iqlimi", "Tropik", "Qutb iqlimi"), 0),
            Question("Qaysi davlat O'zbekiston bilan chegaradosh?", listOf("Rossiya", "Turkmaniston", "Xitoy", "Eron"), 1),
            Question("Orol dengizi nega qurib borgan?", listOf("Sug'orishga ko'p suv olingani uchun", "Zilzila tufayli", "Yomg'ir kam bo'lgani uchun faqat", "Dengiz oqimi tufayli"), 0)
        )
    ),
    // ---------------------------------------------------- 8
    Course(
        id = 8, title = "Ona tili", emoji = "📖", color = Color(0xFFCA8A04),
        desc = "Tovushlar, so'z turkumlari, gap bo'laklari va tinish belgilari.",
        lessons = listOf(
            Lesson("Tovush va harflar", 6, "Tovush — talaffuz qilinadigan, harf esa yoziladigan belgi. O'zbek tilida 6 ta unli tovush bor: a, e, i, o, u, o'. Qolgan tovushlar undosh tovushlardir.", "o'zbek tili unli va undosh tovushlar"),
            Lesson("So'z turkumlari", 8, "So'zlar ma'nosi va vazifasiga ko'ra turkumlarga bo'linadi: ot (kim? nima?), sifat (qanday?), son (nechta?), olmosh (men, sen, u), fe'l (nima qildi?). Masalan: kitob — ot, chiroyli — sifat, uch — son, men — olmosh, o'qimoq — fe'l.", "o'zbek tili so'z turkumlari"),
            Lesson("Ot", 7, "Ot shaxs, narsa yoki hodisa nomini bildiradi: o'quvchi, kitob, yomg'ir. Atoqli otlar bosh harf bilan yoziladi: Toshkent, Aziz. Turdosh otlar kichik harf bilan yoziladi: shahar, bola. Otlar birlik va ko'plikda keladi: kitob — kitoblar.", "o'zbek tili ot so'z turkumi"),
            Lesson("Gap bo'laklari", 8, "Ega — kim? nima? so'rog'iga javob bo'ladi. Kesim ega bajargan ish-harakatni bildiradi. Masalan: \"Bola kitob o'qidi.\" Bu gapda ega — bola, kesim — o'qidi, to'ldiruvchi — kitob.", "o'zbek tili gap bo'laklari ega kesim"),
            Lesson("Tinish belgilari", 6, "Darak gap oxiriga nuqta, so'roq gap oxiriga so'roq belgisi, his-hayajonli gap oxiriga undov belgisi qo'yiladi. Uyushiq bo'laklar orasiga vergul qo'yiladi.", "o'zbek tili tinish belgilari")
        ),
        quiz = listOf(
            Question("O'zbek tilida nechta unli tovush bor?", listOf("4", "5", "6", "8"), 2),
            Question("\"Kitob\" qaysi so'z turkumiga kiradi?", listOf("Ot", "Sifat", "Fe'l", "Son"), 0),
            Question("Narsaning belgisini bildiruvchi so'z turkumi qaysi?", listOf("Ot", "Sifat", "Olmosh", "Fe'l"), 1),
            Question("\"Bola kitob o'qidi.\" gapida ega qaysi?", listOf("Kitob", "O'qidi", "Bola", "Gap egasiz"), 2),
            Question("Darak gap oxiriga qaysi belgi qo'yiladi?", listOf("Nuqta", "So'roq belgisi", "Undov belgisi", "Ikki nuqta"), 0),
            Question("\"Yugurmoq\" qaysi so'z turkumi?", listOf("Ot", "Sifat", "Fe'l", "Son"), 2),
            Question("Qaysi so'z atoqli ot?", listOf("shahar", "Toshkent", "kitob", "bola"), 1)
        )
    )
)

fun courseOrNull(id: Int): Course? = courses.firstOrNull { it.id == id }

val tips = listOf(
    "Har kuni 15 daqiqa o'qish — haftada bir soatdan ko'p.",
    "Yangi mavzuni o'qigach, o'z so'zlaringiz bilan qayta aytib bering.",
    "Testni shoshmasdan, har bir variantni o'qib yeching.",
    "Xatolar — o'rganishning eng yaxshi usuli.",
    "Uyqu va dam olish ham o'qishning bir qismi.",
    "Dars matnini o'qigach, YouTube videosini ham ko'ring: ikki usul yaxshi eslab qolinadi.",
    "Qiyin darslarni saqlab qo'ying va keyinroq qaytib o'qing."
)

// ============================================================
//  SAQLASH (SharedPreferences)
// ============================================================

class Store(ctx: Context) {
    private val sp = ctx.getSharedPreferences("edu_store", Context.MODE_PRIVATE)

    var theme: Int
        get() = sp.getInt("theme", 0)
        set(v) { sp.edit().putInt("theme", v).apply() }
    var dark: Boolean
        get() = sp.getBoolean("dark", false)
        set(v) { sp.edit().putBoolean("dark", v).apply() }
    var neo: Boolean
        get() = sp.getBoolean("neo", false)
        set(v) { sp.edit().putBoolean("neo", v).apply() }

    fun currentUser(): String? = sp.getString("current", null)?.takeIf { sp.contains("hash_$it") }
    fun nameOf(login: String): String = sp.getString("name_$login", login) ?: login
    fun setName(user: String, name: String) { sp.edit().putString("name_$user", name.trim()).apply() }

    // ---- parol xeshlash ----
    private fun legacyHash(pass: String, salt: String): String =
        MessageDigest.getInstance("SHA-256").digest((salt + pass).toByteArray())
            .joinToString("") { "%02x".format(it) }

    private fun pbkdf2(pass: String, salt: String): String {
        val spec = PBEKeySpec(pass.toCharArray(), salt.toByteArray(), 60000, 256)
        for (alg in listOf("PBKDF2WithHmacSHA256", "PBKDF2WithHmacSHA1")) {
            try {
                return SecretKeyFactory.getInstance(alg).generateSecret(spec).encoded
                    .joinToString("") { "%02x".format(it) }
            } catch (e: Exception) {
                // keyingi algoritmni sinaymiz
            }
        }
        return legacyHash(pass, salt)
    }

    private fun setPassword(key: String, pass: String) {
        val salt = UUID.randomUUID().toString()
        sp.edit()
            .putString("salt_$key", salt)
            .putString("hash_$key", pbkdf2(pass, salt))
            .putString("hv_$key", "2")
            .apply()
    }

    private fun verify(key: String, pass: String): Boolean {
        val salt = sp.getString("salt_$key", null) ?: return false
        val saved = sp.getString("hash_$key", null) ?: return false
        if (sp.getString("hv_$key", null) == "2") return pbkdf2(pass, salt) == saved
        // eski (SHA-256) akkaunt: to'g'ri bo'lsa yangi xeshga o'tkazamiz
        if (legacyHash(pass, salt) == saved) {
            setPassword(key, pass)
            return true
        }
        return false
    }

    // ---- login kaliti ----
    private fun normalize(login: String): String {
        val t = login.trim().lowercase()
        if ('@' in t) return t
        val d = t.filter { it.isDigit() }
        return if (d.length == 9) "998$d" else d
    }

    private fun findKey(login: String): String {
        val k = normalize(login)
        if ('@' in k) return k
        return listOf(k, "+$k").firstOrNull { sp.contains("hash_$it") } ?: k
    }

    fun register(name: String, login: String, pass: String): String? {
        if (name.isBlank()) return "Ismingizni kiriting"
        if (login.isBlank()) return "Email yoki telefon raqamingizni kiriting"
        val key = normalize(login)
        val valid = if ('@' in key) Patterns.EMAIL_ADDRESS.matcher(key).matches() else key.length in 10..15
        if (!valid) return "Email yoki telefon raqami noto'g'ri"
        if (pass.length < 6) return "Parol kamida 6 ta belgidan iborat bo'lsin"
        if (sp.contains("hash_${findKey(login)}")) return "Bu email yoki telefon band. Kirishni sinab ko'ring"
        sp.edit().putString("name_$key", name.trim()).putString("current", key).apply()
        setPassword(key, pass)
        return null
    }

    fun login(login: String, pass: String): String? {
        if (login.isBlank() || pass.isBlank()) return "Email yoki telefon va parolni kiriting"
        val key = findKey(login)
        if (!verify(key, pass)) return "Email/telefon yoki parol noto'g'ri"
        sp.edit().putString("current", key).apply()
        return null
    }

    fun changePassword(user: String, old: String, new: String): String? {
        if (!verify(user, old)) return "Joriy parol noto'g'ri"
        if (new.length < 6) return "Yangi parol kamida 6 ta belgidan iborat bo'lsin"
        setPassword(user, new)
        return null
    }

    fun logout() { sp.edit().remove("current").apply() }

    // ---- progress ----
    fun doneSet(user: String): Set<String> =
        (sp.getStringSet("done_$user", emptySet()) ?: emptySet()).toSet()

    fun markDone(user: String, key: String) {
        val n = doneSet(user).toMutableSet()
        n.add(key)
        sp.edit().putStringSet("done_$user", n).apply()
    }

    fun favs(user: String): Set<String> =
        (sp.getStringSet("fav_$user", emptySet()) ?: emptySet()).toSet()

    fun toggleFav(user: String, key: String) {
        val n = favs(user).toMutableSet()
        if (!n.add(key)) n.remove(key)
        sp.edit().putStringSet("fav_$user", n).apply()
    }

    fun days(user: String): Set<Long> =
        (sp.getStringSet("days_$user", emptySet()) ?: emptySet()).mapNotNull { it.toLongOrNull() }.toSet()

    fun addToday(user: String) {
        val n = (sp.getStringSet("days_$user", emptySet()) ?: emptySet()).toMutableSet()
        n.add(todayEpoch().toString())
        sp.edit().putStringSet("days_$user", n).apply()
    }

    fun lastCourse(user: String): Int = sp.getInt("last_$user", 0)
    fun setLastCourse(user: String, id: Int) { sp.edit().putInt("last_$user", id).apply() }

    fun note(user: String, cid: Int, idx: Int): String = sp.getString("note|$user|$cid|$idx", "") ?: ""
    fun saveNote(user: String, cid: Int, idx: Int, text: String) {
        val e = sp.edit()
        if (text.isBlank()) e.remove("note|$user|$cid|$idx") else e.putString("note|$user|$cid|$idx", text)
        e.apply()
    }

    fun score(user: String, courseId: Int): Pair<Int, Int>? {
        val parts = sp.getString("score_${user}_$courseId", null)?.split(",") ?: return null
        if (parts.size != 2) return null
        val c = parts[0].toIntOrNull() ?: return null
        val t = parts[1].toIntOrNull() ?: return null
        if (t == 0) return null
        return Pair(c, t)
    }

    fun saveScore(user: String, courseId: Int, correct: Int, total: Int) {
        val old = score(user, courseId)
        if (old == null || correct * 100 / total >= old.first * 100 / old.second) {
            sp.edit().putString("score_${user}_$courseId", "$correct,$total").apply()
        }
    }

    fun resetProgress(user: String) {
        val e = sp.edit()
        e.remove("done_$user").remove("days_$user").remove("fav_$user").remove("last_$user")
        courses.forEach { c ->
            e.remove("score_${user}_${c.id}")
            c.lessons.indices.forEach { i -> e.remove("note|$user|${c.id}|$i") }
        }
        e.apply()
    }

    fun deleteAccount(user: String) {
        resetProgress(user)
        sp.edit()
            .remove("name_$user").remove("salt_$user").remove("hash_$user").remove("hv_$user")
            .remove("current")
            .apply()
    }
}

data class Badge(val emoji: String, val title: String, val desc: String, val got: Boolean)

class AppState(private val store: Store) {
    var user by mutableStateOf(store.currentUser())
    var userName by mutableStateOf("")
    var done by mutableStateOf(setOf<String>())
    var favs by mutableStateOf(setOf<String>())
    var days by mutableStateOf(setOf<Long>())
    var lastCourse by mutableIntStateOf(0)
    val scores = mutableStateMapOf<Int, Pair<Int, Int>>()

    init { reload() }

    private fun reload() {
        val u = user
        scores.clear()
        if (u == null) {
            userName = ""; done = emptySet(); favs = emptySet(); days = emptySet(); lastCourse = 0
        } else {
            userName = store.nameOf(u)
            done = store.doneSet(u)
            favs = store.favs(u)
            days = store.days(u)
            lastCourse = store.lastCourse(u)
            courses.forEach { c -> store.score(u, c.id)?.let { scores[c.id] = it } }
        }
    }

    fun register(name: String, login: String, pass: String): String? {
        val err = store.register(name, login, pass)
        if (err == null) { user = store.currentUser(); reload() }
        return err
    }

    fun login(login: String, pass: String): String? {
        val err = store.login(login, pass)
        if (err == null) { user = store.currentUser(); reload() }
        return err
    }

    fun logout() { store.logout(); user = null; reload() }

    fun rename(name: String): String? {
        val u = user ?: return null
        if (name.isBlank()) return "Ismingizni kiriting"
        store.setName(u, name)
        userName = store.nameOf(u)
        return null
    }

    fun changePassword(old: String, new: String): String? {
        val u = user ?: return null
        return store.changePassword(u, old, new)
    }

    fun resetProgress() { user?.let { store.resetProgress(it); reload() } }
    fun deleteAccount() { user?.let { store.deleteAccount(it); user = null; reload() } }

    fun setNeo(v: Boolean) { Th.neo = v; store.neo = v }
    fun setTheme(i: Int) { Th.idx = i; store.theme = i }
    fun setDark(v: Boolean) { Th.dark = v; store.dark = v }

    fun finishLesson(courseId: Int, idx: Int) {
        val u = user ?: return
        store.markDone(u, "$courseId:$idx")
        store.addToday(u)
        store.setLastCourse(u, courseId)
        done = store.doneSet(u)
        days = store.days(u)
        lastCourse = courseId
    }

    fun saveScore(courseId: Int, correct: Int, total: Int) {
        val u = user ?: return
        store.saveScore(u, courseId, correct, total)
        store.addToday(u)
        days = store.days(u)
        store.score(u, courseId)?.let { scores[courseId] = it }
    }

    fun isFav(cid: Int, idx: Int): Boolean = "$cid:$idx" in favs
    fun toggleFav(cid: Int, idx: Int) {
        val u = user ?: return
        store.toggleFav(u, "$cid:$idx")
        favs = store.favs(u)
    }

    fun note(cid: Int, idx: Int): String = user?.let { store.note(it, cid, idx) } ?: ""
    fun saveNote(cid: Int, idx: Int, text: String) { user?.let { store.saveNote(it, cid, idx, text) } }

    fun doneIn(c: Course): Int = c.lessons.indices.count { "${c.id}:$it" in done }
    fun unlocked(c: Course, idx: Int): Boolean = idx == 0 || "${c.id}:${idx - 1}" in done
    fun allDone(c: Course): Boolean = doneIn(c) == c.lessons.size
    fun passed(c: Course): Boolean = scores[c.id]?.let { it.first * 100 / it.second >= 60 } == true
    fun courseComplete(c: Course): Boolean = allDone(c) && passed(c)

    fun averagePercent(): Int =
        if (scores.isEmpty()) 0 else scores.values.map { it.first * 100 / it.second }.average().toInt()

    fun xp(): Int = done.size * 10 + scores.values.sumOf { it.first * 5 }
    fun level(): Int = xp() / 100 + 1
    fun xpInLevel(): Int = xp() % 100

    fun streak(): Int {
        val t = todayEpoch()
        var d = if (t in days) t else t - 1
        var n = 0
        while (d in days) { n++; d-- }
        return n
    }

    fun nextLesson(): Pair<Course, Int>? =
        courses.sortedByDescending { it.id == lastCourse }.firstNotNullOfOrNull { c ->
            c.lessons.indices.firstOrNull { "${c.id}:$it" !in done }?.let { Pair(c, it) }
        }

    fun badges(): List<Badge> = listOf(
        Badge("🌱", "Birinchi qadam", "Birinchi darsni tugating", done.isNotEmpty()),
        Badge("🔥", "Shijoatli", "5 ta darsni tugating", done.size >= 5),
        Badge("📝", "Test ustasi", "Birinchi testni topshiring", scores.isNotEmpty()),
        Badge("🏆", "Mukammal", "Testdan 100% natija oling", scores.values.any { it.first == it.second }),
        Badge("📅", "Muntazam", "Ketma-ket 3 kun o'qing", streak() >= 3),
        Badge("🎯", "Kurs egasi", "Bitta kursni to'liq tugating", courses.any { courseComplete(it) }),
        Badge("🎓", "Bitiruvchi", "Barcha kurs darslarini tugating", courses.all { allDone(it) })
    )
}

// ============================================================
//  ACTIVITY
// ============================================================

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Store(applicationContext)
        Th.idx = store.theme.coerceIn(0, palettes.lastIndex)
        Th.dark = store.dark
        Th.neo = store.neo
        val state = AppState(store)
        setContent {
            val dark = Th.dark
            // Tizim panellari qorong'i rejimga mos o'zgaradi
            DisposableEffect(dark) {
                this@MainActivity.enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                    navigationBarStyle = if (dark)
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    else
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                )
                onDispose { }
            }
            MaterialTheme(
                colorScheme = if (dark)
                    darkColorScheme(primary = Violet, background = Bg, surface = Surf)
                else
                    lightColorScheme(primary = Violet, background = Bg, surface = Surf)
            ) {
                App(state)
            }
        }
    }
}

sealed interface Route {
    data object Main : Route
    data class CourseR(val cid: Int) : Route
    data class LessonR(val cid: Int, val idx: Int) : Route
    data class QuizR(val cid: Int) : Route

    fun encode(): String = when (this) {
        Main -> "main"
        is CourseR -> "course:$cid"
        is LessonR -> "lesson:$cid:$idx"
        is QuizR -> "quiz:$cid"
    }
}

fun decodeRoute(s: String): Route {
    val p = s.split(":")
    return try {
        when (p[0]) {
            "course" -> Route.CourseR(p[1].toInt())
            "lesson" -> Route.LessonR(p[1].toInt(), p[2].toInt())
            "quiz" -> Route.QuizR(p[1].toInt())
            else -> Route.Main
        }
    } catch (e: Exception) {
        Route.Main
    }
}

@Composable
fun App(state: AppState) {
    if (state.user == null) AuthScreen(state) else Authed(state)
}

@Composable
fun Authed(state: AppState) {
    // rememberSaveable: ekran burilganda ham joy saqlanadi
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var routeKey by rememberSaveable { mutableStateOf("main") }
    val route = decodeRoute(routeKey)
    val go: (Route) -> Unit = { routeKey = it.encode() }

    BackHandler(enabled = route != Route.Main) {
        go(
            when (route) {
                is Route.LessonR -> Route.CourseR(route.cid)
                is Route.QuizR -> Route.CourseR(route.cid)
                else -> Route.Main
            }
        )
    }

    when (route) {
        Route.Main -> MainShell(state, tab, { tab = it }, go)
        is Route.CourseR -> {
            val c = courseOrNull(route.cid)
            if (c == null) go(Route.Main) else CourseScreen(state, c, { go(Route.Main) }, go)
        }
        is Route.LessonR -> {
            val c = courseOrNull(route.cid)
            if (c == null || route.idx !in c.lessons.indices) go(Route.Main)
            else LessonScreen(state, c, route.idx, { go(Route.CourseR(c.id)) }, go)
        }
        is Route.QuizR -> {
            val c = courseOrNull(route.cid)
            if (c == null) go(Route.Main) else QuizScreen(state, c) { go(Route.CourseR(c.id)) }
        }
    }
}

// ============================================================
//  UMUMIY KOMPONENTLAR
// ============================================================

private fun Modifier.cardStyle(onClick: (() -> Unit)? = null): Modifier {
    val shape = RoundedCornerShape(20.dp)
    var m = this
        .shadow(3.dp, shape, clip = false, ambientColor = Violet.copy(alpha = 0.2f), spotColor = Violet.copy(alpha = 0.2f))
        .clip(shape)
        .background(Surf)
    if (onClick != null) m = m.clickable(onClick = onClick)
    return m
}

@Composable
fun GradientHeader(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(headerBrush, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .statusBarsPadding()
            .padding(20.dp),
        content = content
    )
}

@Composable
fun TopBar(title: String, onBack: () -> Unit, action: (@Composable RowScope.() -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(headerBrush)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = L("Orqaga"), tint = Color.White)
        }
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f))
        action?.invoke(this)
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

@Composable
fun Bar(fraction: Float, color: Color = Violet, modifier: Modifier = Modifier) {
    val a by animateFloatAsState(fraction.coerceIn(0f, 1f), label = "bar")
    Box(
        modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.15f))
    ) {
        Box(
            Modifier
                .fillMaxWidth(a)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
fun StatChip(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(12.dp)
    ) {
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 1)
    }
}

@Composable
fun EmojiBox(emoji: String, color: Color, size: Int = 52) {
    Box(
        Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) { Text(emoji, fontSize = (size / 2).sp) }
}

@Composable
fun Chip(text: String, on: Boolean, onClick: () -> Unit) {
    Text(
        text,
        color = if (on) Color.White else Violet,
        fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (on) Violet else Violet.copy(alpha = 0.10f))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
fun CourseCard(state: AppState, c: Course, onClick: () -> Unit) {
    val d = state.doneIn(c)
    val complete = state.courseComplete(c)
    Column(Modifier.fillMaxWidth().cardStyle(onClick).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiBox(c.emoji, c.color)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(L(c.title), color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(L("${c.lessons.size} ta dars"), color = Muted, fontSize = 13.sp)
            }
            if (complete) Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Green)
            else Text("${d * 100 / c.lessons.size}%", color = c.color, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Bar(d.toFloat() / c.lessons.size, c.color)
    }
}

@Composable
fun AlphaToggle(state: AppState, onHeader: Boolean = false) {
    val sel = if (onHeader) Color.White else Violet
    val selText = if (onHeader) Violet else Color.White
    val idle = if (onHeader) Color.White.copy(alpha = 0.18f) else Violet.copy(alpha = 0.10f)
    val idleText = if (onHeader) Color.White else Violet
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(false to "Hozirgi", true to "Yangi").forEach { (c, label) ->
            val on = Th.neo == c
            Text(
                label,
                color = if (on) selText else idleText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (on) sel else idle)
                    .clickable { state.setNeo(c) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Violet, focusedLabelColor = Violet, cursorColor = Violet,
    focusedTextColor = Ink, unfocusedTextColor = Ink,
    unfocusedLabelColor = Muted, unfocusedBorderColor = Muted.copy(alpha = 0.5f)
)

@Composable
fun InputDialog(
    title: String,
    labels: List<String>,
    secret: List<Boolean>,
    initial: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (List<String>) -> String?
) {
    val values = remember { mutableStateListOf<String>().apply { addAll(initial) } }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surf,
        title = { Text(L(title), color = Ink, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                labels.forEachIndexed { i, lab ->
                    OutlinedTextField(
                        value = values[i],
                        onValueChange = { values[i] = it; error = null },
                        label = { Text(L(lab)) },
                        singleLine = true,
                        visualTransformation = if (secret[i]) PasswordVisualTransformation() else VisualTransformation.None,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                }
                error?.let { Text(L(it), color = Red, fontSize = 14.sp, modifier = Modifier.padding(top = 10.dp)) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = onConfirm(values.toList())
                if (e == null) onDismiss() else error = e
            }) { Text(L("Saqlash"), color = Violet, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(L("Bekor qilish"), color = Muted) } }
    )
}

@Composable
fun ConfirmDialog(title: String, text: String, confirmLabel: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surf,
        title = { Text(L(title), color = Ink, fontWeight = FontWeight.Bold) },
        text = { Text(L(text), color = Muted) },
        confirmButton = {
            TextButton(onClick = { onConfirm(); onDismiss() }) { Text(L(confirmLabel), color = Red, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(L("Bekor qilish"), color = Muted) } }
    )
}

@Composable
fun WeekRow(state: AppState) {
    val t = todayEpoch()
    val names = listOf("Du", "Se", "Ch", "Pa", "Ju", "Sh", "Ya")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        for (off in 6 downTo 0) {
            val d = t - off
            val on = d in state.days
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(36.dp).clip(CircleShape)
                        .background(if (on) Violet else Violet.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) { if (on) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                Spacer(Modifier.height(4.dp))
                Text(L(names[((d + 3) % 7).toInt()]), color = Muted, fontSize = 11.sp)
            }
        }
    }
}

// ============================================================
//  KIRISH / RO'YXATDAN O'TISH
// ============================================================

@Composable
fun AuthScreen(state: AppState) {
    var register by rememberSaveable { mutableStateOf(true) }
    var name by rememberSaveable { mutableStateOf("") }
    var login by rememberSaveable { mutableStateOf("") }
    var pass by rememberSaveable { mutableStateOf("") }
    var showPass by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        GradientHeader {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { AlphaToggle(state, true) }
            Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(72.dp).clip(RoundedCornerShape(22.dp)).background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) { Text("🎓", fontSize = 38.sp) }
                Spacer(Modifier.height(12.dp))
                Text("EduPlatform", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(L("Bilim — bir joyda"), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
            }
        }

        Column(Modifier.padding(20.dp)) {
            Text(
                L(if (register) "Ro'yxatdan o'tish" else "Tizimga kirish"),
                color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))

            if (register) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it; error = null },
                    label = { Text(L("Ism")) }, singleLine = true,
                    shape = RoundedCornerShape(14.dp), colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
            }
            OutlinedTextField(
                value = login, onValueChange = { login = it; error = null },
                label = { Text(L("Email yoki telefon")) }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(14.dp), colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = pass, onValueChange = { pass = it; error = null },
                label = { Text(L("Parol")) }, singleLine = true,
                visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    Text(
                        L(if (showPass) "Yashirish" else "Ko'rsatish"),
                        color = Violet, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { showPass = !showPass }.padding(12.dp)
                    )
                },
                shape = RoundedCornerShape(14.dp), colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            error?.let {
                Spacer(Modifier.height(10.dp))
                Text(L(it), color = Red, fontSize = 14.sp)
            }

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    error = if (register) state.register(name, login, pass) else state.login(login, pass)
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Violet)
            ) { Text(L(if (register) "Ro'yxatdan o'tish" else "Kirish"), fontSize = 16.sp, color = Color.White) }

            Spacer(Modifier.height(14.dp))
            Text(
                L(if (register) "Hisobingiz bormi? Kirish" else "Hisobingiz yo'qmi? Ro'yxatdan o'tish"),
                color = Violet, fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { register = !register; error = null }
                    .padding(8.dp)
            )
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

// ============================================================
//  ASOSIY OYNA (pastki menyu)
// ============================================================

@Composable
fun MainShell(state: AppState, tab: Int, onTab: (Int) -> Unit, go: (Route) -> Unit) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = Color.White,
        selectedTextColor = Violet,
        indicatorColor = Violet,
        unselectedIconColor = Muted,
        unselectedTextColor = Muted
    )
    Scaffold(
        containerColor = Bg,
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        bottomBar = {
            NavigationBar(containerColor = Surf) {
                NavigationBarItem(
                    selected = tab == 0, onClick = { onTab(0) }, colors = itemColors,
                    icon = { Icon(Icons.Filled.Home, contentDescription = L("Bosh sahifa")) },
                    label = { Text(L("Bosh"), maxLines = 1) }
                )
                NavigationBarItem(
                    selected = tab == 1, onClick = { onTab(1) }, colors = itemColors,
                    icon = { Icon(Icons.Filled.Menu, contentDescription = L("Kurslar")) },
                    label = { Text(L("Kurslar"), maxLines = 1) }
                )
                NavigationBarItem(
                    selected = tab == 2, onClick = { onTab(2) }, colors = itemColors,
                    icon = { Icon(Icons.Filled.Favorite, contentDescription = L("Saqlangan")) },
                    label = { Text(L("Saqlangan"), maxLines = 1) }
                )
                NavigationBarItem(
                    selected = tab == 3, onClick = { onTab(3) }, colors = itemColors,
                    icon = { Icon(Icons.Filled.Person, contentDescription = L("Profil")) },
                    label = { Text(L("Profil"), maxLines = 1) }
                )
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> HomeTab(state, go, onTab)
                1 -> CoursesTab(state, go)
                2 -> SavedTab(state, go)
                else -> ProfileTab(state)
            }
        }
    }
}

@Composable
fun HomeTab(state: AppState, go: (Route) -> Unit, onTab: (Int) -> Unit) {
    val totalLessons = courses.sumOf { it.lessons.size }
    val next = state.nextLesson()
    val tip = tips[(todayEpoch() % tips.size).toInt()]
    val activeToday = todayEpoch() in state.days

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GradientHeader {
                Text(L("Salom,"), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                Text(state.userName, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatChip("🔥 ${state.streak()}", L("Kun ketma-ket"), Modifier.weight(1f))
                    StatChip("${state.done.size}/$totalLessons", L("Darslar"), Modifier.weight(1f))
                    StatChip("${state.averagePercent()}%", L("O'rtacha ball"), Modifier.weight(1f))
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(L("${state.level()}-daraja"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text("${state.xpInLevel()}/100 XP", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                }
                Spacer(Modifier.height(6.dp))
                Bar(state.xpInLevel() / 100f, Color.White)
            }
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text(L("Davom eting"), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                if (next != null) {
                    val (c, idx) = next
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(headerBrush)
                            .clickable { go(Route.LessonR(c.id, idx)) }
                            .padding(18.dp)
                    ) {
                        Text(L(c.title), color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                        Text(L("${idx + 1}-dars: ${c.lessons[idx].title}"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Bar(state.doneIn(c).toFloat() / c.lessons.size, Color.White)
                    }
                } else {
                    Column(Modifier.fillMaxWidth().cardStyle().padding(18.dp)) {
                        Text(L("Barcha darslar tugallandi"), color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text(L("Testlarni topshirib natijangizni oshiring."), color = Muted, fontSize = 14.sp)
                    }
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth().cardStyle().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(L("Haftalik faollik"), color = Ink, fontWeight = FontWeight.SemiBold)
                        Text(
                            L(if (activeToday) "Bugungi maqsad bajarildi" else "Bugun kamida 1 ta dars tugating"),
                            color = if (activeToday) Green else Muted, fontSize = 13.sp
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                WeekRow(state)
            }
        }
        item {
            Row(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().cardStyle().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmojiBox("💡", Amber, 44)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(L("Kun maslahati"), color = Ink, fontWeight = FontWeight.SemiBold)
                    Text(L(tip), color = Muted, fontSize = 13.sp)
                }
            }
        }
        item {
            Row(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(L("Kurslar"), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    L("Barchasi"), color = Violet, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onTab(1) }.padding(6.dp)
                )
            }
        }
        items(courses.take(4)) { c ->
            Box(Modifier.padding(horizontal = 20.dp)) {
                CourseCard(state, c) { go(Route.CourseR(c.id)) }
            }
        }
    }
}

@Composable
fun CoursesTab(state: AppState, go: (Route) -> Unit) {
    var q by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableIntStateOf(0) }
    val neo = Th.neo
    val key = q.trim()

    val list = courses.filter { c ->
        val okText = key.isEmpty() || matches(c.title, key, neo) || matches(c.desc, key, neo)
        val okFilter = when (filter) {
            1 -> state.doneIn(c) > 0 && !state.courseComplete(c)
            2 -> state.courseComplete(c)
            else -> true
        }
        okText && okFilter
    }
    val lessonHits = if (key.length < 2) emptyList() else courses.flatMap { c ->
        c.lessons.mapIndexedNotNull { i, l ->
            if (matches(l.title, key, neo) || matches(l.text, key, neo)) Triple(c, i, l) else null
        }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GradientHeader {
                Text(L("Barcha kurslar"), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(
                    L("${courses.size} ta kurs, ${courses.sumOf { it.lessons.size }} ta dars"),
                    color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp
                )
            }
        }
        item {
            OutlinedTextField(
                value = q, onValueChange = { q = it },
                label = { Text(L("Kurs yoki dars qidirish")) }, singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (q.isNotEmpty()) Icon(
                        Icons.Filled.Clear, contentDescription = null,
                        modifier = Modifier.clip(CircleShape).clickable { q = "" }.padding(4.dp)
                    )
                },
                shape = RoundedCornerShape(14.dp), colors = fieldColors(),
                modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()
            )
        }
        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Chip(L("Barchasi"), filter == 0) { filter = 0 }
                Chip(L("Jarayonda"), filter == 1) { filter = 1 }
                Chip(L("Tugatilgan"), filter == 2) { filter = 2 }
            }
        }
        if (list.isEmpty() && lessonHits.isEmpty()) {
            item {
                Text(
                    L("Hech narsa topilmadi"), color = Muted, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(24.dp)
                )
            }
        }
        items(list) { c ->
            Column(Modifier.padding(horizontal = 20.dp)) {
                CourseCard(state, c) { go(Route.CourseR(c.id)) }
                Text(L(c.desc), color = Muted, fontSize = 13.sp, modifier = Modifier.padding(start = 6.dp, top = 6.dp))
            }
        }
        if (lessonHits.isNotEmpty()) {
            item { SectionTitle(L("Topilgan darslar")) }
            items(lessonHits) { (c, i, l) ->
                val open = state.unlocked(c, i)
                Row(
                    Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .cardStyle { go(if (open) Route.LessonR(c.id, i) else Route.CourseR(c.id)) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EmojiBox(c.emoji, c.color, 40)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(L("${i + 1}. ${l.title}"), color = Ink, fontWeight = FontWeight.SemiBold)
                        Text(L(c.title), color = Muted, fontSize = 13.sp)
                    }
                    if (!open) Icon(Icons.Filled.Lock, contentDescription = null, tint = Muted)
                }
            }
        }
    }
}

@Composable
fun SavedTab(state: AppState, go: (Route) -> Unit) {
    val saved = state.favs.mapNotNull { k ->
        val p = k.split(":")
        val c = p.getOrNull(0)?.toIntOrNull()?.let { courseOrNull(it) }
        val i = p.getOrNull(1)?.toIntOrNull()
        if (c != null && i != null && i in c.lessons.indices) Triple(c, i, c.lessons[i]) else null
    }.sortedWith(compareBy({ it.first.id }, { it.second }))

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GradientHeader {
                Text(L("Saqlangan darslar"), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(L("${saved.size} ta dars"), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
            }
        }
        if (saved.isEmpty()) {
            item {
                Column(
                    Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("💛", fontSize = 48.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(L("Hali saqlangan dars yo'q"), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        L("Dars ichidagi yurak belgisini bosib, darsni shu yerga saqlang."),
                        color = Muted, textAlign = TextAlign.Center
                    )
                }
            }
        }
        items(saved) { (c, i, l) ->
            val open = state.unlocked(c, i)
            Row(
                Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .cardStyle { go(if (open) Route.LessonR(c.id, i) else Route.CourseR(c.id)) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmojiBox(c.emoji, c.color, 44)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(L("${i + 1}. ${l.title}"), color = Ink, fontWeight = FontWeight.SemiBold)
                    Text(L("${c.title} • ${l.minutes} daqiqa"), color = Muted, fontSize = 13.sp)
                }
                IconButton(onClick = { state.toggleFav(c.id, i) }) {
                    Icon(Icons.Filled.Favorite, contentDescription = L("Olib tashlash"), tint = Red)
                }
            }
        }
    }
}

@Composable
fun ProfileTab(state: AppState) {
    val initials = state.userName.split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifEmpty { "?" }
    val badges = state.badges()
    var dialog by remember { mutableIntStateOf(0) } // 1 ism, 2 parol, 3 tozalash, 4 o'chirish

    when (dialog) {
        1 -> InputDialog(
            title = "Ismni o'zgartirish",
            labels = listOf("Yangi ism"), secret = listOf(false), initial = listOf(state.userName),
            onDismiss = { dialog = 0 }, onConfirm = { state.rename(it[0]) }
        )
        2 -> InputDialog(
            title = "Parolni o'zgartirish",
            labels = listOf("Joriy parol", "Yangi parol"), secret = listOf(true, true), initial = listOf("", ""),
            onDismiss = { dialog = 0 }, onConfirm = { state.changePassword(it[0], it[1]) }
        )
        3 -> ConfirmDialog(
            "Natijalarni tozalash", "Barcha darslar, test natijalari va saqlanganlar o'chiriladi. Davom etasizmi?",
            "Tozalash", { dialog = 0 }, { state.resetProgress() }
        )
        4 -> ConfirmDialog(
            "Hisobni o'chirish", "Hisobingiz va barcha ma'lumotlaringiz butunlay o'chiriladi. Buni qaytarib bo'lmaydi.",
            "O'chirish", { dialog = 0 }, { state.deleteAccount() }
        )
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GradientHeader {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(84.dp).clip(CircleShape).background(Color.White),
                        contentAlignment = Alignment.Center
                    ) { Text(initials, color = Violet, fontSize = 30.sp, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.height(10.dp))
                    Text(state.userName, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(state.user ?: "", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatChip("${state.level()}", L("Daraja"), Modifier.weight(1f))
                        StatChip("${state.xp()}", "XP", Modifier.weight(1f))
                        StatChip("🔥 ${state.streak()}", L("Kun"), Modifier.weight(1f))
                    }
                }
            }
        }
        item { SectionTitle(L("Sozlamalar")) }
        item { SettingsCard(state) }
        item { SectionTitle(L("Yutuqlar")) }
        items(badges) { b ->
            Row(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().cardStyle().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmojiBox(if (b.got) b.emoji else "🔒", if (b.got) Amber else Muted, 44)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(L(b.title), color = if (b.got) Ink else Muted, fontWeight = FontWeight.SemiBold)
                    Text(L(b.desc), color = Muted, fontSize = 13.sp)
                }
                if (b.got) Icon(Icons.Filled.Check, contentDescription = null, tint = Green)
            }
        }
        item { SectionTitle(L("Test natijalari")) }
        items(courses) { c ->
            val s = state.scores[c.id]
            Row(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().cardStyle().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmojiBox(c.emoji, c.color, 44)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(L(c.title), color = Ink, fontWeight = FontWeight.SemiBold)
                    Text(
                        L(if (s == null) "Hali topshirilmagan" else "${s.first} / ${s.second} to'g'ri javob"),
                        color = Muted, fontSize = 13.sp
                    )
                }
                if (s != null) {
                    val p = s.first * 100 / s.second
                    Text("$p%", color = if (p >= 60) Green else Amber, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        }
        item { SectionTitle(L("Hisob")) }
        item {
            Column(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().cardStyle().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = { dialog = 1 }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
                    Text(L("Ismni o'zgartirish"), color = Violet)
                }
                OutlinedButton(onClick = { dialog = 2 }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
                    Text(L("Parolni o'zgartirish"), color = Violet)
                }
                OutlinedButton(onClick = { dialog = 3 }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
                    Text(L("Natijalarni tozalash"), color = Amber)
                }
                OutlinedButton(onClick = { dialog = 4 }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
                    Text(L("Hisobni o'chirish"), color = Red)
                }
            }
        }
        item {
            Button(
                onClick = { state.logout() },
                modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Red)
            ) { Text(L("Chiqish"), color = Color.White, fontSize = 16.sp) }
        }
    }
}

@Composable
fun SettingsCard(state: AppState) {
    Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth().cardStyle().padding(18.dp)) {
        Text(L("Alifbo"), color = Ink, fontWeight = FontWeight.SemiBold)
        Text(L("Hozirgi yoki yangi alifbo: `o'`, `g'`, `sh`, `ch` o'rniga `Ö`, `Ğ`, `Ş`, `Ç`"), color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        AlphaToggle(state)

        Spacer(Modifier.height(20.dp))
        Text(L("Rang mavzusi"), color = Ink, fontWeight = FontWeight.SemiBold)
        Text(L(palettes[Th.idx].name), color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            palettes.forEachIndexed { i, p ->
                val selected = Th.idx == i
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(p.accent)
                        .border(3.dp, if (selected) Ink else Color.Transparent, CircleShape)
                        .clickable { state.setTheme(i) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(L("Tungi rejim"), color = Ink, fontWeight = FontWeight.SemiBold)
                Text(L("Qorong'i fon, ko'zga yengil"), color = Muted, fontSize = 13.sp)
            }
            Switch(
                checked = Th.dark,
                onCheckedChange = { state.setDark(it) },
                colors = SwitchDefaults.colors(checkedTrackColor = Violet)
            )
        }
    }
}

// ============================================================
//  KURS, DARS, TEST
// ============================================================

@Composable
fun CourseScreen(state: AppState, c: Course, onBack: () -> Unit, go: (Route) -> Unit) {
    val d = state.doneIn(c)
    Column(Modifier.fillMaxSize().background(Bg)) {
        TopBar(L(c.title), onBack)
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth().cardStyle().padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EmojiBox(c.emoji, c.color, 60)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(L(c.title), color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(L("$d / ${c.lessons.size} dars tugallandi"), color = Muted, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(L(c.desc), color = Muted, fontSize = 14.sp)
                    Spacer(Modifier.height(12.dp))
                    Bar(d.toFloat() / c.lessons.size, c.color)
                    if (state.courseComplete(c)) {
                        Spacer(Modifier.height(10.dp))
                        Text(L("🎉 Kurs muvaffaqiyatli tugatildi"), color = Green, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            item { Text(L("Darslar"), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            items(c.lessons.size) { i ->
                val l = c.lessons[i]
                val isDone = "${c.id}:$i" in state.done
                val open = state.unlocked(c, i)
                val click: (() -> Unit)? = if (open) { { go(Route.LessonR(c.id, i)) } } else null
                Row(
                    Modifier
                        .fillMaxWidth()
                        .cardStyle(click)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(
                            when {
                                isDone -> Green.copy(alpha = 0.15f)
                                open -> c.color.copy(alpha = 0.15f)
                                else -> Muted.copy(alpha = 0.12f)
                            }
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                isDone -> Icons.Filled.Check
                                open -> Icons.Filled.PlayArrow
                                else -> Icons.Filled.Lock
                            },
                            contentDescription = null,
                            tint = when {
                                isDone -> Green
                                open -> c.color
                                else -> Muted
                            }
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(L("${i + 1}. ${l.title}"), color = if (open) Ink else Muted, fontWeight = FontWeight.SemiBold)
                        Text(L("${l.minutes} daqiqa"), color = Muted, fontSize = 13.sp)
                    }
                    if (state.isFav(c.id, i)) Icon(Icons.Filled.Favorite, contentDescription = null, tint = Red, modifier = Modifier.size(18.dp))
                }
            }
            item {
                val ready = state.allDone(c)
                val s = state.scores[c.id]
                val click: (() -> Unit)? = if (ready) { { go(Route.QuizR(c.id)) } } else null
                Row(
                    Modifier
                        .fillMaxWidth()
                        .cardStyle(click)
                        .border(2.dp, if (ready) Amber else Color.Transparent, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EmojiBox(if (ready) "📝" else "🔒", Amber, 40)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(L("Yakuniy test"), color = if (ready) Ink else Muted, fontWeight = FontWeight.SemiBold)
                        Text(
                            L(
                                when {
                                    !ready -> "Avval barcha darslarni tugating"
                                    s != null -> "Eng yaxshi natija: ${s.first * 100 / s.second}%"
                                    else -> "${c.quiz.size} ta savol"
                                }
                            ),
                            color = Muted, fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LessonScreen(state: AppState, c: Course, idx: Int, onBack: () -> Unit, go: (Route) -> Unit) {
    val l = c.lessons[idx]
    val ctx = LocalContext.current
    val isDone = "${c.id}:$idx" in state.done
    val hasNext = idx + 1 < c.lessons.size
    var msg by remember { mutableStateOf<String?>(null) }
    var note by remember(c.id, idx) { mutableStateOf(state.note(c.id, idx)) }
    val fav = state.isFav(c.id, idx)

    Column(Modifier.fillMaxSize().background(Bg)) {
        TopBar(L("${idx + 1}-dars"), onBack) {
            IconButton(onClick = { state.toggleFav(c.id, idx) }) {
                Icon(
                    if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = L("Saqlash"),
                    tint = Color.White
                )
            }
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(c.color, c.color.copy(alpha = 0.6f)))),
                contentAlignment = Alignment.Center
            ) { Text(c.emoji, fontSize = 60.sp) }
            Spacer(Modifier.height(18.dp))
            Text(L(c.title), color = c.color, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(L(l.title), color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(L("${l.minutes} daqiqa"), color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(16.dp))
            Column(Modifier.fillMaxWidth().cardStyle().padding(18.dp)) {
                Text(L(l.text), color = Ink, fontSize = 16.sp, lineHeight = 25.sp)
            }
            Spacer(Modifier.height(14.dp))

            // Faqat YouTube ilovasida ochish
            Button(
                onClick = {
                    val url = "https://www.youtube.com/results?search_query=" + Uri.encode(l.videoQuery)
                    try {
                        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (e: Exception) {
                        msg = "YouTube ochilmadi. Qurilmada YouTube yoki brauzer borligini tekshiring"
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = YouTubeRed)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text(L("YouTube'da video darsni ochish"), color = Color.White, fontWeight = FontWeight.SemiBold)
            }
            msg?.let { Text(L(it), color = Red, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)) }

            Spacer(Modifier.height(18.dp))
            Text(L("Mening eslatmam"), color = Ink, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it; state.saveNote(c.id, idx, it) },
                placeholder = { Text(L("Shu dars bo'yicha eslatma yozing..."), color = Muted) },
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors(),
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Button(
            onClick = {
                if (!isDone) state.finishLesson(c.id, idx)
                if (hasNext) go(Route.LessonR(c.id, idx + 1)) else onBack()
            },
            modifier = Modifier
                .navigationBarsPadding()
                .padding(20.dp)
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (isDone) Green else Violet)
        ) {
            Text(
                L(
                    when {
                        !isDone && hasNext -> "Darsni tugatish va keyingisi"
                        !isDone -> "Darsni tugatish"
                        hasNext -> "Tugallangan. Keyingi dars"
                        else -> "Tugallangan. Kursga qaytish"
                    }
                ),
                fontSize = 16.sp, color = Color.White
            )
        }
    }
}

private class QItem(val text: String, val options: List<String>, val correct: Int)

@Composable
fun QuizScreen(state: AppState, c: Course, onBack: () -> Unit) {
    // Hamma holat rememberSaveable: ekran burilganda test yo'qolmaydi
    var seed by rememberSaveable { mutableIntStateOf(Random.nextInt()) }
    val items = remember(seed) {
        val rnd = Random(seed)
        c.quiz.shuffled(rnd).map { q ->
            val order = q.options.indices.shuffled(rnd)
            QItem(q.text, order.map { q.options[it] }, order.indexOf(q.correct))
        }
    }
    var idx by rememberSaveable { mutableIntStateOf(0) }
    var picked by rememberSaveable { mutableIntStateOf(-1) }
    var correct by rememberSaveable { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }
    var wrongStr by rememberSaveable { mutableStateOf("") }
    val total = items.size
    val wrongIdx = wrongStr.split(",").mapNotNull { it.toIntOrNull() }

    Column(Modifier.fillMaxSize().background(Bg)) {
        TopBar(if (finished) L("Natija") else L("${c.title} testi"), onBack)

        if (finished) {
            val percent = correct * 100 / total
            val sweep by animateFloatAsState(percent / 100f, label = "ring")
            val ringColor = if (percent >= 60) Green else Amber
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(8.dp))
                Box(contentAlignment = Alignment.Center) {
                    Canvas(Modifier.size(170.dp)) {
                        val stroke = 18.dp.toPx()
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        val topLeft = Offset(stroke / 2, stroke / 2)
                        drawArc(ringColor.copy(alpha = 0.15f), -90f, 360f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                        drawArc(ringColor, -90f, 360f * sweep, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                    }
                    Text("$percent%", color = Ink, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    L(
                        when {
                            percent == 100 -> "Mukammal natija!"
                            percent >= 80 -> "Ajoyib natija"
                            percent >= 60 -> "Yaxshi natija"
                            else -> "Yana urinib ko'ring"
                        }
                    ),
                    color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold
                )
                Text(L("$total ta savoldan $correct tasiga to'g'ri javob berdingiz"), color = Muted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(Green.copy(alpha = 0.12f)).padding(14.dp)) {
                        Text(L("To'g'ri"), color = Green, fontSize = 13.sp)
                        Text("$correct", color = Green, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(Red.copy(alpha = 0.12f)).padding(14.dp)) {
                        Text(L("Xato"), color = Red, fontSize = 13.sp)
                        Text("${total - correct}", color = Red, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (wrongIdx.isNotEmpty()) {
                    Spacer(Modifier.height(22.dp))
                    Text(
                        L("Xatolar ustida ishlang"), color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    wrongIdx.forEach { wi ->
                        val q = items.getOrNull(wi)
                        if (q != null) {
                            Column(Modifier.fillMaxWidth().padding(bottom = 10.dp).cardStyle().padding(14.dp)) {
                                Text(L(q.text), color = Ink, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(6.dp))
                                Text(L("To'g'ri javob: ") + L(q.options[q.correct]), color = Green, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
            Column(Modifier.navigationBarsPadding().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        seed = Random.nextInt()
                        idx = 0; picked = -1; correct = 0; finished = false; wrongStr = ""
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Violet)
                ) { Text(L("Qayta topshirish"), fontSize = 16.sp, color = Color.White) }
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) { Text(L("Kursga qaytish"), color = Violet, fontSize = 16.sp) }
            }
        } else {
            val q = items[idx]
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(L("Savol ${idx + 1} / $total"), color = Muted, fontSize = 14.sp)
                    Text(L("$correct ta to'g'ri"), color = Green, fontSize = 14.sp)
                }
                Spacer(Modifier.height(8.dp))
                Bar((idx + 1).toFloat() / total)
                Spacer(Modifier.height(22.dp))
                Text(L(q.text), color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp)
                Spacer(Modifier.height(20.dp))

                q.options.forEachIndexed { i, option ->
                    val target = when {
                        picked == -1 -> Surf
                        i == q.correct -> Green.copy(alpha = 0.14f)
                        i == picked -> Red.copy(alpha = 0.14f)
                        else -> Surf
                    }
                    val bg by animateColorAsState(target, label = "opt")
                    val borderColor = when {
                        picked == -1 -> Violet.copy(alpha = 0.18f)
                        i == q.correct -> Green
                        i == picked -> Red
                        else -> Violet.copy(alpha = 0.18f)
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(bg)
                            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                            .clickable(enabled = picked == -1) {
                                picked = i
                                if (i == q.correct) correct++ else wrongStr += "$idx,"
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${'A' + i}", color = Violet, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
                        Text(L(option), color = Ink, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        if (picked != -1 && i == q.correct) Icon(Icons.Filled.Check, contentDescription = null, tint = Green)
                    }
                }

                if (picked != -1) {
                    val ok = picked == q.correct
                    val feedback = if (ok) L("To'g'ri!") else L("Xato. To'g'ri javob: ") + L(q.options[q.correct])
                    Text(feedback, color = if (ok) Green else Red, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Button(
                enabled = picked != -1,
                onClick = {
                    if (idx < total - 1) {
                        idx++; picked = -1
                    } else {
                        state.saveScore(c.id, correct, total)
                        finished = true
                    }
                },
                modifier = Modifier.navigationBarsPadding().padding(20.dp).fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Violet, disabledContainerColor = Violet.copy(alpha = 0.35f))
            ) { Text(L(if (idx < total - 1) "Keyingi savol" else "Natijani ko'rish"), fontSize = 16.sp, color = Color.White) }
        }
    }
}