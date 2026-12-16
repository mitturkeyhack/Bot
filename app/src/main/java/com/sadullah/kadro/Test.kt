package com.sadullah.kadro

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun TestEkrani(e: Ekran.Test, depo: Depo, g: Gezgin) {
    val sorular = remember(e) { e.sorular.mapNotNull { Bank.bul(it) } }
    var i by remember { mutableIntStateOf(0) }
    var secim by remember { mutableStateOf<Int?>(null) }
    var dogruSay by remember { mutableIntStateOf(0) }
    val yanlislar = remember { mutableStateListOf<Int>() }
    var kutla by remember { mutableIntStateOf(0) }
    val s = sorular[i]
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Ust("${e.baslik} · ${s.ders.ad}", "Soru ${i + 1} / ${sorular.size}", { g.geri() })
            Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                sorular.indices.forEach { k ->
                    Box(Modifier.weight(1f).height(5.dp).clip(CircleShape).background(when {
                        k < i -> Renk.mavi; k == i -> Color(0xFF93B4FF); else -> Color(0xFFE4E4E7) }))
                }
            }
            AnimatedContent(i, Modifier.weight(1f), label = "soru", transitionSpec = {
                (fadeIn(tween(250)) + slideInHorizontally(tween(300)) { it / 6 }) togetherWith fadeOut(tween(150))
            }) { idx ->
                val q = sorular[idx]
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp, 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Kart { Yazi(q.metin, 17.sp, FontWeight.Medium, satir = 25.sp, modifier = Modifier.padding(18.dp)) }
                    Spacer(Modifier.height(2.dp))
                    q.siklar.forEachIndexed { k, t ->
                        val durum = when {
                            secim == null -> 0
                            k == q.dogru -> 1
                            k == secim -> 2
                            else -> 3
                        }
                        val zemin by animateColorAsState(when (durum) { 1 -> Renk.yesilAcik; 2 -> Renk.kirmiziAcik; else -> Color.White }, label = "z")
                        val kenar by animateColorAsState(when (durum) { 1 -> Renk.yesil; 2 -> Renk.kirmizi; else -> Renk.cizgi }, label = "k")
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(zemin).border(1.5.dp, kenar, RoundedCornerShape(18.dp))
                            .bas { if (secim == null) {
                                secim = k; val ok = k == q.dogru; depo.cevap(q, ok)
                                if (ok) { dogruSay++; kutla++ } else yanlislar.add(q.id)
                            } }.padding(14.dp, 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)).background(when (durum) { 1 -> Renk.yesil; 2 -> Renk.kirmizi; else -> Color(0xFFF2F2F4) }),
                                contentAlignment = Alignment.Center) { Yazi("ABCDE"[k].toString(), 13.sp, FontWeight.Bold, if (durum == 1 || durum == 2) Color.White else Renk.siyah) }
                            Spacer(Modifier.width(12.dp))
                            Yazi(t, 15.5.sp, FontWeight.SemiBold, if (durum == 3) Renk.gri else Renk.siyah, modifier = Modifier.weight(1f))
                        }
                    }
                    AnimatedVisibility(secim != null, enter = fadeIn() + expandVertically()) {
                        val ok = secim == q.dogru
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(if (ok) Renk.yesilAcik else Renk.turuncuAcik).padding(14.dp)) {
                            Yazi(if (ok) "Doğru!" else "Yanlış defterine eklendi", 14.sp, FontWeight.Bold, if (ok) Color(0xFF065F46) else Renk.turuncu)
                            Spacer(Modifier.height(4.dp))
                            Yazi(q.aciklama, 14.sp, renk = Color(0xFF3F3F46), satir = 21.sp)
                        }
                    }
                }
            }
            Box(Modifier.padding(20.dp, 8.dp, 20.dp, 20.dp)) {
                if (secim == null) {
                    Box(Modifier.fillMaxWidth().height(56.dp).clip(CircleShape).background(Color(0xFFE4E4E7)), contentAlignment = Alignment.Center) {
                        Yazi("Bir şık seç", 16.sp, FontWeight.Bold, Color(0xFF8B8B90))
                    }
                } else AnaButon(if (i == sorular.lastIndex) "Sonucu gör" else "Sonraki soru") {
                    if (i == sorular.lastIndex) g.yerine(Ekran.Sonuc(dogruSay, sorular.size, e.baslik, yanlislar.toList()))
                    else { i++; secim = null }
                }
            }
        }
        if (kutla > 0) OkAtisi(kutla)
    }
}

