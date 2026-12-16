package com.sadullah.kadro

import android.app.Activity
import android.content.pm.ActivityInfo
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import kotlin.math.*

private typealias P = Pair<Float, Float>

private class OkV(val p: List<P>, val w: Float, val turk: Boolean)
private class Birlik(val x: Float, val y: Float, val ad: String, val turk: Boolean, val suvari: Boolean = false)
private class Faz(val tarih: String, val baslik: String, val metin: String, val soz: String?, val ok: List<OkV>,
                  val cephe: List<P>, val kurt: Set<String>, val nok: List<Triple<String, Float, Float>>,
                  val birlik: List<Birlik>, val topcu: List<P>, val kam: Triple<Float, Float, Float>)

private fun p(vararg v: Int): List<P> = v.toList().chunked(2).map { it[0].toFloat() to it[1].toFloat() }

private val FAZLAR = listOf(
    Faz("26 Ağustos", "Taarruz Kocatepe'den başlıyor", "Sabah 05.30'da topçu ateşiyle Büyük Taarruz başladı. Başkomutan Mustafa Kemal Paşa harekâtı Kocatepe'den yönetti.", null,
        listOf(OkV(p(300, 430, 284, 420, 268, 410, 254, 398), 5f, true), OkV(p(322, 384, 302, 376, 282, 378, 266, 382), 4.6f, true)),
        p(300, 316, 284, 344, 268, 376, 256, 406, 244, 436), emptySet(), listOf(Triple("Kocatepe", 262f, 410f)),
        listOf(Birlik(300f, 430f, "1. Ordu", true), Birlik(322f, 384f, "2. Ordu", true), Birlik(284f, 452f, "5. Süvari K.", true, true),
            Birlik(238f, 422f, "I. Kolordu", false), Birlik(228f, 388f, "II. Kolordu", false), Birlik(214f, 354f, "Yedek", false)),
        p(262, 414, 270, 398, 276, 376, 284, 356, 258, 428, 290, 340), Triple(258f, 388f, 1.95f)),
    Faz("30 Ağustos", "Başkomutanlık Meydan Muharebesi", "Yunan ordusunun ana gücü Dumlupınar'da kuşatılıp yok edildi. Bugün Zafer Bayramı olarak kutlanıyor.", null,
        listOf(OkV(p(254, 398, 242, 394, 230, 386, 222, 378), 4.4f, true), OkV(p(266, 382, 252, 372, 238, 368, 228, 370), 4.4f, true), OkV(p(224, 374, 206, 372, 186, 374, 166, 378), 3f, false)),
        p(298, 316, 272, 338, 248, 360, 232, 388, 232, 432), setOf("afyonkarahisar"), listOf(Triple("Dumlupınar", 232f, 378f)),
        listOf(Birlik(204f, 382f, "I. Kolordu", false)), emptyList(), Triple(242f, 384f, 1.95f)),
    Faz("1 Eylül", "Hedef Akdeniz", "Bozulan Yunan ordusu batıya çekiliyor. Türk ordusu iki kol hâlinde İzmir'e ve kuzeybatıya ilerliyor.", "\"Ordular! İlk hedefiniz Akdeniz'dir. İleri!\"",
        listOf(OkV(p(230, 382, 205, 392, 178, 388, 150, 392, 116, 388), 6f, true), OkV(p(236, 364, 224, 340, 214, 318, 202, 300), 5f, true),
            OkV(p(168, 382, 146, 378, 122, 384, 104, 382), 3f, false), OkV(p(196, 322, 176, 310, 154, 304, 136, 300), 3f, false)),
        p(262, 296, 224, 324, 186, 358, 168, 396, 176, 436), setOf("afyonkarahisar", "kutahya", "usak", "eskisehir"), emptyList(), emptyList(), emptyList(), Triple(188f, 356f, 1.45f)),
    Faz("9 Eylül", "İzmir kurtuldu", "Türk süvarileri İzmir'e girdi, bayrak Hükümet Konağı'na çekildi. Ege düşmandan temizlendi.", null,
        listOf(OkV(p(150, 392, 132, 388, 114, 388, 100, 386), 5f, true), OkV(p(202, 300, 194, 292, 184, 286, 174, 282), 4.4f, true)),
        p(214, 282, 178, 300, 142, 318, 120, 340), setOf("afyonkarahisar", "kutahya", "usak", "eskisehir", "manisa", "izmir", "aydin", "denizli", "bilecik"),
        listOf(Triple("İzmir", 94f, 386f)), emptyList(), emptyList(), Triple(160f, 360f, 1.5f)),
    Faz("18 Eylül", "Batı Anadolu özgür", "Erdek ve Bandırma'nın kurtuluşuyla Anadolu'da Yunan askeri kalmadı. 11 Ekim'de Mudanya Ateşkes Antlaşması imzalandı.", null,
        listOf(OkV(p(174, 282, 160, 286, 144, 292, 128, 294), 4.4f, true)), emptyList(),
        setOf("afyonkarahisar", "kutahya", "usak", "eskisehir", "manisa", "izmir", "aydin", "denizli", "bilecik", "bursa", "balikesir"),
        listOf(Triple("Bandırma", 126f, 290f)), emptyList(), emptyList(), Triple(178f, 332f, 1.35f)),
)
private val ISGAL = setOf("afyonkarahisar", "kutahya", "usak", "eskisehir", "manisa", "izmir", "aydin", "denizli", "bilecik", "bursa", "balikesir")
private val SEHIRLER = listOf("izmir", "manisa", "usak", "kutahya", "afyonkarahisar", "eskisehir", "bursa", "balikesir", "aydin", "denizli", "bilecik", "ankara")

