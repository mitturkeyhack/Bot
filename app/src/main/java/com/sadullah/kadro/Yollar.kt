package com.sadullah.kadro

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun SecenekButon(t: String, durum: Int, koyu: Boolean = false, onClick: () -> Unit) {
    // durum 0 normal, 1 doğru, 2 yanlış
    val z = when (durum) { 1 -> Renk.yesilAcik; 2 -> Renk.kirmiziAcik; else -> if (koyu) Color.White.copy(alpha = .05f) else Color.White }
    val k = when (durum) { 1 -> Renk.yesil; 2 -> Renk.kirmizi; else -> if (koyu) Color.White.copy(alpha = .14f) else Renk.cizgi }
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(z).border(1.5.dp, k, RoundedCornerShape(16.dp)).bas(onClick).padding(16.dp, 14.dp)) {
        Yazi(t, 15.sp, FontWeight.SemiBold, if (koyu && durum == 0) Color.White else Renk.siyah)
    }
}

@Composable
fun MatAdimEkrani(g: Gezgin) {
    data class Adim(val s: String, val o: List<String>, val d: Int, val ipucu: String, val ok: String)
    val A = listOf(
        Adim("1 günde Ali işin ne kadarını yapar?", listOf("1/6", "6", "1/12"), 0, "İpucu: 6 günde işin tamamı biterse 1 günde 1 bölü 6'sı biter.", "Ali 1 günde işin 1/6'sını yapar."),
        Adim("Veli 1 günde ne kadarını yapar?", listOf("1/6", "1/12", "12"), 1, "İpucu: Aynı mantık, 12 günde biterse 1/12.", "Veli 1 günde işin 1/12'sini yapar."),
        Adim("Birlikte 1 günde ne kadarını yaparlar?", listOf("2/18", "1/18", "1/4"), 2, "İpucu: Paydaları eşitle: 2/12 + 1/12.", "Birlikte 1 günde 1/6 + 1/12 = 3/12 = 1/4."))
    var a by remember { mutableIntStateOf(0) }
    var yanlis by remember { mutableStateOf<Int?>(null) }
    val ali by animateFloatAsState(if (a >= 1) 1 / 3f else 0f, tween(700), label = "a")
    val veli by animateFloatAsState(if (a >= 2) 1 / 6f else 0f, tween(700), label = "v")
    Column(Modifier.fillMaxSize()) {
        Ust("Matematik · İşçi problemi", "Adım adım çöz", { g.geri() }) { Etiket("Adım ${minOf(a + 1, 3)} / 3", Renk.maviAcik, Renk.mavi) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Kart {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Yazi("Ali bir işi 6, Veli 12 günde bitiriyor. İkisi birlikte kaç günde bitirir?", 16.sp, FontWeight.SemiBold)
                    listOf(Triple("Ali", listOf(ali to Renk.mavi), if (a >= 1) "1/6" else "?"), Triple("Veli", listOf(veli to Color(0xFF93B4FF)), if (a >= 2) "1/12" else "?"),
                        Triple("Birlikte", listOf(ali to Renk.mavi, veli to Color(0xFF93B4FF)), if (a >= 3) "1/4" else "?")).forEach { (ad, parca, t) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Yazi(ad, 12.sp, renk = Renk.gri, modifier = Modifier.width(60.dp))
                            BoxWithConstraints(Modifier.weight(1f).height(14.dp).clip(CircleShape).background(Color(0xFFF0F0F2))) {
                                val mw = maxWidth
                                Row { parca.forEach { (w, c) -> Box(Modifier.width(mw * w).fillMaxHeight().background(c)) } }
                            }
                            Yazi(t, 13.sp, FontWeight.Bold, modifier = Modifier.width(44.dp).padding(start = 8.dp))
                        }
                    }
                }
            }
            A.take(a).forEach { x ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(22.dp).clip(CircleShape).background(Renk.yesil), contentAlignment = Alignment.Center) { PIkon(Ikon.onay, Color.White, 16.dp) }
                    Spacer(Modifier.width(10.dp)); Yazi(x.ok, 14.sp)
                }
            }
            AnimatedContent(a, label = "adim") { aa ->
                if (aa < 3) Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Renk.siyah).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Yazi("Adım ${aa + 1} / 3 · Sıradaki adımı sen seç", 12.sp, renk = Color(0xFFA1A1AA))
                    Yazi(A[aa].s, 16.sp, FontWeight.Bold, Color.White)
                    A[aa].o.forEachIndexed { i, t ->
                        SecenekButon(t, if (yanlis == i) 2 else 0, koyu = true) { if (i == A[aa].d) { a = aa + 1; yanlis = null } else yanlis = i }
                    }
                    if (yanlis != null) Yazi(A[aa].ipucu, 13.sp, renk = Color(0xFFFCA5A5))
                } else Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Renk.maviAcik).padding(16.dp)) {
                    Yazi("Cevap: 4 gün", 18.sp, FontWeight.Bold, Color(0xFF0A2A6B))
                    Yazi("Kısa yol: iki kişide çarpım ÷ toplam = 72 ÷ 18 = 4", 14.sp, renk = Color(0xFF0A2A6B))
                }
            }
        }
        Box(Modifier.padding(20.dp)) { AnaButon("Matematik testi çöz") { g.yerine(dersTesti(Ders.MATEMATIK)) } }
    }
}


