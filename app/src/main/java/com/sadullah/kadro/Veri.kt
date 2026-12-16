package com.sadullah.kadro

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate

enum class Ders(val ad: String, val resim: Int, val renk: Long, val acik: Long) {
    TURKCE("Türkçe", R.drawable.d_turkce, 0xFF7C3AED, 0xFFF4EFFF),
    MATEMATIK("Matematik", R.drawable.d_mat, 0xFF0059FD, 0xFFEEF3FF),
    TARIH("Tarih", R.drawable.d_tarih, 0xFFB91C1C, 0xFFFEF2F2),
    COGRAFYA("Coğrafya", R.drawable.d_cog, 0xFF047857, 0xFFECFDF5),
    VATANDASLIK("Vatandaşlık", R.drawable.d_vat, 0xFFB45309, 0xFFFFF7ED),
    GUNCEL("Güncel", R.drawable.d_gun, 0xFF0E7490, 0xFFECFEFF),
}

data class Soru(val id: Int, val ders: Ders, val metin: String, val siklar: List<String>, val dogru: Int, val aciklama: String)

/** Örnek soru bankası. Hepsi özgün, ÖSYM sorusu değildir. Yayından önce bir öğretmen kontrol etmeli. */
object Bank {
    private var n = 0
    private fun s(d: Ders, m: String, sk: List<String>, dg: Int, a: String) = Soru(++n, d, m, sk, dg, a)

