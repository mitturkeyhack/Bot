# Kadro: devir dosyası

Bu dosya projeyi devralan kişinin (ya da sonraki Claude oturumunun) her şeyi baştan anlaması için yazıldı. Her büyük adımdan sonra güncellenir.

## Proje nedir?

**Kadro**, KPSS önlisans adayları için Android çalışma uygulaması. Hedef: para kazanan, premium hissi veren, hızlı bir uygulama. İleride aynı altyapı LGS ve YKS için kullanılacak.

- Sahibi: Sadullah Akça · Geliştirici adı: Erkam Yazılım
- Paket adı: `com.sadullah.kadro`
- Depo: `mitturkeyhack/Bot` (boş duran repo bu proje için kullanıldı; adı ileride "Kadro" yapılabilir)
- APK: her `main` gönderiminde GitHub Actions derler, emülatörde dener, sonra **Releases** sayfasına koyar.

## Çalışma kuralları (Sadullah'ın istekleri)

1. Kodlamadan önce tasarım gösterilir ve onaylanır.
2. APK, GitHub Releases'tan doğrudan indirme linki olarak verilir (Actions zip'i değil).
3. APK link verilmeden önce GitHub'da emülatörde açılıp denenir.
4. Gemini'ye verilecek görsel prompt'ları İngilizce, her biri tek başına eksiksiz yazılır.
5. Cevaplar Türkçe.

## Tasarım (onaylandı)

Tasarım dosyası Claude'da: "KPSS uygulaması tasarım" (52 ekran). Başlıca bölümler:

- Ana ekranlar: ana sayfa, soru, sonuç, premium, konu seçme, yanlış defteri, profil, ayarlar
- Yeni özellikler: Türkiye geneli deneme, konu kartı, yapay zekâ açıklama, düello, çıkmış sorular, akıllı tekrar, widget, puan hesaplayıcı
- Oyunlar: şehir bul, plaka, bölgeler, tarım ürünleri, komşu ülkeler, kronoloji, antlaşma eşleştir, kim söyledi, padişah kartları, cemiyetler, doğru mu yanlış mı
- Animasyonlu: Büyük Taarruz haritası, kutlama, seviye atlama, tanıtım, haftalık özet, ok atışı
- Her ders için öğrenme yolu: Tarih savaş haritası, Matematik adım adım, Türkçe paragraf avı, Coğrafya iklim dedektifi, Vatandaşlık devlet şeması, Güncel haftalık kartlar
- Eksik ekranlar: giriş, 3 adımlı kurulum, tam deneme soru haritası, premium kilit, boş durum, internet yok, bildirimler
- İkon sistemi: 3D (Fluent Emoji) sadece ders/ödül/kutlama; çift tonlu Phosphor özellik kartlarında; sade Phosphor gezinmede

**İkon seçimi (17.12.2026, Sadullah karşılaştırma tablosundan kendisi seçti):** ev, kitap, saat, kilit, ayar → Lucide; kupa, ateş → Tabler; zil → Phosphor duotone. Seçilmeyen diğer arayüz ikonları da Lucide'e geçirildi ki çizgi dili tek olsun. 3D Fluent simgeler (ders, rozet, kutlama) aynen duruyor. Kodda: `Ikon.kt`.

Renkler: mavi `#0059FD` ana renk, premium anlarda lacivert `#0A1220` + altın `#E9B949` (erkam-web sitesinden alındı). Yazı tipi Geist.

## Sürüm 1.0'da çalışanlar

| Ekran | Dosya | Durum |
|---|---|---|
| Giriş | `Giris.kt` | Çalışıyor. Hesap yok, "Hemen başla" ile girilir |
| 3 adımlı kurulum (kadro, günlük hedef, plan) | `Giris.kt` | Çalışıyor, telefona kaydediliyor |
| Ana sayfa (günlük hedef, seri, ders başarıları) | `Sekmeler.kt` | Çalışıyor |
| Soru çözme + açıklama + ok atışı kutlaması | `Test.kt` | Çalışıyor |
| Sonuç ekranı | `Test.kt` | Çalışıyor |
| Yanlış defteri (doğru yapana kadar kalır) + boş durum | `Sekmeler.kt` | Çalışıyor |
| Öğrenme yolu (6 ders) | `Sekmeler.kt` | Çalışıyor |
| Büyük Taarruz animasyonlu harita (5 aşama, gerçek arazi, asker figürleri, kamera) | `Taarruz.kt` | Çalışıyor, ekran yataya döner |
| Matematik adım adım, Türkçe paragraf avı, Coğrafya iklim, Vatandaşlık şema | `Yollar.kt` | Çalışıyor |
| Profil (istatistik, rozetler, günlük hedef, sıfırlama) | `Sekmeler.kt` | Çalışıyor |
| Premium kilit (Güncel bölümü) | `Test.kt` | "Çok yakında" olarak gösteriliyor, ödeme yok |

Veriler telefonda saklanır (`Veri.kt` → `Depo`, SharedPreferences). İnternet gerekmez.

## Soru bankası

`Veri.kt` içinde 31 örnek soru var (Tarih 8, Coğrafya 6, Vatandaşlık 6, Türkçe 5, Matematik 6). Hepsi özgün yazıldı, ÖSYM sorusu değil.

