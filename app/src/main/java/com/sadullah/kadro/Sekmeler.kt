package com.sadullah.kadro

import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SekmeliEkran(e: Ekran, depo: Depo, g: Gezgin) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            when (e) {
                Ekran.Ana -> AnaSayfa(depo, g)
                Ekran.Ogren -> OgrenmeYolu(g)
                Ekran.Yanlislar -> YanlisDefteri(depo, g)
                else -> ProfilEkrani(depo, g)
            }
        }
        val sekmeler = listOf(Triple("Ana sayfa", Ikon.ev, Ekran.Ana), Triple("Öğren", Ikon.yol, Ekran.Ogren),
            Triple("Yanlışlar", Ikon.uyari, Ekran.Yanlislar), Triple("Profil", Ikon.kisi, Ekran.Profil))
        Row(Modifier.fillMaxWidth().background(Color.White).padding(8.dp, 8.dp, 8.dp, 10.dp), horizontalArrangement = Arrangement.SpaceAround) {
            sekmeler.forEach { (ad, ik, hedef) ->
                val sec = e == hedef
                Column(Modifier.width(76.dp).bas { if (!sec) g.yerine(hedef) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.width(56.dp).height(30.dp).clip(CircleShape).background(if (sec) Color(0xFFE6EEFF) else Color.Transparent),
                        contentAlignment = Alignment.Center) { PIkon(ik, if (sec) Renk.mavi else Renk.gri, 22.dp) }
                    Spacer(Modifier.height(3.dp))
                    Yazi(ad, 11.sp, FontWeight.SemiBold, if (sec) Renk.mavi else Renk.gri)
                }
            }
        }
    }
}

fun dersTesti(d: Ders?, adet: Int = 10): Ekran.Test {
    val havuz = Bank.sorular.filter { d == null || it.ders == d }.shuffled().take(adet)
    return Ekran.Test(havuz.map { it.id }, if (d == null) "Hızlı test" else "${d.ad} testi")
}