    val sorular: List<Soru> = listOf(
        // TARİH
        s(Ders.TARIH, "Osmanlı Devleti'nin ilk anayasası olan Kanun-i Esasi hangi yıl ilan edilmiştir?", listOf("1839", "1856", "1876", "1908", "1921"), 2,
            "Kanun-i Esasi 1876'da ilan edildi ve I. Meşrutiyet dönemi başladı. 1839 Tanzimat, 1856 Islahat Fermanı'dır."),
        s(Ders.TARIH, "Büyük Taarruz hangi tepeden yönetilmiştir?", listOf("Çal Dağı", "Kocatepe", "Alacaatlı", "Dumlupınar", "Mamut Dağı"), 1,
            "Başkomutan Mustafa Kemal Paşa 26 Ağustos 1922'de taarruzu Afyonkarahisar'daki Kocatepe'den yönetti. Dumlupınar 30 Ağustos'taki meydan muharebesinin yeridir."),
        s(Ders.TARIH, "Amasya Genelgesi hangi yıl yayımlanmıştır?", listOf("1918", "1919", "1920", "1921", "1922"), 1,
            "Amasya Genelgesi 22 Haziran 1919'da yayımlandı. \"Milletin bağımsızlığını yine milletin azim ve kararı kurtaracaktır\" ilkesi buradadır."),
        s(Ders.TARIH, "Türkiye Büyük Millet Meclisi hangi tarihte açılmıştır?", listOf("19 Mayıs 1919", "23 Nisan 1920", "30 Ağustos 1922", "29 Ekim 1923", "3 Mart 1924"), 1,
            "TBMM 23 Nisan 1920'de Ankara'da açıldı. 29 Ekim 1923 Cumhuriyet'in ilanı, 3 Mart 1924 halifeliğin kaldırılmasıdır."),
        s(Ders.TARIH, "Kurtuluş Savaşı'nın askeri safhasını sona erdiren ateşkes antlaşması hangisidir?", listOf("Mondros", "Mudanya", "Gümrü", "Ankara", "Moskova"), 1,
            "Büyük Taarruz'un ardından 11 Ekim 1922'de Mudanya Ateşkes Antlaşması imzalandı. Mondros, I. Dünya Savaşı'nı Osmanlı için bitiren ateşkestir."),
        s(Ders.TARIH, "Halifelik hangi yıl kaldırılmıştır?", listOf("1922", "1923", "1924", "1928", "1934"), 2,
            "Halifelik 3 Mart 1924'te kaldırıldı. 1922'de kaldırılan saltanattır; bu ikisi en çok karıştırılan tarihlerdir."),
        s(Ders.TARIH, "Anadolu'nun kapılarını Türklere açan savaş hangisidir?", listOf("Dandanakan", "Talas", "Malazgirt", "Miryokefalon", "Kösedağ"), 2,
            "1071 Malazgirt Savaşı ile Anadolu'nun kapıları Türklere açıldı. Miryokefalon (1176) Anadolu'nun Türk yurdu olduğunu kesinleştirdi."),
        s(Ders.TARIH, "Soyadı Kanunu hangi yıl kabul edilmiştir?", listOf("1925", "1926", "1928", "1934", "1937"), 3,
            "Soyadı Kanunu 1934'te kabul edildi. Aynı yıl kadınlara milletvekili seçme ve seçilme hakkı da tanındı."),
        // COĞRAFYA
        s(Ders.COGRAFYA, "Türkiye'de yıllık en fazla yağış alan bölge hangisidir?", listOf("Marmara", "Ege", "Akdeniz", "Karadeniz", "İç Anadolu"), 3,
            "Karadeniz kıyıları dağların denize paralel uzanması nedeniyle her mevsim yağış alır. Rize, en yağışlı ilimizdir."),
        s(Ders.COGRAFYA, "Türkiye'nin yüz ölçümü en büyük gölü hangisidir?", listOf("Tuz Gölü", "Van Gölü", "Beyşehir Gölü", "Eğirdir Gölü", "İznik Gölü"), 1,
            "Van Gölü Türkiye'nin en büyük gölüdür ve sodalı bir göldür. Tuz Gölü ikinci sıradadır."),
        s(Ders.COGRAFYA, "Türkiye'nin en yüksek dağı hangisidir?", listOf("Erciyes", "Süphan", "Ağrı Dağı", "Uludağ", "Kaçkar"), 2,
            "Ağrı Dağı yaklaşık 5.137 metre ile Türkiye'nin en yüksek dağıdır ve volkanik kökenlidir."),
        s(Ders.COGRAFYA, "Yazları sıcak ve kurak, kışları ılık ve yağışlı geçen iklim tipi hangisidir?", listOf("Karadeniz", "Akdeniz", "Karasal", "Kutup", "Muson"), 1,
            "Akdeniz ikliminde yaz kuraklığı belirgindir; grafikte yağış çubukları yazın dibe iner. Bitki örtüsü makidir."),
        s(Ders.COGRAFYA, "Türkiye'nin en uzun kara sınırı hangi ülkeyle olandır?", listOf("Irak", "İran", "Suriye", "Gürcistan", "Yunanistan"), 2,
            "Suriye ile yaklaşık 911 km'lik sınırımız en uzunudur. En kısa sınır Azerbaycan'ın Nahçıvan bölgesiyledir."),
        s(Ders.COGRAFYA, "Fındık üretiminde Türkiye'de ilk sırada yer alan bölge hangisidir?", listOf("Ege", "Marmara", "Karadeniz", "Akdeniz", "Doğu Anadolu"), 2,
            "Fındık nemli ve ılıman Karadeniz ikliminde yetişir. Ordu ve Giresun üretimde öne çıkar."),
        // VATANDAŞLIK
        s(Ders.VATANDASLIK, "Türkiye Büyük Millet Meclisi kaç milletvekilinden oluşur?", listOf("450", "500", "550", "600", "650"), 3,
            "2017 anayasa değişikliğiyle milletvekili sayısı 550'den 600'e çıkarıldı."),
        s(Ders.VATANDASLIK, "TBMM seçimleri kaç yılda bir yapılır?", listOf("3", "4", "5", "6", "7"), 2,
            "2017 değişikliğinden sonra TBMM ve Cumhurbaşkanlığı seçimleri 5 yılda bir aynı gün yapılır."),
        s(Ders.VATANDASLIK, "Anayasa Mahkemesi kaç üyeden oluşur?", listOf("11", "13", "15", "17", "19"), 2,
            "Anayasa Mahkemesi 15 üyeden oluşur. Üyelerin 3'ünü TBMM, 12'sini Cumhurbaşkanı seçer."),
        s(Ders.VATANDASLIK, "Yürürlükteki Türkiye Cumhuriyeti Anayasası hangi yıl kabul edilmiştir?", listOf("1921", "1924", "1961", "1971", "1982"), 4,
            "Yürürlükteki anayasa 1982 Anayasası'dır. 1921 ve 1924 ilk anayasalar, 1961 ise ilk kez Anayasa Mahkemesi'ni kuran anayasadır."),
        s(Ders.VATANDASLIK, "1982 Anayasası'na göre yasama yetkisi kime aittir?", listOf("Cumhurbaşkanı", "Bakanlar", "TBMM", "Anayasa Mahkemesi", "Danıştay"), 2,
            "Yasama yetkisi Türk Milleti adına TBMM'nindir ve bu yetki devredilemez. Yürütme Cumhurbaşkanı'nda, yargı bağımsız mahkemelerdedir."),
        s(Ders.VATANDASLIK, "Milletvekili seçilebilmek için gereken en küçük yaş kaçtır?", listOf("18", "21", "25", "30", "35"), 0,
            "2017 değişikliğiyle milletvekili seçilme yaşı 25'ten 18'e indirildi. Cumhurbaşkanı adayı olmak için 40 yaş gerekir."),
        // TÜRKÇE
        s(Ders.TURKCE, "Aşağıdaki cümlelerin hangisinde yazım yanlışı vardır?", listOf("Her şey yolunda gidiyor.", "Bir şey söylemek istiyorum.", "Hiç bir zaman unutmam.", "Herkes zamanında geldi.", "Birçok kitap okudum."), 2,
            "\"Hiçbir\" bitişik yazılır. \"Her şey\" ve \"bir şey\" ayrı, \"birçok\" ise bitişik yazılır."),
        s(Ders.TURKCE, "Aşağıdaki cümlelerin hangisinde \"de\" bağlacının yazımı yanlıştır?", listOf("Sen de bizimle gel.", "O da bu konuyu biliyor.", "Bende yarın geleceğim.", "Evde kimse yoktu.", "Kardeşim de çok sevindi."), 2,
            "\"Ben de yarın geleceğim\" olmalı; bağlaç olan \"de\" ayrı yazılır. \"Evde\"deki -de ise bulunma eki olduğu için bitişiktir."),
        s(Ders.TURKCE, "\"Kitaplık\" sözcüğü yapı bakımından hangisidir?", listOf("Basit", "Türemiş", "Birleşik", "Kalıplaşmış", "İkileme"), 1,
            "\"Kitap\" köküne -lık yapım eki getirilerek yeni bir sözcük türetilmiştir; bu yüzden türemiştir."),
        s(Ders.TURKCE, "\"Zor\" sözcüğünün eş anlamlısı hangisidir?", listOf("Kolay", "Güç", "Ağır", "Uzak", "Sert"), 1,
            "\"Zor\" ve \"güç\" aynı anlamı taşır. \"Kolay\" ise zıt anlamlısıdır."),
        s(Ders.TURKCE, "\"Cömert\" sözcüğünün zıt anlamlısı hangisidir?", listOf("Eli açık", "Cimri", "Yardımsever", "Bonkör", "Varlıklı"), 1,
            "\"Cimri\" cömertin zıddıdır. \"Eli açık\" ve \"bonkör\" eş anlamlı ifadelerdir."),
        // MATEMATİK
        s(Ders.MATEMATIK, "Ali bir işi 6 günde, Veli aynı işi 12 günde bitiriyor. İkisi birlikte bu işi kaç günde bitirir?", listOf("3", "4", "6", "8", "9"), 1,
            "Ali 1 günde 1/6, Veli 1/12 iş yapar. Birlikte 1/6 + 1/12 = 3/12 = 1/4 iş, yani 4 günde biter. Kısa yol: (6×12)÷(6+12) = 4."),
        s(Ders.MATEMATIK, "Bir sayının 3 katının 5 fazlası, aynı sayının 2 katından 12 fazladır. Bu sayı kaçtır?", listOf("5", "6", "7", "8", "9"), 2,
            "3x + 5 = 2x + 12 denkleminden x = 7 bulunur."),
        s(Ders.MATEMATIK, "%20'si 30 olan sayı kaçtır?", listOf("60", "120", "150", "180", "600"), 2,
            "Sayının %20'si yani beşte biri 30 ise sayı 30 × 5 = 150'dir."),
        s(Ders.MATEMATIK, "120 TL'lik bir ürüne %25 indirim yapılıyor. Ürünün yeni fiyatı kaç TL olur?", listOf("80", "90", "95", "100", "105"), 1,
            "120'nin %25'i 30'dur. 120 − 30 = 90 TL."),
        s(Ders.MATEMATIK, "Ardışık üç tek sayının toplamı 45'tir. En büyüğü kaçtır?", listOf("13", "15", "17", "19", "21"), 2,
            "Ortanca sayı 45 ÷ 3 = 15'tir. Sayılar 13, 15, 17 olduğundan en büyüğü 17'dir."),
        s(Ders.MATEMATIK, "2⁵ ifadesinin değeri kaçtır?", listOf("10", "16", "25", "32", "64"), 3,
            "2 × 2 × 2 × 2 × 2 = 32."),
    )

