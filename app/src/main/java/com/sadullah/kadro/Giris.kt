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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun KadroLogo(boy: Int = 72) {
    Canvas(Modifier.size(boy.dp)) {
        val k = size.width / 72f
        drawRoundRect(Brush.linearGradient(listOf(Color(0xFF3B82FF), Color(0xFF0040C9)), Offset.Zero, Offset(size.width, size.height)),
            Offset(2 * k, 2 * k), Size(68 * k, 68 * k), CornerRadius(20 * k))
        drawRoundRect(Color.White.copy(alpha = .55f), Offset(17 * k, 40 * k), Size(9 * k, 16 * k), CornerRadius(3 * k))
        drawRoundRect(Color.White.copy(alpha = .8f), Offset(31 * k, 31 * k), Size(9 * k, 25 * k), CornerRadius(3 * k))
        drawRoundRect(Color.White, Offset(45 * k, 22 * k), Size(9 * k, 34 * k), CornerRadius(3 * k))
        drawCircle(Brush.verticalGradient(listOf(Color(0xFFFFE9A8), Color(0xFFD9A53A)), 9 * k, 19 * k), 5 * k, Offset(49.5f * k, 14 * k))
    }
}

@Composable
fun GirisEkrani(basla: () -> Unit) {
    var goster by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { goster = true }
    Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color(0xFF14284D), Renk.lacivert), Offset(540f, 0f), 1400f))) {
        Canvas(Modifier.fillMaxWidth().height(360.dp)) {
            val c = Offset(size.width / 2, 150.dp.toPx())
            val r = Color(0xFF3B5B9A).copy(alpha = .35f)
            drawCircle(r, 70.dp.toPx(), c, style = Stroke(1.dp.toPx()))
            drawCircle(r, 120.dp.toPx(), c, style = Stroke(1.dp.toPx()))
            drawCircle(r, 170.dp.toPx(), c, style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 14f))))
        }
        Column(Modifier.fillMaxSize().padding(24.dp, 0.dp, 24.dp, 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(110.dp))
            AnimatedVisibility(goster, enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { it / 6 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    KadroLogo()
                    Spacer(Modifier.height(18.dp))
                    Yazi("KADRO", 13.sp, FontWeight.Bold, Renk.altin, aralik = 4.sp)
                    Spacer(Modifier.height(14.dp))
                    Yazi("Atamaya giden yol\nburada başlıyor", 31.sp, FontWeight.ExtraBold, Color.White, satir = 36.sp, hiza = TextAlign.Center)
                    Spacer(Modifier.height(14.dp))
                    Yazi("KPSS önlisans için çözümlü sorular, haritalı tarih ve her ders için ayrı öğrenme yolu.",
                        15.sp, renk = Color(0xFFA9B4C9), hiza = TextAlign.Center, modifier = Modifier.widthIn(max = 300.dp))
                }
            }
            Spacer(Modifier.weight(1f))
            AnaButon("Hemen başla", zemin = Color.White, yazi = Renk.siyah, onClick = basla)
            Spacer(Modifier.height(12.dp))
            Yazi("İnternetsiz çalışır. Hesap açman gerekmez.", 12.5.sp, renk = Color(0xFF7D889E), hiza = TextAlign.Center)
        }
    }
}

