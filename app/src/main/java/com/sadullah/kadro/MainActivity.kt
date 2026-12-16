package com.sadullah.kadro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

sealed interface Ekran {
    data object Giris : Ekran
    data object Kurulum : Ekran
    data object Ana : Ekran
    data object Ogren : Ekran
    data object Yanlislar : Ekran
    data object Profil : Ekran
    data class Test(val sorular: List<Int>, val baslik: String) : Ekran
    data class Sonuc(val dogru: Int, val toplam: Int, val baslik: String, val yanlisIds: List<Int>) : Ekran
    data object Taarruz : Ekran
    data object TaarruzOzet : Ekran
    data object MatAdim : Ekran
    data object Paragraf : Ekran
    data object Iklim : Ekran
    data object Sema : Ekran
    data class Kilit(val baslik: String, val alt: String) : Ekran
}

class Gezgin(ilk: Ekran) {
    val yigin = mutableStateListOf(ilk)
    val su: Ekran get() = yigin.last()
    fun git(e: Ekran) { yigin.add(e) }
    fun yerine(e: Ekran) { yigin.removeAt(yigin.lastIndex); yigin.add(e) }
    fun kok(e: Ekran) { yigin.clear(); yigin.add(e) }
    fun geri(): Boolean = if (yigin.size > 1) { yigin.removeAt(yigin.lastIndex); true } else false
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val depo = Depo(applicationContext)
        setContent {
            val g = remember { Gezgin(if (depo.kurulumBitti) Ekran.Ana else Ekran.Giris) }
            BackHandler(enabled = g.yigin.size > 1) { g.geri() }
            Box(Modifier.fillMaxSize().background(Renk.zemin)) {
                AnimatedContent(g.su, transitionSpec = {
                    (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 12 }) togetherWith fadeOut(tween(160))
                }, label = "ekran") { e ->
                    Box(Modifier.fillMaxSize().then(if (e is Ekran.Taarruz) Modifier else Modifier.systemBarsPadding())) {
                        when (e) {
                            Ekran.Giris -> GirisEkrani { g.git(Ekran.Kurulum) }
                            Ekran.Kurulum -> KurulumEkrani(depo, geri = { g.geri() }) { g.kok(Ekran.Ana) }
                            Ekran.Ana, Ekran.Ogren, Ekran.Yanlislar, Ekran.Profil -> SekmeliEkran(e, depo, g)
                            is Ekran.Test -> TestEkrani(e, depo, g)
                            is Ekran.Sonuc -> SonucEkrani(e, g)
                            Ekran.Taarruz -> TaarruzEkrani(g)
                            Ekran.TaarruzOzet -> TaarruzOzet(g)
                            Ekran.MatAdim -> MatAdimEkrani(g)
                            Ekran.Paragraf -> ParagrafEkrani(g)
                            Ekran.Iklim -> IklimEkrani(g)
                            Ekran.Sema -> SemaEkrani(g)
                            is Ekran.Kilit -> KilitEkrani(e, g)
                        }
                    }
                }
            }
        }
    }
}