    fun bul(id: Int) = sorular.firstOrNull { it.id == id }
}

val KADROLAR = listOf(
    "Diyaliz Teknikeri" to "Sağlık", "Anestezi Teknikeri" to "Sağlık", "Tıbbi Laboratuvar" to "Sağlık",
    "Tıbbi Görüntüleme" to "Sağlık", "Paramedik" to "Sağlık", "Tıbbi Sekreter" to "Sağlık",
    "Bilgisayar Programcılığı" to "Teknik", "Adalet (Zabıt Kâtibi)" to "Hukuk",
)

/** Kalıcı uygulama durumu (telefonda saklanır, internet gerekmez). */
class Depo(ctx: Context) {
    private val sp = ctx.getSharedPreferences("kadro", Context.MODE_PRIVATE)

    var kurulumBitti by mutableStateOf(sp.getBoolean("kurulum", false))
    var kadro by mutableIntStateOf(sp.getInt("kadro", 0))
    var hedef by mutableIntStateOf(sp.getInt("hedef", 50))
    var toplam by mutableIntStateOf(sp.getInt("toplam", 0))
    var dogruToplam by mutableIntStateOf(sp.getInt("dogru", 0))
    var bugun by mutableIntStateOf(0)
    var seri by mutableIntStateOf(0)
    var yanlislar by mutableStateOf(sp.getString("yanlis", "")!!.split(",").mapNotNull { it.toIntOrNull() }.toSet())
    var duzelen by mutableIntStateOf(sp.getInt("duzelen", 0))
    val dersDogru = Ders.entries.associateWith { mutableIntStateOf(sp.getInt("dd_" + it.name, 0)) }
    val dersToplam = Ders.entries.associateWith { mutableIntStateOf(sp.getInt("dt_" + it.name, 0)) }