@Composable
fun KurulumEkrani(depo: Depo, geri: () -> Unit, bitti: () -> Unit) {
    var adim by remember { mutableIntStateOf(0) }
    var k by remember { mutableIntStateOf(0) }
    var h by remember { mutableIntStateOf(1) }
    val hedefler = listOf(Triple(20, "Rahat", "10 dakika · yoğun günler için"), Triple(50, "Dengeli", "25 dakika · çoğu kişi bunu seçiyor"), Triple(100, "Hırslı", "50 dakika · sınava az kaldıysa"))
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(20.dp, 16.dp, 20.dp, 0.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White).border(1.dp, Color(0xFFE2E2E5), CircleShape)
                .bas { if (adim > 0) adim-- else geri() }, contentAlignment = Alignment.Center) { PIkon(Ikon.geri, Renk.siyah, 20.dp) }
            Spacer(Modifier.width(12.dp))
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { i ->
                    val c by animateColorAsState(if (i <= adim) Renk.mavi else Color(0xFFE2E2E5), label = "c")
                    Box(Modifier.weight(1f).height(6.dp).clip(CircleShape).background(c))
                }
            }
            Spacer(Modifier.width(12.dp)); Yazi("${adim + 1} / 3", 13.sp, FontWeight.SemiBold, Renk.gri)
        }
        AnimatedContent(adim, Modifier.weight(1f), label = "adim", transitionSpec = {
            (fadeIn() + slideInHorizontally { it / 8 }) togetherWith fadeOut()
        }) { a ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp, 22.dp, 20.dp, 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (a) {
                    0 -> {
                        Yazi("Hangi kadroyu\nhedefliyorsun?", 27.sp, FontWeight.ExtraBold, satir = 32.sp)
                        Yazi("Planını buna göre kuracağız.", 14.5.sp, renk = Renk.gri)
                        KADROLAR.forEachIndexed { i, (ad, alan) -> SecimSatiri(ad, "$alan · önlisans", i == k) { k = i } }
                    }
                    1 -> {
                        Yazi("Günde ne kadar\nçalışabilirsin?", 27.sp, FontWeight.ExtraBold, satir = 32.sp)
                        Yazi("İstediğin zaman profilden değiştirirsin.", 14.5.sp, renk = Renk.gri)
                        hedefler.forEachIndexed { i, (n, ad, alt) ->
                            val sec = i == h
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(if (sec) Color(0xFFF3F7FF) else Color.White)
                                .border(2.dp, if (sec) Renk.mavi else Renk.cizgi, RoundedCornerShape(22.dp)).bas { h = i }.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Yazi("$n", 30.sp, FontWeight.ExtraBold, modifier = Modifier.width(64.dp))
                                Column(Modifier.weight(1f)) { Yazi(ad, 15.5.sp, FontWeight.Bold); Yazi(alt, 12.5.sp, renk = Renk.gri) }
                                if (i == 1) Yazi("ÖNERİLEN", 11.sp, FontWeight.ExtraBold, Renk.mavi)
                            }
                        }
                    }
                    else -> {
                        Yazi("Planın hazır", 27.sp, FontWeight.ExtraBold)
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Renk.lacivert).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Yazi("HEDEFİN", 12.sp, FontWeight.Bold, Renk.altin, aralik = 2.4.sp)
                            Yazi(KADROLAR[k].first, 22.sp, FontWeight.Bold, Color.White)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Günlük" to "${hedefler[h].first} soru", "Süre" to hedefler[h].third.substringBefore(" ·"), "Tekrar" to "1-3-7 gün").forEach { (a1, b1) ->
                                    Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = .07f)).padding(10.dp)) {
                                        Yazi(a1, 11.sp, renk = Color(0xFFA9B4C9)); Yazi(b1, 15.sp, FontWeight.Bold, Color.White)
                                    }
                                }
                            }
                        }
                        Kart {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                PIkon(Ikon.tekrar, Renk.mavi, 24.dp); Spacer(Modifier.width(12.dp))
                                Yazi("Yanlış yaptığın her soru yanlış defterine düşer. Düzeltene kadar karşına çıkar.", 14.sp)
                            }
                        }
                    }
                }
            }
        }
        Box(Modifier.padding(20.dp, 10.dp, 20.dp, 20.dp)) {
            AnaButon(if (adim == 2) "Çalışmaya başla" else "Devam", zemin = if (adim == 2) Renk.siyah else Renk.mavi) {
                if (adim < 2) adim++ else { depo.kurulumKaydet(k, hedefler[h].first); bitti() }
            }
        }
    }
}

@Composable
fun SecimSatiri(ad: String, alt: String, sec: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(if (sec) Color(0xFFF3F7FF) else Color.White)
        .border(2.dp, if (sec) Renk.mavi else Renk.cizgi, RoundedCornerShape(18.dp)).bas(onClick).padding(14.dp, 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Yazi(ad, 15.sp, FontWeight.Bold); Yazi(alt, 12.sp, renk = Renk.gri) }
        Box(Modifier.size(24.dp).clip(CircleShape).background(if (sec) Renk.mavi else Color.White)
            .border(2.dp, if (sec) Renk.mavi else Renk.cizgi, CircleShape), contentAlignment = Alignment.Center) {
            if (sec) PIkon(Ikon.onay, Color.White, 18.dp)
        }
    }
}