/** Doğru cevapta 1,4 saniyelik Türk yayı atışı */
@Composable
fun OkAtisi(anahtar: Int) {
    var goster by remember(anahtar) { mutableStateOf(true) }
    var kare by remember(anahtar) { mutableIntStateOf(0) }
    LaunchedEffect(anahtar) {
        for (k in 0..3) { kare = k; delay(170) }
        delay(700); goster = false
    }
    AnimatedVisibility(goster, Modifier.fillMaxSize(), enter = fadeIn(tween(120)), exit = fadeOut(tween(250))) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopEnd) {
            val sc by animateFloatAsState(if (kare == 3) 1f else .85f, spring(dampingRatio = .4f), label = "s")
            Row(Modifier.padding(top = 70.dp, end = 18.dp).clip(RoundedCornerShape(22.dp)).background(Renk.lacivert.copy(alpha = .92f)).padding(10.dp, 6.dp, 16.dp, 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                val r = listOf(R.drawable.yay0, R.drawable.yay1, R.drawable.yay2, R.drawable.yay3)[kare]
                Image(painterResource(r), null, Modifier.size(54.dp))
                Spacer(Modifier.width(6.dp))
                Yazi("+10", 24.sp, FontWeight.ExtraBold, Renk.altin, modifier = Modifier.scale(sc))
            }
        }
    }
}

@Composable
fun SonucEkrani(e: Ekran.Sonuc, g: Gezgin) {
    val oran = e.dogru * 100 / e.toplam.coerceAtLeast(1)
    val anim by animateIntAsState(oran, tween(1000), label = "o")
    var basladi by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { basladi = true }
    val sc by animateFloatAsState(if (basladi) 1f else .6f, spring(dampingRatio = .45f, stiffness = 200f), label = "sc")
    Column(Modifier.fillMaxSize()) {
        Ust(e.baslik, "Sonuç", { g.geri() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Renk.siyah).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Resim(if (oran >= 70) R.drawable.r_kupa else if (oran >= 40) R.drawable.r_parilti else R.drawable.r_kitap, 96.dp, Modifier.scale(sc))
                Spacer(Modifier.height(10.dp))
                Yazi("%$anim", 52.sp, FontWeight.ExtraBold, Color.White, satir = 56.sp)
                Yazi(when { oran >= 70 -> "Harika gidiyorsun!"; oran >= 40 -> "İyi, biraz daha tekrar"; else -> "Yanlışlar deftere düştü, tekrar edelim" },
                    15.sp, renk = Color(0xFFB9BFD3), hiza = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Triple("Doğru", "${e.dogru}", Color(0xFF4ADE80)), Triple("Yanlış", "${e.toplam - e.dogru}", Color(0xFFF87171)), Triple("Soru", "${e.toplam}", Color.White)).forEach { (a, b, c) ->
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .08f)).padding(10.dp)) {
                            Yazi(a, 12.sp, renk = Color(0xFFB9BFD3)); Yazi(b, 22.sp, FontWeight.Bold, c)
                        }
                    }
                }
            }
            if (e.yanlisIds.isNotEmpty()) Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Renk.turuncuAcik).padding(14.dp)) {
                Yazi("${e.yanlisIds.size} yanlışın yanlış defterine eklendi. Doğru yapana kadar karşına çıkacak.", 14.sp, renk = Color(0xFF78350F))
            }
        }
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (e.yanlisIds.isNotEmpty()) AnaButon("Yanlışları tekrar çöz") { g.yerine(Ekran.Test(e.yanlisIds, "Yanlışlar")) }
            IkinciButon("Ana sayfaya dön") { g.kok(Ekran.Ana) }
        }
    }
}

@Composable
fun KilitEkrani(e: Ekran.Kilit, g: Gezgin) {
    val y by rememberInfiniteTransition(label = "k").animateFloat(0f, -8f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "k")
    Column(Modifier.fillMaxSize().background(Renk.lacivert).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = .1f)).bas { g.geri() }, contentAlignment = Alignment.Center) {
                PIkon(Ikon.kapat, Color.White, 18.dp)
            }
        }
        Spacer(Modifier.height(40.dp))
        Box(Modifier.offset(y = y.dp).size(120.dp).clip(CircleShape).background(Brush.radialGradient(listOf(Renk.altin.copy(alpha = .45f), Color.Transparent))),
            contentAlignment = Alignment.Center) { PIkon(Ikon.kilit, Renk.altin, 72.dp) }
        Spacer(Modifier.height(18.dp))
        Yazi("ÇOK YAKINDA", 12.sp, FontWeight.Bold, Renk.altin, aralik = 3.sp)
        Spacer(Modifier.height(8.dp))
        Yazi(e.baslik, 28.sp, FontWeight.ExtraBold, Color.White, hiza = TextAlign.Center, satir = 33.sp)
        Spacer(Modifier.height(8.dp))
        Yazi(e.alt, 15.sp, renk = Color(0xFFA9B4C9), hiza = TextAlign.Center)
        Spacer(Modifier.weight(1f))
        Yazi("Bu bölüm Kadro Premium ile gelecek. Şimdilik diğer derslere devam edebilirsin.", 13.sp, renk = Color(0xFF7D889E), hiza = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        AnaButon("Diğer derslere dön", fircaZemin = Brush.verticalGradient(listOf(Color(0xFFF6D27A), Renk.altin)), yazi = Color(0xFF2B1D02)) { g.geri() }
    }
}
