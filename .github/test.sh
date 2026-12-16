#!/bin/bash
# Kadro emülatör testi: ekrandaki yazıyı bulup ona dokunur, her adımda ekran görüntüsü alır.
set -u
PKG=com.sadullah.kadro
mkdir -p shots
n=0
shot() { n=$((n+1)); adb exec-out screencap -p > "shots/$(printf %02d $n)-$1.png"; }
dokun() {  # $1: ekrandaki yazı
  adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; adb pull /sdcard/u.xml u.xml >/dev/null 2>&1
  xy=$(python3 - "$1" <<'PY'
import re,sys
t=sys.argv[1]; x=open('u.xml',encoding='utf-8').read()
for m in re.finditer(r'<node [^>]*?text="([^"]*)"[^>]*?bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',x):
    if m.group(1)==t:
        a,b,c,d=map(int,m.groups()[1:]); print((a+c)//2,(b+d)//2); break
PY
)
  if [ -z "$xy" ]; then echo "BULUNAMADI: $1"; return 1; fi
  adb shell input tap $xy; sleep "${2:-2}"
}
adb install -r Kadro.apk
adb logcat -c
adb shell am start -n $PKG/.MainActivity; sleep 6; shot giris
dokun "Hemen başla" && shot kurulum-1
dokun "Devam" && shot kurulum-2
dokun "Devam" && shot kurulum-3
dokun "Çalışmaya başla" 3 && shot ana-sayfa
dokun "Güne başla" 3 && shot soru
dokun "A" 1 && shot cevap
sleep 2; dokun "Sonraki soru" && shot soru-2
adb shell input keyevent 4; sleep 2
dokun "Büyük Taarruz" 8 && shot harita-26-agustos
dokun "1 Eylül" 7 && shot harita-1-eylul
adb shell input keyevent 4; sleep 3
dokun "Öğren" && shot ogrenme-yolu
dokun "Adım adım çöz" && shot matematik
adb shell input keyevent 4; sleep 2
dokun "Paragraf avı" && dokun "Bu yüzden dilimizi korumak, geçmişimizi korumaktır." && shot paragraf
adb shell input keyevent 4; sleep 2
dokun "Devlet şeması" && shot vatandaslik
adb shell input keyevent 4; sleep 2
dokun "Yanlışlar" && shot yanlis-defteri
dokun "Profil" && shot profil
adb logcat -d > shots/logcat.txt
adb shell pidof $PKG > shots/pid.txt || echo "CALISMIYOR" > shots/pid.txt
if grep -q "FATAL EXCEPTION" shots/logcat.txt; then grep -A 40 "FATAL EXCEPTION" shots/logcat.txt; echo "COKME VAR"; exit 1; fi
echo "Test bitti, çökme yok."