private class Il(val id: String, val ad: String, val path: Path, val c: P)

// ---- ok geometrisi (Catmull-Rom, uçtan büyüyen sivri gövde) ----
private fun egri(P0: List<P>, n: Int): List<P> {
    val p = listOf(P0.first()) + P0 + listOf(P0.last()); val out = ArrayList<P>()
    for (i in 1 until p.size - 2) for (s in 0 until n) {
        val t = s.toFloat() / n; val t2 = t * t; val t3 = t2 * t
        fun k(j: Int): Float { val a = { q: P -> if (j == 0) q.first else q.second }
            return 0.5f * (2 * a(p[i]) + (-a(p[i - 1]) + a(p[i + 1])) * t + (2 * a(p[i - 1]) - 5 * a(p[i]) + 4 * a(p[i + 1]) - a(p[i + 2])) * t2 + (-a(p[i - 1]) + 3 * a(p[i]) - 3 * a(p[i + 1]) + a(p[i + 2])) * t3) }
        out.add(k(0) to k(1))
    }
    out.add(P0.last()); return out
}
private fun yol(q: List<P>): FloatArray { val d = FloatArray(q.size); for (i in 1 until q.size) d[i] = d[i - 1] + hypot(q[i].first - q[i - 1].first, q[i].second - q[i - 1].second); return d }
private fun kes(q: List<P>, t: Float): List<P> {
    val d = yol(q); val h = d.last() * t; val out = arrayListOf(q[0])
    for (i in 1 until q.size) { if (d[i] <= h) out.add(q[i]) else { val u = (h - d[i - 1]) / ((d[i] - d[i - 1]).takeIf { it != 0f } ?: 1f)
        out.add(q[i - 1].first + (q[i].first - q[i - 1].first) * u to q[i - 1].second + (q[i].second - q[i - 1].second) * u); break } }
    return out
}
private fun okYolu(P0: List<P>, W: Float, t: Float): Pair<Path, Path>? {
    val tam0 = egri(P0, 24); val tam = kes(tam0, max(.6f, 1 - 5 / yol(tam0).last()))
    val q = kes(tam, t); if (q.size < 2) return null
    val dq = yol(q); val Lq = dq.last(); if (Lq < 1) return null
    val bas = min(W * 2.1f, Lq * .5f); val govdeL = Lq - bas
    val sol = ArrayList<P>(); val sag = ArrayList<P>(); val orta = Path()
    for (i in q.indices) {
        if (dq[i] > govdeL) break
        val a = q[max(0, i - 1)]; val b = q[min(q.size - 1, i + 1)]
        val dx = b.first - a.first; val dy = b.second - a.second; val l = hypot(dx, dy).takeIf { it > 0 } ?: 1f
        val nx = -dy / l; val ny = dx / l
        val u = if (govdeL > 0) dq[i] / govdeL else 1f; val w = W / 2 * (.22f + .78f * u.pow(.7f))
        sol.add(q[i].first + nx * w to q[i].second + ny * w); sag.add(q[i].first - nx * w to q[i].second - ny * w)
        if (i == 0) orta.moveTo(q[i].first, q[i].second) else orta.lineTo(q[i].first, q[i].second)
    }
    val e = q.last(); val kq = kes(q, govdeL / Lq); val k = kq.last()
    val dx = e.first - k.first; val dy = e.second - k.second; val l = hypot(dx, dy).takeIf { it > 0 } ?: 1f
    val nx = -dy / l; val ny = dx / l; val hw = W * 1.1f
    if (sol.isEmpty()) { sol.add(k.first + nx * W / 2 to k.second + ny * W / 2); sag.add(k.first - nx * W / 2 to k.second - ny * W / 2) }
    val g = Path()
    sol.forEachIndexed { i, pt -> if (i == 0) g.moveTo(pt.first, pt.second) else g.lineTo(pt.first, pt.second) }
    g.lineTo(k.first + nx * W / 2, k.second + ny * W / 2); g.lineTo(k.first + nx * hw, k.second + ny * hw); g.lineTo(e.first, e.second)
    g.lineTo(k.first - nx * hw, k.second - ny * hw); g.lineTo(k.first - nx * W / 2, k.second - ny * W / 2)
    sag.asReversed().forEach { g.lineTo(it.first, it.second) }; g.close()
    return g to orta
}