    init {
        val g = LocalDate.now().toString()
        bugun = if (sp.getString("gun", "") == g) sp.getInt("bugun", 0) else 0
        val son = sp.getString("songun", "") ?: ""
        seri = when (son) {
            g, LocalDate.now().minusDays(1).toString() -> sp.getInt("seri", 0)
            else -> 0
        }
    }

    fun kurulumKaydet(k: Int, h: Int) {
        kadro = k; hedef = h; kurulumBitti = true
        sp.edit().putBoolean("kurulum", true).putInt("kadro", k).putInt("hedef", h).apply()
    }

    fun hedefDegis(h: Int) { hedef = h; sp.edit().putInt("hedef", h).apply() }

    fun cevap(s: Soru, dogruMu: Boolean) {
        val g = LocalDate.now().toString()
        val son = sp.getString("songun", "")
        if (son != g) seri = if (son == LocalDate.now().minusDays(1).toString()) seri + 1 else 1
        toplam++; bugun++
        dersToplam[s.ders]!!.intValue++
        if (dogruMu) {
            dogruToplam++; dersDogru[s.ders]!!.intValue++
            if (s.id in yanlislar) { yanlislar = yanlislar - s.id; duzelen++ }
        } else yanlislar = yanlislar + s.id
        sp.edit().putInt("toplam", toplam).putInt("dogru", dogruToplam).putInt("bugun", bugun).putString("gun", g)
            .putString("songun", g).putInt("seri", seri).putString("yanlis", yanlislar.joinToString(","))
            .putInt("duzelen", duzelen)
            .putInt("dd_" + s.ders.name, dersDogru[s.ders]!!.intValue).putInt("dt_" + s.ders.name, dersToplam[s.ders]!!.intValue)
            .apply()
    }

    fun basari(d: Ders): Int { val t = dersToplam[d]!!.intValue; return if (t == 0) 0 else dersDogru[d]!!.intValue * 100 / t }

    fun sifirla() {
        sp.edit().clear().apply()
        kurulumBitti = false; toplam = 0; dogruToplam = 0; bugun = 0; seri = 0; yanlislar = emptySet(); duzelen = 0
        Ders.entries.forEach { dersDogru[it]!!.intValue = 0; dersToplam[it]!!.intValue = 0 }
    }
}