@Composable
fun ParagrafEkrani(g: Gezgin) {
    val T = listOf("Dil, bir milletin hafızasıdır.", "Atasözleri ve deyimler yüzyılların birikimini taşır.",
        "Bir kelimeyi kaybettiğimizde, onunla anlatılan bir duyguyu da kaybederiz.", "Bu yüzden dilimizi korumak, geçmişimizi korumaktır.")
    val D = 3
    var s by remember { mutableStateOf<Int?>(null) }
    Column(Modifier.fillMaxSize()) {
        Ust("Türkçe · Ana düşünce", "Paragraf avı", { g.geri() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFF4EFFF)).padding(14.dp)) {
                Yazi("Görev: Paragrafın ana düşüncesini taşıyan cümleye dokun.", 14.sp, renk = Color(0xFF4C1D95))
            }
            Kart {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    T.forEachIndexed { i, t ->
                        val z by animateColorAsState(when { s == null -> Color.Transparent; i == D -> Color(0xFFD1FAE5); i == s -> Color(0xFFFEE2E2); else -> Color.Transparent }, label = "z")
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(z).bas { s = i }.padding(8.dp, 6.dp)) { Yazi(t, 16.5.sp, satir = 26.sp) }
                    }
                }
            }
            AnimatedVisibility(s != null) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val ok = s == D
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(if (ok) Renk.yesilAcik else Renk.kirmiziAcik).padding(14.dp)) {
                        Yazi(if (ok) "Doğru yakaladın!" else "Bu bir destek cümlesi.", 15.sp, FontWeight.Bold, if (ok) Color(0xFF065F46) else Color(0xFF991B1B))
                        Yazi(if (ok) "Son cümle önceki üç cümlenin vardığı sonuç. Diğerleri onu destekliyor." else "Bu cümle düşünceyi destekliyor ama yazarın asıl söylemek istediği son cümlede.",
                            14.sp, renk = if (ok) Color(0xFF065F46) else Color(0xFF991B1B))
                    }
                    Kart { Column(Modifier.padding(14.dp)) {
                        Yazi("Taktik", 14.sp, FontWeight.Bold, Color(0xFF7C3AED))
                        Yazi("Ana düşünce çoğu zaman sonda, \"bu yüzden, kısacası, demek ki\" ile başlar. Önce son cümleye bak.", 14.sp)
                    } }
                }
            }
        }
        Box(Modifier.padding(20.dp)) { AnaButon("Türkçe testi çöz", zemin = Color(0xFF7C3AED)) { g.yerine(dersTesti(Ders.TURKCE)) } }
    }
}

@Composable
fun IklimEkrani(g: Gezgin) {
    val sic = listOf(9, 9, 11, 15, 20, 25, 28, 28, 24, 19, 14, 10)
    val yag = listOf(130, 100, 80, 50, 30, 10, 3, 3, 20, 50, 100, 140)
    val S = listOf("Karadeniz iklimi", "Akdeniz iklimi", "Karasal iklim", "Marmara geçiş iklimi"); val D = 1
    var c by remember { mutableStateOf<Int?>(null) }
    val cizA = remember { Animatable(0f) }
    LaunchedEffect(Unit) { cizA.animateTo(1f, tween(1400)) }
    val ciz = cizA.value
    Column(Modifier.fillMaxSize()) {
        Ust("Coğrafya · İklim", "İklim dedektifi", { g.geri() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Kart {
                Column(Modifier.padding(14.dp)) {
                    Row { Yazi("● Sıcaklık (°C)", 12.sp, renk = Color(0xFFEF4444), modifier = Modifier.weight(1f)); Yazi("■ Yağış (mm)", 12.sp, renk = Color(0xFF60A5FA)) }
                    Spacer(Modifier.height(8.dp))
                    Canvas(Modifier.fillMaxWidth().height(170.dp)) {
                        val w = size.width / 12f; val h = size.height - 18.dp.toPx()
                        clipRect(right = size.width * ciz) {
                            yag.forEachIndexed { i, v -> val bh = h * v / 150f
                                drawRoundRect(Color(0xFF93C5FD), Offset(i * w + w * .2f, h - bh), Size(w * .6f, bh), CornerRadius(4f)) }
                            val p = Path(); sic.forEachIndexed { i, v -> val x = i * w + w / 2; val y = h - h * v / 32f; if (i == 0) p.moveTo(x, y) else p.lineTo(x, y) }
                            drawPath(p, Color(0xFFEF4444), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                        }
                    }
                    Row { "OŞMNMHTAEEKA".forEach { Yazi(it.toString(), 10.sp, renk = Renk.gri, modifier = Modifier.weight(1f), hiza = androidx.compose.ui.text.style.TextAlign.Center) } }
                }
            }
            Yazi("Bu grafik hangi iklime ait?", 16.sp, FontWeight.Bold)
            S.forEachIndexed { i, t -> SecenekButon(t, when { c == null -> 0; i == D -> 1; i == c -> 2; else -> 0 }) { if (c == null) c = i } }
            AnimatedVisibility(c != null) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF0F172A)).padding(16.dp)) {
                    Yazi("Akdeniz iklimi", 16.sp, FontWeight.Bold, Color.White)
                    Yazi("Yazlar sıcak ve kurak, kışlar ılık ve yağışlı. İpucu: yağış çubukları yazın dibe iner, sıcaklık kışın bile 0°C'nin üstünde kalır.", 14.sp, renk = Color(0xFFCBD5E1))
                }
            }
        }
        Box(Modifier.padding(20.dp)) { AnaButon("Coğrafya testi çöz", zemin = Color(0xFF047857)) { g.yerine(dersTesti(Ders.COGRAFYA)) } }
    }
}

