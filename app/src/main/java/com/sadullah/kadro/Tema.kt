package com.sadullah.kadro

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Renk {
    val mavi = Color(0xFF0059FD)
    val maviAcik = Color(0xFFEEF3FF)
    val zemin = Color(0xFFF2F2F3)
    val siyah = Color(0xFF0A0A0A)
    val gri = Color(0xFF6B6B70)
    val cizgi = Color(0xFFE8E8EC)
    val lacivert = Color(0xFF0A1220)
    val altin = Color(0xFFE9B949)
    val yesil = Color(0xFF16A34A)
    val yesilAcik = Color(0xFFECFDF5)
    val kirmizi = Color(0xFFDC2626)
    val kirmiziAcik = Color(0xFFFEF2F2)
    val turuncu = Color(0xFFB45309)
    val turuncuAcik = Color(0xFFFFFBEB)
}

val Geist = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold),
    Font(R.font.geist_bold, FontWeight.Bold),
    Font(R.font.geist_bold, FontWeight.ExtraBold),
)

@Composable
fun Yazi(
    t: String, boy: TextUnit = 15.sp, kalin: FontWeight = FontWeight.Normal,
    renk: Color = Renk.siyah, modifier: Modifier = Modifier, satir: TextUnit = TextUnit.Unspecified,
    hiza: androidx.compose.ui.text.style.TextAlign? = null, aralik: TextUnit = TextUnit.Unspecified,
) {
    Text(
        t, modifier = modifier,
        style = TextStyle(fontFamily = Geist, fontSize = boy, fontWeight = kalin, color = renk,
            lineHeight = if (satir == TextUnit.Unspecified) boy * 1.4f else satir, letterSpacing = aralik),
        textAlign = hiza,
    )
}

private val ikonOnbellek = HashMap<IkonV, ImageVector>()

@Composable
fun PIkon(ikon: IkonV, renk: Color, boy: Dp = 22.dp, modifier: Modifier = Modifier) {
    val v = remember(ikon) {
        ikonOnbellek.getOrPut(ikon) {
            val b = ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = ikon.kutu, viewportHeight = ikon.kutu)
            ikon.dolgu.forEach { (d, soluk) -> b.addPath(pathData = addPathNodes(d), fill = SolidColor(Color.Black), fillAlpha = if (soluk) 0.2f else 1f) }
            ikon.cizgi.forEach { d ->
                b.addPath(pathData = addPathNodes(d), stroke = SolidColor(Color.Black), strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
            }
            b.build()
        }
    }
    Image(rememberVectorPainter(v), null, modifier.size(boy),
        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(renk))
}

@Composable
fun Resim(id: Int, boy: Dp, modifier: Modifier = Modifier) =
    Image(painterResource(id), null, modifier.size(boy))

/** Basınca hafifçe küçülen tıklanabilir alan */
fun Modifier.bas(onClick: () -> Unit): Modifier = composed {
    val ia = remember { MutableInteractionSource() }
    val p by ia.collectIsPressedAsState()
    val s by animateFloatAsState(if (p) 0.96f else 1f, spring(stiffness = 800f), label = "bas")
    this.scale(s).clickable(ia, null, onClick = onClick)
}

@Composable
fun AnaButon(t: String, modifier: Modifier = Modifier, zemin: Color = Renk.mavi, yazi: Color = Color.White,
             fircaZemin: Brush? = null, ok: Boolean = true, onClick: () -> Unit) {
    Row(
        modifier.fillMaxWidth().height(56.dp).clip(CircleShape)
            .then(if (fircaZemin != null) Modifier.background(fircaZemin) else Modifier.background(zemin))
            .bas(onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        Yazi(t, 16.sp, FontWeight.Bold, yazi)
        if (ok) { Spacer(Modifier.width(8.dp)); PIkon(Ikon.ok_sag, yazi, 18.dp) }
    }
}

@Composable
fun IkinciButon(t: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.fillMaxWidth().height(54.dp).clip(CircleShape).background(Color.White)
            .border(1.dp, Color(0xFFE2E2E5), CircleShape).bas(onClick),
        contentAlignment = Alignment.Center,
    ) { Yazi(t, 15.sp, FontWeight.Bold) }
}

@Composable
fun Kart(modifier: Modifier = Modifier, zemin: Color = Color.White, kenar: Color = Renk.cizgi,
         icerik: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(22.dp)).background(zemin).border(1.dp, kenar, RoundedCornerShape(22.dp)),
        content = icerik,
    )
}

@Composable
fun Ust(ust: String, baslik: String, geri: (() -> Unit)?, sag: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(20.dp, 16.dp, 20.dp, 10.dp), verticalAlignment = Alignment.CenterVertically) {
        if (geri != null) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White).border(1.dp, Color(0xFFE2E2E5), CircleShape).bas(geri),
                contentAlignment = Alignment.Center) { PIkon(Ikon.geri, Renk.siyah, 20.dp) }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            if (ust.isNotEmpty()) Yazi(ust, 12.sp, renk = Renk.gri)
            Yazi(baslik, 20.sp, FontWeight.Bold, satir = 24.sp)
        }
        sag()
    }
}

@Composable
fun Etiket(t: String, zemin: Color, renk: Color) {
    Box(Modifier.clip(CircleShape).background(zemin).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Yazi(t, 11.5.sp, FontWeight.Bold, renk)
    }
}