@Composable
fun AnaSayfa(depo: Depo, g: Gezgin) {
    val ilerleme by animateFloatAsState((depo.bugun.toFloat() / depo.hedef).coerceIn(0f, 1f), tween(900), label = "il")
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.padding(20.dp, 16.dp, 20.dp, 0.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(Renk.siyah), contentAlignment = Alignment.Center) { KadroLogo(30) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { Yazi("Hedefin", 12.sp, renk = Renk.gri); Yazi(KADROLAR[depo.kadro].first, 18.sp, FontWeight.Bold) }
            Row(Modifier.clip(CircleShape).background(Color(0xFFFFF4E0)).border(1.dp, Color(0xFFFFD9A0), CircleShape).padding(10.dp, 7.dp),
                verticalAlignment = Alignment.CenterVertically) {
                PIkon(Ikon.ates, Color(0xFFE07B00), 18.dp); Spacer(Modifier.width(4.dp)); Yazi("${depo.seri} gün", 13.sp, FontWeight.Bold, Color(0xFF9A4B00))
            }
        }
        Column(Modifier.padding(20.dp, 16.dp).fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Renk.mavi).padding(20.dp)) {
            Yazi("Bugünkü hedef", 13.sp, renk = Color(0xFFCFE0FF))
            Row(verticalAlignment = Alignment.Bottom) {
                Yazi("${depo.bugun}", 38.sp, FontWeight.ExtraBold, Color.White, satir = 42.sp)
                Yazi(" / ${depo.hedef} soru", 16.sp, FontWeight.SemiBold, Color(0xFFCFE0FF), modifier = Modifier.padding(bottom = 6.dp))
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = .25f))) {
                Box(Modifier.fillMaxWidth(ilerleme).fillMaxHeight().clip(CircleShape).background(Color.White))
            }
            Spacer(Modifier.height(16.dp))
            AnaButon(if (depo.bugun == 0) "Güne başla" else "Kaldığın yerden devam et", zemin = Color.White, yazi = Renk.mavi) { g.git(dersTesti(null)) }
        }
        Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Yazi("Dersler", 17.sp, FontWeight.Bold, modifier = Modifier.weight(1f))
            Yazi("Öğrenme yolu", 14.sp, FontWeight.SemiBold, Renk.mavi, modifier = Modifier.bas { g.yerine(Ekran.Ogren) }.padding(8.dp))
        }
        Ders.entries.chunked(2).forEach { satir ->
            Row(Modifier.padding(20.dp, 5.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                satir.forEach { d ->
                    val kilitli = d == Ders.GUNCEL
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(Color.White).border(1.dp, Color(0xFFE2E2E5), RoundedCornerShape(18.dp))
                        .bas { if (kilitli) g.git(Ekran.Kilit("Güncel bilgiler", "Her hafta editör kontrolünden geçen 5 bilgi kartı")) else g.git(dersTesti(d)) }
                        .padding(12.dp, 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Resim(d.resim, 26.dp); Spacer(Modifier.width(7.dp))
                            Yazi(d.ad, 14.sp, FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            if (kilitli) PIkon(Ikon.kilit, Renk.altin, 16.dp) else Yazi("%${depo.basari(d)}", 12.sp, renk = Renk.gri)
                        }
                        Spacer(Modifier.height(8.dp))
                        Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Color(0xFFEEF0F6))) {
                            Box(Modifier.fillMaxWidth(depo.basari(d) / 100f).fillMaxHeight().clip(CircleShape).background(Color(d.renk)))
                        }
                    }
                }
            }
        }
        Yazi("Hızlı başla", 17.sp, FontWeight.Bold, modifier = Modifier.padding(20.dp, 16.dp, 20.dp, 8.dp))
        Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(Color.White).border(1.dp, Color(0xFFE2E2E5), RoundedCornerShape(18.dp))
                .bas { g.git(dersTesti(null)) }.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE6EEFF)), contentAlignment = Alignment.Center) { PIkon(Ikon.yildirim, Renk.mavi) }
                Column { Yazi("Hızlı test", 14.sp, FontWeight.Bold); Yazi("10 soru · karışık", 12.sp, renk = Renk.gri) }
            }
            Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(Renk.siyah)
                .bas { g.git(Ekran.Taarruz) }.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = .12f)), contentAlignment = Alignment.Center) { PIkon(Ikon.harita, Renk.altin) }
                Column { Yazi("Büyük Taarruz", 14.sp, FontWeight.Bold, Color.White); Yazi("Animasyonlu harita", 12.sp, renk = Color(0xFFB9BFD3)) }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun OgrenmeYolu(g: Gezgin) {
    data class Yol(val d: Ders, val ad: String, val alt: String, val dk: String, val e: Ekran)
    val yollar = listOf(
        Yol(Ders.TARIH, "Savaş haritaları", "Haritada izle, sonunda sınavda çıkacakları gör", "3 dk", Ekran.Taarruz),
        Yol(Ders.MATEMATIK, "Adım adım çöz", "Her adımı sen seç, takıldığın yerde ipucu", "5 dk", Ekran.MatAdim),
        Yol(Ders.TURKCE, "Paragraf avı", "Ana düşünceyi metinde parmağınla işaretle", "4 dk", Ekran.Paragraf),
        Yol(Ders.COGRAFYA, "İklim dedektifi", "Grafiğe bak, iklimi bul", "3 dk", Ekran.Iklim),
        Yol(Ders.VATANDASLIK, "Devlet şeması", "Organlara dokun, yetkileri öğren", "4 dk", Ekran.Sema),
        Yol(Ders.GUNCEL, "Haftanın 5 bilgisi", "Haber kartı ve sınavda nasıl sorulur", "2 dk", Ekran.Kilit("Haftanın 5 bilgisi", "Her hafta editör kontrolünden geçen güncel bilgi kartları")),
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Ust("6 ders, 6 farklı yol", "Bugün nasıl öğrenelim?", null)
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Renk.siyah).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Yazi("Her yol aynı döngüyle çalışır", 12.sp, renk = Color(0xFFA1A1AA))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    listOf(Ikon.kitap to "Öğren", Ikon.soru to "Soru", Ikon.defter to "Özet", Ikon.tekrar to "Tekrar").forEachIndexed { i, (ik, t) ->
                        if (i > 0) Yazi("→", 13.sp, renk = Color(0xFF52525B))
                        val r = if (i == 3) Color(0xFFFACC15) else Color(0xFF93B4FF)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) { PIkon(ik, r); Yazi(t, 12.sp, FontWeight.Bold, if (i == 3) r else Color.White) }
                    }
                }
                Yazi("Yanlışların deftere düşer ve doğru yapana kadar karşına çıkar.", 11.5.sp, renk = Color(0xFFA1A1AA))
            }
            yollar.forEach { y ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color.White).border(1.dp, Renk.cizgi, RoundedCornerShape(22.dp))
                    .bas { g.git(y.e) }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(Color(y.d.acik)), contentAlignment = Alignment.Center) { Resim(y.d.resim, 40.dp) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Yazi(y.d.ad, 11.5.sp, FontWeight.Bold, Color(y.d.renk)); Yazi(y.ad, 15.5.sp, FontWeight.Bold); Yazi(y.alt, 12.5.sp, renk = Renk.gri)
                    }
                    if (y.d == Ders.GUNCEL) PIkon(Ikon.kilit, Renk.altin, 18.dp) else Yazi(y.dk, 11.5.sp, FontWeight.SemiBold, Renk.gri)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun YanlisDefteri(depo: Depo, g: Gezgin) {
    val liste = depo.yanlislar.mapNotNull { Bank.bul(it) }
    Column(Modifier.fillMaxSize()) {
        Ust(if (liste.isEmpty()) "${depo.duzelen} soru düzeltildi" else "${liste.size} soru seni bekliyor · ${depo.duzelen} düzeldi", "Yanlış defteri", null)
        if (liste.isEmpty()) {
            val y by rememberInfiniteTransition(label = "y").animateFloat(0f, -8f, infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "y")
            Column(Modifier.weight(1f).fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Resim(R.drawable.r_kitap, 120.dp, Modifier.offset(y = y.dp))
                Spacer(Modifier.height(16.dp))
                Yazi("Defterin tertemiz", 24.sp, FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Yazi("Bekleyen yanlışın yok. Yanlış yaptığın sorular burada toplanır, doğru yapana kadar karşına çıkar.", 15.sp, renk = Renk.gri, hiza = TextAlign.Center)
            }
            Box(Modifier.padding(20.dp)) { AnaButon("10 soruluk hızlı test") { g.git(dersTesti(null)) } }
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                liste.forEach { s ->
                    Kart {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Etiket(s.ders.ad, Color(s.ders.acik), Color(s.ders.renk))
                            Yazi(s.metin, 14.5.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Yazi("Doğru: ${s.siklar[s.dogru]}", 12.5.sp, FontWeight.SemiBold, Renk.yesil, modifier = Modifier.weight(1f))
                                Box(Modifier.clip(CircleShape).background(Renk.siyah).bas { g.git(Ekran.Test(listOf(s.id), "Tekrar çöz")) }.padding(14.dp, 8.dp)) {
                                    Yazi("Tekrar çöz", 13.sp, FontWeight.Bold, Color.White)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Box(Modifier.padding(20.dp)) { AnaButon("Hepsini sırayla çöz") { g.git(Ekran.Test(liste.map { it.id }, "Yanlış defteri")) } }
        }
    }
}

@Composable
fun ProfilEkrani(depo: Depo, g: Gezgin) {
    var sifirSor by remember { mutableStateOf(false) }
    val gri = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Ust("", "Profil", null)
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Kart {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    KadroLogo(52); Spacer(Modifier.width(14.dp))
                    Column { Yazi("Hedef kadro", 12.sp, renk = Renk.gri); Yazi(KADROLAR[depo.kadro].first, 17.sp, FontWeight.Bold) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val oran = if (depo.toplam == 0) 0 else depo.dogruToplam * 100 / depo.toplam
                listOf("${depo.toplam}" to "çözülen", "%$oran" to "başarı", "${depo.seri}" to "gün seri").forEach { (a, b) ->
                    Kart(Modifier.weight(1f)) { Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) { Yazi(a, 20.sp, FontWeight.Bold); Yazi(b, 12.sp, renk = Renk.gri) } }
                }
            }
            Yazi("Rozetler", 17.sp, FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(Triple(R.drawable.r_ates, "7 gün seri", depo.seri >= 7), Triple(R.drawable.r_kitap, "100 soru", depo.toplam >= 100),
                    Triple(R.drawable.r_hedef, "%80 isabet", depo.toplam >= 20 && depo.dogruToplam * 100 / depo.toplam >= 80),
                    Triple(R.drawable.r_kupa, "30 gün", depo.seri >= 30)).forEach { (r, t, ok) ->
                    Kart(Modifier.weight(1f).alpha(if (ok) 1f else .55f)) {
                        Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(painterResource(r), null, Modifier.size(36.dp), colorFilter = if (ok) null else gri)
                            Spacer(Modifier.height(4.dp)); Yazi(t, 11.sp, FontWeight.SemiBold)
                        }
                    }
                }
            }
            Yazi("Günlük hedef", 17.sp, FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(20, 50, 100).forEach { h ->
                    val s = depo.hedef == h
                    Box(Modifier.weight(1f).height(48.dp).clip(CircleShape).background(if (s) Color(0xFFE6EEFF) else Color.White)
                        .border(1.5.dp, if (s) Renk.mavi else Renk.cizgi, CircleShape).bas { depo.hedefDegis(h) }, contentAlignment = Alignment.Center) {
                        Yazi("$h soru", 14.sp, FontWeight.Bold, if (s) Renk.mavi else Renk.siyah)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            IkinciButon(if (sifirSor) "Emin misin? Tüm ilerleme silinir" else "İlerlemeyi sıfırla") {
                if (sifirSor) { depo.sifirla(); g.kok(Ekran.Giris) } else sifirSor = true
            }
            Yazi("Kadro 1.0 · Erkam Yazılım\nİkonlar: Fluent Emoji (MIT), Lucide (ISC), Tabler (MIT), Phosphor (MIT) · Yazı tipi: Geist (OFL)\nHarita yükseklik verisi: Mapzen/AWS Terrain Tiles", 11.5.sp, renk = Renk.gri,
                hiza = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp))
        }
    }
}