@Composable
fun SemaEkrani(g: Gezgin) {
    data class Organ(val g: String, val t: String, val b: String, val y: List<String>, val tz: String, val r: Long)
    val O = listOf(
        Organ("Yasama", "TBMM", "TBMM · Yasama yetkisi", listOf("600 milletvekili, 5 yılda bir seçilir", "Kanun yapar, değiştirir, kaldırır", "Bütçeyi kabul eder", "Savaş ilanına karar verir"), "Tuzak: Yasama yetkisi devredilemez.", 0xFFB45309),
        Organ("Yürütme", "Cumhurbaşkanı", "Cumhurbaşkanı · Yürütme yetkisi", listOf("Halk tarafından 5 yıllığına seçilir", "Kural olarak en fazla iki kez seçilebilir", "Cumhurbaşkanlığı kararnamesi çıkarır", "Bakanları atar ve görevden alır"), "Tuzak: Kararname, kanunda açıkça düzenlenen konularda çıkarılamaz.", 0xFF0059FD),
        Organ("Yargı", "Bağımsız mahkemeler", "Yargı · Türk Milleti adına", listOf("Anayasa Mahkemesi 15 üyeden oluşur", "Hâkimler azlolunamaz", "Yargıtay ve Danıştay yüksek mahkemelerdir", "HSK hâkim ve savcıları atar"), "Tuzak: Yargı yetkisi \"bağımsız mahkemelerce\" kullanılır.", 0xFF7C3AED))
    var s by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Ust("Vatandaşlık · 1982 Anayasası", "Devlet şeması", { g.geri() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Kart {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.clip(RoundedCornerShape(12.dp)).background(Renk.siyah).padding(16.dp, 8.dp)) { Yazi("Egemenlik kayıtsız şartsız milletindir", 13.sp, FontWeight.Bold, Color.White) }
                    Canvas(Modifier.fillMaxWidth().height(22.dp)) {
                        val c = Color(0xFFD4D4D8); val w = 2.dp.toPx(); val x = size.width
                        drawLine(c, Offset(x / 2, 0f), Offset(x / 2, 8.dp.toPx()), w)
                        drawLine(c, Offset(x / 6, 8.dp.toPx()), Offset(x * 5 / 6, 8.dp.toPx()), w)
                        listOf(x / 6, x / 2, x * 5 / 6).forEach { drawLine(c, Offset(it, 8.dp.toPx()), Offset(it, size.height), w) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        O.forEachIndexed { i, o ->
                            Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(if (i == s) Color(0xFFFFFAF3) else Color.White)
                                .border(2.dp, if (i == s) Color(o.r) else Renk.cizgi, RoundedCornerShape(16.dp)).bas { s = i }.padding(6.dp, 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                Yazi(o.g, 11.sp, FontWeight.Bold, Color(o.r)); Yazi(o.t, 13.sp, FontWeight.Bold, hiza = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                    }
                }
            }
            AnimatedContent(s, label = "o") { i ->
                Kart {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Yazi(O[i].b, 16.sp, FontWeight.Bold)
                        O[i].y.forEach { Row { Yazi("•  ", 14.sp, FontWeight.ExtraBold, Color(O[i].r)); Yazi(it, 14.sp) } }
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFFFFF7ED)).padding(12.dp, 10.dp)) { Yazi(O[i].tz, 13.sp, renk = Color(0xFF7C2D12)) }
                    }
                }
            }
        }
        Box(Modifier.padding(20.dp)) { AnaButon("Vatandaşlık testi çöz", zemin = Renk.turuncu) { g.yerine(dersTesti(Ders.VATANDASLIK)) } }
    }
}