**Yayından önce bir öğretmenin bütün soruları kontrol etmesi gerekiyor.** Gerçek sürüm için binlerce soru lazım; bunlar ileride sunucudan (Supabase ya da PocketBase) indirilecek.

## Henüz yapılmayanlar (sıradaki işler)

1. Gerçek soru bankası ve öğretmen kontrolü
2. Hesap ve giriş (Google), ilerlemenin buluta yedeklenmesi
3. Premium ve ödeme (Google Play Billing), fiyat belirlenmeli
4. Tam deneme (120 soru, süre, soru haritası) ekranı
5. Türkiye geneli deneme, düello, sıralama (sunucu gerekir)
6. Harita oyunları (şehir bul, plaka, ürünler, komşular) ve tarih oyunları (kronoloji, eşleştir vb.)
7. Sakarya, İnönü, Çanakkale haritaları (Büyük Taarruz motoru aynen kullanılır, sadece `FAZLAR` verisi değişir)
8. Bildirimler (günlük hatırlatma), ana ekran widget'ı
9. Karanlık tema
10. Logo ve Play Store görselleri
11. Ses (top sesi, marş) ve tarih sahne sonu soruları
12. Büyük Taarruz: 5. Süvari Kolordusu'nun haritadaki yeri yaklaşık, kaynaktan kontrol edilmeli. Geniş telefonlarda (Pixel 6) süvari figürü alttaki zaman çizelgesinin arkasında kalıyor; kamera biraz yukarı alınmalı.

## Dosya yapısı

```
app/src/main/java/com/sadullah/kadro/
  MainActivity.kt   gezinme (Ekran türleri, geri tuşu)
  Tema.kt           renkler, Geist yazı tipi, ortak düğme/kart bileşenleri, Phosphor ikon çizici
  Ikon.kt           seçilen ikon seti (Lucide, Tabler, Phosphor zil)
  Veri.kt           dersler, soru bankası, kadrolar, kalıcı depo
  Giris.kt          logo, giriş, kurulum
  Sekmeler.kt       alt menü, ana sayfa, öğrenme yolu, yanlış defteri, profil
  Test.kt           soru çözme, ok atışı, sonuç, premium kilit
  Yollar.kt         matematik, paragraf, iklim, devlet şeması
  Taarruz.kt        Büyük Taarruz haritası ve özet
app/src/main/res/drawable-nodpi/  3D ikonlar, asker figürleri, yay kareleri, arazi
app/src/main/assets/iller.json    Batı Anadolu il sınırları
.github/workflows/build.yml       derle → emülatörde dene → Release
.github/test.sh                   emülatör test adımları (yazıya dokunarak)
```

## Lisanslar ve kaynaklar

- Ikonlar: Microsoft Fluent Emoji (MIT), Lucide (ISC), Tabler Icons (MIT), Phosphor Icons (MIT)
- Yazı tipi: Geist (SIL OFL, `GEIST-LICENSE.txt`)
- İl sınırları: turkey-map-react (MIT)
- Arazi: AWS Terrain Tiles / Mapzen yükseklik verisi
- Asker figürleri, yay kareleri, ürün fotoğrafları: Sadullah'ın Gemini ile ürettiği görseller

## İmza anahtarı

`app/kadro.jks` depoda duruyor (şifre `kadrokadro`). Bu sadece deneme sürümleri içindir. **Play Store'a yüklemeden önce yeni bir anahtar üretip gizli tutmak ve şifreyi GitHub Secrets'a (`KADRO_KS_PASS`) taşımak şart.**

## Değişiklik geçmişi

- **17 Aralık 2026 · ikon seti:** Arayüz ikonları Sadullah'ın seçtiği Lucide + Tabler + Phosphor zil karışımına çevrildi. Ana sayfadaki seri rozetinde Tabler ateş kullanılıyor.
- **17 Aralık 2026 · ikon seçimi:** Sadullah 8 seti karşılaştırıp seçti: Lucide (ev, kitap, saat, kilit, ayar), Tabler (kupa, ateş), Phosphor duotone (zil). Lucide ve Tabler çizgi ikonları `Ikon.kt`'de `cizgi = true` olarak, 24'lük kutuda 2 kalınlıkta çiziliyor. Seçilmeyen diğer ikonlar şimdilik Phosphor duotone. Öğren sekmesi artık kitap ikonu, seri rozeti Tabler ateş, profil istatistikleri kitap/kupa/ateş.
- **17 Aralık 2026 · 1.0.2 yayında:** https://github.com/mitturkeyhack/Bot/releases/download/v1.0.2/Kadro.apk (1,5 MB). Pixel 6 emülatöründe (Android 14) şu yol denendi: giriş → 3 adımlı kurulum → ana sayfa → soru çözme ve yanlış cevap → Büyük Taarruz (26 Ağustos ve 1 Eylül) → öğrenme yolu → matematik, paragraf, devlet şeması → yanlış defteri → profil. Çökme yok, 16 ekran görüntüsü Actions'taki `test-ekranlari` dosyasında.
- **17 Aralık 2026 · 1.0:** İlk kodlama. Tasarımdaki ana akış, öğrenme yolları ve Büyük Taarruz haritası Kotlin + Jetpack Compose ile yazıldı. GitHub Actions ile derleme, emülatör testi ve Release kuruldu.