private fun kubik(t: Float) = if (t < .5f) 4 * t * t * t else 1 - (-2 * t + 2).pow(3) / 2

@Composable
fun TaarruzEkrani(g: Gezgin) {
    val ctx = LocalContext.current
    DisposableEffect(Unit) {
        val a = ctx as? Activity; a?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose { a?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
    }
    val iller = remember {
        val j = JSONArray(ctx.assets.open("iller.json").bufferedReader().readText())
        (0 until j.length()).map { val o = j.getJSONObject(it); val c = o.getJSONArray("c")
            Il(o.getString("id"), o.getString("ad"), PathParser().parsePathString(o.getString("d")).toPath(), c.getDouble(0).toFloat() to c.getDouble(1).toFloat()) }
    }
    val arazi = ImageBitmap.imageResource(R.drawable.arazi)
    val askerT = ImageBitmap.imageResource(R.drawable.asker_turk)
    val askerY = ImageBitmap.imageResource(R.drawable.asker_yunan)
    val suvari = ImageBitmap.imageResource(R.drawable.asker_suvari)
    val tm = rememberTextMeasurer()
    val serif = FontFamily.Serif

    var f by remember { mutableIntStateOf(0) }
    var oyna by remember { mutableStateOf(false) }
    val t = remember { Animatable(0f) }
    val kx = remember { Animatable(FAZLAR[0].kam.first) }; val ky = remember { Animatable(FAZLAR[0].kam.second) }; val ks = remember { Animatable(FAZLAR[0].kam.third) }
    LaunchedEffect(f) {
        val k = FAZLAR[f].kam
        launch { kx.animateTo(k.first, tween(1600, easing = FastOutSlowInEasing)) }
        launch { ky.animateTo(k.second, tween(1600, easing = FastOutSlowInEasing)) }
        launch { ks.animateTo(k.third, tween(1600, easing = FastOutSlowInEasing)) }
        t.snapTo(0f); delay(900); t.animateTo(1f, tween(2800, easing = LinearEasing))
    }
    LaunchedEffect(oyna) { while (oyna) { delay(5200); if (f < 4) f++ else oyna = false } }
    val nabiz by rememberInfiniteTransition(label = "n").animateFloat(0f, 1f, infiniteRepeatable(tween(1600, easing = LinearEasing)), label = "n")

    Box(Modifier.fillMaxSize().background(Color(0xFF1B2433))) {
        Canvas(Modifier.fillMaxSize()) {
            val k = max(size.width / 844f, size.height / 390f)
            val ox = (size.width - 844f * k) / 2; val oy = (size.height - 390f * k) / 2
            val s = ks.value; val tx = 555f - kx.value * s; val ty = 195f - ky.value * s
            fun ekran(x: Float, y: Float) = Offset(ox + (tx + x * s) * k, oy + (ty + y * s) * k)
            val S = FAZLAR[f]
            withTransform({ translate(ox, oy); scale(k, k, Offset.Zero); translate(tx, ty); scale(s, s, Offset.Zero) }) {
                drawImage(arazi, dstOffset = IntOffset(0, 100), dstSize = IntSize(1100, 560))
                iller.forEach { il ->
                    if (il.id in ISGAL && il.id !in S.kurt) drawPath(il.path, Color(0x3D6E8CBE))
                    drawPath(il.path, Color(0x40000000), style = Stroke(.5f / s * 1.4f))
                }
                if (S.cephe.isNotEmpty()) {
                    val q = egri(S.cephe, 12).mapIndexed { i, a -> a.first + sin(i * .9f) * 1.6f + sin(i * .37f) * 2.2f to a.second }
                    fun bolge(dx: Float, c: Color) { val b = Path(); q.forEachIndexed { i, a -> if (i == 0) b.moveTo(a.first, a.second) else b.lineTo(a.first, a.second) }
                        b.lineTo(q.last().first + dx, q.last().second); b.lineTo(q.first().first + dx, q.first().second); b.close(); drawPath(b, c) }
                    bolge(90f, Color(0x1AD9383A)); bolge(-90f, Color(0x1F8FA3B8))
                    val cp = Path(); q.forEachIndexed { i, a -> if (i == 0) cp.moveTo(a.first, a.second) else cp.lineTo(a.first, a.second) }
                    drawPath(cp, Color(0x40E9C46A), style = Stroke(3f))
                    drawPath(cp, Color(0xFFE9C46A), style = Stroke(1.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f))))
                }
                // topçu parlamaları
                S.topcu.forEachIndexed { i, a -> val ph = (nabiz + i * .23f) % 1f
                    drawCircle(Color(0xFFFFC35A).copy(alpha = (1 - ph)), 1.3f, Offset(a.first, a.second))
                    drawCircle(Color(0xFFFFC35A).copy(alpha = (1 - ph) * .8f), 1f + ph * 5f, Offset(a.first, a.second), style = Stroke(.5f)) }
                // oklar
                FAZLAR.take(f + 1).forEachIndexed { fi, F2 -> F2.ok.forEachIndexed { i, o ->
                    val yeni = fi == f
                    val ti = if (yeni) ((t.value - i * .18f) / .72f).coerceIn(0f, 1f) else 1f
                    val ee = if (yeni) kubik(ti) else 1f
                    if (ee <= .002f) return@forEachIndexed
                    val (govde, orta) = okYolu(o.p, o.w, ee) ?: return@forEachIndexed
                    val op = if (yeni) 1f else if (o.turk) .5f else .28f
                    if (o.turk) {
                        drawPath(govde, Color(0xFFD9383A).copy(alpha = .3f * op), style = Stroke(3f))
                        drawPath(govde, Color(0xFFD9383A).copy(alpha = .9f * op))
                        drawPath(orta, Color.White.copy(alpha = .55f * op), style = Stroke(o.w * .16f, cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.2f, 3f), -nabiz * 10.4f * 3)))
                        if (yeni && ee > .99f) { val e = o.p.last(); drawCircle(Color(0xFFFF8A7A).copy(alpha = 1 - nabiz), 2f + nabiz * 10f, Offset(e.first, e.second), style = Stroke(.8f)) }
                    } else {
                        drawPath(govde, Color(0xFF8FA3B8).copy(alpha = .18f * op))
                        drawPath(govde, Color(0xFF8FA3B8).copy(alpha = .9f * op), style = Stroke(.9f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.4f, 1.6f))))
                    }
                } }
            }
            // şehir adları (ekran uzayında, sabit boyut)
            SEHIRLER.forEach { id -> val il = iller.firstOrNull { it.id == id } ?: return@forEach
                val e = ekran(il.c.first, il.c.second)
                drawCircle(Color(0xFFF2EAD6), 2.2f * k / 1.6f, e)
                val r = tm.measure(il.ad.uppercase(java.util.Locale("tr")), TextStyle(fontFamily = serif, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF2EAD6), letterSpacing = 1.4.sp,
                    shadow = Shadow(Color.Black, blurRadius = 6f)))
                val alt = id in setOf("afyonkarahisar", "usak", "izmir")
                drawText(r, topLeft = Offset(e.x - r.size.width / 2, if (alt) e.y + 5 else e.y - r.size.height - 4))
            }
            // birlikler
            S.birlik.forEach { b ->
                val e = ekran(b.x, b.y); val w = (if (b.suvari) 34f else 28f) * s * k * .55f
                drawOval(if (b.turk) Color(0xBFD9383A) else Color(0xB38FA3B8), Offset(e.x - w * .4f, e.y - w * .1f), Size(w * .8f, w * .22f))
                val img = if (!b.turk) askerY else if (b.suvari) suvari else askerT
                val dst = IntOffset((e.x - w / 2).toInt(), (e.y - w * .92f).toInt())
                if (b.turk) withTransform({ scale(-1f, 1f, Offset(e.x, e.y)) }) { drawImage(img, dstOffset = dst, dstSize = IntSize(w.toInt(), w.toInt())) }
                else drawImage(img, dstOffset = dst, dstSize = IntSize(w.toInt(), w.toInt()))
                val r = tm.measure(b.ad, TextStyle(fontFamily = Geist, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White, shadow = Shadow(Color.Black, blurRadius = 5f)))
                drawText(r, topLeft = Offset(e.x - r.size.width / 2, e.y + w * .14f))
            }
            // önemli noktalar
            S.nok.forEach { (ad, x, y) -> val e = ekran(x, y)
                drawCircle(Color(0xFFE9C46A).copy(alpha = 1 - nabiz), 4f + nabiz * 14f, e, style = Stroke(1.5f))
                drawCircle(Color(0xFFE9C46A), 4f, e)
                val r = tm.measure(ad, TextStyle(fontFamily = serif, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, color = Color(0xFFFFE7A8), shadow = Shadow(Color.Black, blurRadius = 8f)))
                drawText(r, topLeft = Offset(e.x - r.size.width / 2, e.y - r.size.height - 8))
            }
            drawRect(Brush.radialGradient(listOf(Color.Transparent, Color(0x8C0A0D12)), Offset(size.width / 2, size.height / 2), max(size.width, size.height) * .7f))
        }

        // üst çubuk
        Row(Modifier.fillMaxWidth().systemBarsPadding().padding(16.dp, 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xD112141C)).bas { g.geri() }, contentAlignment = Alignment.Center) { PIkon(Ikon.geri, Color.White, 20.dp) }
            Spacer(Modifier.width(12.dp))
            Yazi("BÜYÜK TAARRUZ · 1922", 12.sp, FontWeight.Bold, Color(0xFFE9C46A), aralik = 2.6.sp, modifier = Modifier.weight(1f))
            Lejant(Color(0xFFD9383A), "Türk ordusu"); Spacer(Modifier.width(6.dp)); Lejant(Color(0xFF8FA3B8), "Yunan ordusu", kesik = true)
        }
        // bilgi paneli
        val S = FAZLAR[f]
        AnimatedContent(f, Modifier.align(Alignment.CenterStart).systemBarsPadding().padding(start = 16.dp, top = 30.dp, bottom = 40.dp), label = "p",
            transitionSpec = { (fadeIn(tween(400)) + slideInHorizontally { -it / 6 }) togetherWith fadeOut(tween(200)) }) { fi ->
            val F = FAZLAR[fi]
            Column(Modifier.width(250.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xE60A0D12)).border(1.dp, Color(0x33E9C46A), RoundedCornerShape(20.dp)).padding(16.dp)) {
                Yazi(F.tarih, 26.sp, FontWeight.Bold, Color(0xFFF5EFE2), modifier = Modifier, satir = 30.sp)
                Box(Modifier.padding(vertical = 8.dp).fillMaxWidth().height(1.dp).background(Color(0x33E9C46A)))
                Yazi(F.baslik, 15.sp, FontWeight.Bold, Color.White)
                Spacer(Modifier.height(6.dp))
                Yazi(F.metin, 12.5.sp, renk = Color(0xFFC9C4B6), satir = 18.sp)
                if (F.soz != null) { Spacer(Modifier.height(8.dp)); Yazi(F.soz, 13.sp, FontWeight.SemiBold, Color(0xFFFFE7A8)) }
            }
        }
        // zaman çizelgesi
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().systemBarsPadding().padding(16.dp, 0.dp, 16.dp, 10.dp).clip(RoundedCornerShape(22.dp))
            .background(Color(0xE60A0D12)).padding(10.dp, 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFD9383A)).bas { if (f == 4 && !oyna) f = 0; oyna = !oyna }, contentAlignment = Alignment.Center) {
                PIkon(if (oyna) Ikon.durdur else Ikon.oynat, Color.White, 20.dp)
            }
            Spacer(Modifier.width(10.dp))
            FAZLAR.forEachIndexed { i, F ->
                Column(Modifier.weight(1f).bas { oyna = false; f = i }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(16.dp).clip(CircleShape).background(if (i <= f) Color(0xFFE9C46A) else Color.Transparent).border(2.dp, if (i <= f) Color(0xFFE9C46A) else Color(0x66FFFFFF), CircleShape))
                    Yazi(F.tarih, 11.sp, if (i == f) FontWeight.Bold else FontWeight.Normal, if (i == f) Color.White else Color(0xFF9A9480))
                }
            }
            Spacer(Modifier.width(8.dp))
            AnimatedVisibility(f == 4) {
                Box(Modifier.clip(CircleShape).background(Color(0xFFE9C46A)).bas { g.yerine(Ekran.TaarruzOzet) }.padding(14.dp, 10.dp)) {
                    Yazi("Sınavda çıkar", 13.sp, FontWeight.Bold, Color(0xFF2B1D02))
                }
            }
        }
    }
}

