# Manuel Test Talimatı (Faz 0 Spike)

Bu depoda bağlı bir emulator/cihaz olmadan derleme (`./gradlew assembleDebug`) doğrulandı, ancak
`UsageStatsManager` davranışı ve pil tüketimi **gerçek bir cihazda** (tercihen fiziksel, emulator'de
kullanım istatistikleri bazen güvenilmez şekilde raporlanır) test edilmeli.

## 1. APK'yı Kur

```bash
./gradlew installDebug
```

veya `app/build/outputs/apk/debug/app-debug.apk` dosyasını cihaza elle kopyalayıp kur.

## 2. Kullanım Erişimi İznini Ver

1. Uygulamayı aç, alt navigasyondan **Odak** sekmesine geç.
2. "Kullanım Erişimi izni gerekli" mesajını göreceksin → **İzin ver** düğmesine dokun.
3. Açılan Ayarlar ekranında **FocusAssist**'i bul, kullanım erişimini AÇIK yap.
4. Geri tuşuyla uygulamaya dön, tekrar Odak sekmesine gir — artık "Odak modunu başlat" düğmesini
   görmelisin (izin AppOpsManager üzerinden kontrol ediliyor, bkz. `UsageAccessPermission.kt`).

## 3. Odak Modunu Başlat ve Bildirim Gecikmesini Ölç

1. **Odak modunu başlat**'a dokun. Bildirim çubuğunda düşük öncelikli, kalıcı "Odak modu aktif"
   bildirimini görmelisin (sesiz, şeffaf — kullanıcıyı rahatsız etmiyor).
2. Bir terminalden logcat'i izle:
   ```bash
   adb logcat -s FocusAssist/DistractionDetector:D FocusAssist/FocusMonitorService:D
   ```
3. Instagram, TikTok, YouTube gibi `DistractingApps.PACKAGE_NAMES` listesindeki bir uygulamayı aç
   (liste `service/DistractingApps.kt` içinde — cihazında bunlardan biri kurulu olmalı).
4. Birkaç saniye içinde:
   - Logcat'te `Dağıtıcı uygulama algılandı: <paket>, gecikme=XXXXms` satırını görmelisin.
   - Telefonda "Dikkatin dağılmış olabilir" başlıklı nazik bir bildirim gelmeli.
5. **Beklenen gecikme aralığı**: 0–3000ms (polling aralığı 3 saniye, bkz. README). Ortalama ~1500ms
   civarında olmalı. Loglanan `latencyMillis` değerlerini birkaç deneme için not al — bu, Faz 0
   spike'ının "kaç saniyede tepki" sorusunun somut cevabı.
6. **Odak modunu durdur**'a dokun, kalıcı bildirimin kaybolduğunu doğrula.

## 4. Pil Tüketimi Ölçümü (gerçek cihazda, elle yapılmalı)

Kod tarafında ölçüme hazır: her polling döngüsü `Log.v("FocusAssist/FocusMonitorService", "Polling
döngü süresi=...")` ile ne kadar sürdüğünü loglar. Ama gerçek pil yüzdesi etkisi için:

1. Cihazı %100 şarj et, Ayarlar > Pil'den "Pil kullanımı" geçmişini sıfırla/not al.
2. Odak modunu başlat, cihazı normal kullanarak (ekran açık, ara sıra dağıtıcı uygulamaları aç) **1
   saat** bekle.
3. Ayarlar > Pil > Pil kullanımı'ndan FocusAssist'in yüzde kaç tükettiğini not al.
4. Daha detaylı analiz istersen: `adb shell dumpsys batterystats` veya Battery Historian
   (https://github.com/google/battery-historian) kullanılabilir.
5. Bu sonucu `roadmap.md` → Risk Kayıt Defteri #2 satırına ve CLAUDE.md "Yeni Kararlar" bölümüne not
   düş. %5/saat üstü tüketim görülürse polling aralığını (`DEFAULT_POLLING_INTERVAL_MS`) büyütmeyi
   değerlendir.

## 5. Görev Listesi CRUD (Faz 1)

1. **Görevler** sekmesinde + düğmesiyle bir görev ekle, listede göründüğünü doğrula.
2. Checkbox'a dokunup tamamlandı işaretle — üstü çizili görünmeli, liste sırası değişmeli (tamamlanmamışlar üstte).
3. Silme ikonuna dokunup görevi sil, listeden kaybolduğunu doğrula.
4. Uygulamayı tamamen kapat/yeniden aç — görevlerin Room veritabanında kalıcı olduğunu doğrula.

## Bilinen Sınırlamalar (v1 spike)

- Dağıtıcı uygulama listesi sabit kodlanmış, kullanıcı tarafından düzenlenemiyor (Faz 3'te ele alınacak).
- Polling aralığı sabit 3sn, ayarlanamıyor (Faz 3'te UserPreferences'a taşınacak).
- Emulator'de `UsageStatsManager` olayları bazen gecikmeli/tutarsız gelebilir — mümkünse fiziksel cihazda test et.