@Composable
private fun Lejant(c: Color, t: String, kesik: Boolean = false) {
    Row(Modifier.clip(CircleShape).background(Color(0xD112141C)).padding(10.dp, 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(16.dp, 6.dp)) {
            if (kesik) drawLine(c, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f)))
            else drawRoundRect(c, cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f))
        }
        Spacer(Modifier.width(6.dp)); Yazi(t, 11.5.sp, FontWeight.SemiBold, Color(0xFFF5EFE2))
    }
}

@Composable
fun TaarruzOzet(g: Gezgin) {
    val M = listOf("Başlangıç" to "26 Ağustos 1922, Kocatepe", "Belirleyici savaş" to "30 Ağustos, Başkomutanlık Meydan Muharebesi (Dumlupınar)",
        "Ünlü emir" to "\"Ordular! İlk hedefiniz Akdeniz'dir. İleri!\"", "Sonuç" to "9 Eylül 1922, İzmir'in kurtuluşu", "Ardından" to "11 Ekim 1922, Mudanya Ateşkes Antlaşması")
    Column(Modifier.fillMaxSize()) {
        Ust("Büyük Taarruz · bitti", "Sınavda çıkar", { g.geri() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Kart {
                M.forEachIndexed { i, (a, b) ->
                    Row(Modifier.padding(16.dp, 12.dp)) {
                        Box(Modifier.size(24.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFFEF2F2)), contentAlignment = Alignment.Center) { Yazi("${i + 1}", 12.sp, FontWeight.ExtraBold, Color(0xFFB91C1C)) }
                        Spacer(Modifier.width(12.dp))
                        Column { Yazi(a, 12.sp, renk = Renk.gri); Yazi(b, 14.5.sp, FontWeight.Bold) }
                    }
                    if (i < M.lastIndex) Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(1.dp).background(Color(0xFFF0F0F2)))
                }
            }
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Renk.turuncuAcik).padding(14.dp)) {
                Yazi("Karıştırma: Kocatepe yönetim yeri, Dumlupınar savaşın yeri. Soruların çoğu bu farkı ölçer.", 13.5.sp, renk = Color(0xFF78350F))
            }
        }
        Box(Modifier.padding(20.dp)) { AnaButon("Tarih testi çöz", zemin = Color(0xFFB91C1C)) { g.yerine(dersTesti(Ders.TARIH)) } }
    }
}
