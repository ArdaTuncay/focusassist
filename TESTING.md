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

> **Not (Faz 3 sonrası)**: dağıtıcı uygulama listesi artık sabit değil — önce § 7.1'deki gibi en az
> bir uygulama seçmen gerekiyor, yoksa Odak ekranı uyarı gösterir ve hiçbir bildirim tetiklenmez.

1. § 7.1'i takip ederek en az bir dağıtıcı uygulama seç.
2. **Odak modunu başlat**'a dokun (görev seçmeden "Genel odaklanma" ile de başlayabilirsin).
   Bildirim çubuğunda düşük öncelikli, kalıcı "Odak modu aktif" bildirimini görmelisin (sesiz,
   şeffaf — kullanıcıyı rahatsız etmiyor).
3. Bir terminalden logcat'i izle:
   ```bash
   adb logcat -s FocusAssist/DistractionDetector:D FocusAssist/FocusMonitorService:D
   ```
4. Seçtiğin dağıtıcı uygulamalardan birini aç.
5. Birkaç saniye içinde:
   - Logcat'te `Dağıtıcı uygulama algılandı: <paket>, gecikme=XXXXms` satırını görmelisin.
   - Telefonda nazik bir müdahale bildirimi gelmeli (metin, § 7.2'deki ton ayarına göre değişir).
6. **Beklenen gecikme aralığı**: 0–3000ms (polling aralığı 3 saniye, bkz. README). Ortalama ~1500ms
   civarında olmalı. Loglanan `latencyMillis` değerlerini birkaç deneme için not al — bu, Faz 0
   spike'ının "kaç saniyede tepki" sorusunun somut cevabı.
7. **Odak modunu durdur**'a dokun, kalıcı bildirimin kaybolduğunu doğrula.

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

## 6. AI Görev Parçalama (Faz 2)

1. `local.properties`'e gerçek bir `anthropic.api.key` girmeden önce: **Görevler** sekmesinde bir
   göreve dokun (✨ "Adımlara böl" ikonu) — yükleniyor göstergesinden sonra 3-4 saniye içinde bir
   mikro adım listesi görmelisin, altında **"Çevrimdışı öneri"** etiketi (API anahtarı yok, doğrudan
   yerel kural motoru çalıştı — bu beklenen davranış).
2. Farklı görev metinleriyle dene: "mutfağı temizle" (temizlik şablonu), "hocaya e-posta yaz" (e-posta
   şablonu), "doktoru ara" (arama şablonu), "market alışverişi" (alışveriş şablonu), "vergi evrakı
   doldur" (evrak şablonu), "kozmik bilinç genişlet" gibi anlamsız bir şey (genel 3 adımlı varsayılan).
3. Aynı görevi (aynı metin, farklı büyük/küçük harf) tekrar aç — sonucun **anında** geldiğini
   doğrula (önbellekten geliyor, `adb logcat -s FocusAssist/TaskBreakdownRepository:D` sessiz kalmalı,
   ikinci seferde provider çağrısı olmamalı).
4. Gerçek bir bulut API anahtarı ekledikten sonra (README → "AI Görev Parçalama" bölümü — şu an
   aktif sağlayıcı **Gemini**, bkz. `data/remote/CloudProviderConfig.kt` → `ACTIVE_CLOUD_PROVIDER`):
   uygulamayı yeniden derleyip kur, önbelleği temizlemek için farklı/yeni bir görev metniyle
   "Adımlara böl"ü dene — etiketin **"Bulut önerisi"** olması ve adımların LLM'in ürettiği, şablon
   metinlerinden farklı, göreve özel adımlar olması beklenir.
5. Anahtar yanlış/geçersizse: hata mesajı GÖRÜLMEMELİ, sessizce "Çevrimdışı öneri"ye düşmeli —
   `adb logcat -s FocusAssist/TaskBreakdownRepository:W` ile gerçek nedeni (HTTP 401/429 vb.) gör.

### 6.1 Gerçek Gemini API anahtarıyla doğrulama (manuel — bu oturumda test EDİLEMEDİ, sahte HTTP yanıtlarıyla unit test edildi, bkz. `GeminiTaskBreakdownProviderTest`)

> **Güncelleme (2026-09-02)**: `local.properties`'e gerçek bir `gemini.api.key` girildi. Aşağıdaki
> manuel adımlara EK olarak, bu anahtara karşı GERÇEK API'yi çağıran otomatik enstrümantasyon
> testleri de yazıldı — bkz. § 6.2. Bu testler bu oturumda çalıştırılamadı (bağlı cihaz yok), sadece
> derlendiği doğrulandı; gerçek sonucu almak için § 6.2'deki komutu SEN çalıştırmalısın.

1. https://aistudio.google.com adresinden ücretsiz bir API anahtarı al.
2. `local.properties`'e `gemini.api.key=AIza...` ekle, `./gradlew installDebug`.
3. Önbellekte olmayan bir görev metniyle "Adımlara böl"ü dene: 3-4 saniye içinde **"Bulut önerisi"**
   etiketiyle göreve özel (şablon metinlerinden BELİRGİN şekilde farklı) mikro adımlar gelmeli.
4. `adb logcat -s FocusAssist/TaskBreakdownRepository:D` ile ilk seferde provider'ın çağrıldığını,
   aynı görevi tekrar açtığında (`:D` sessiz kalmalı) önbellekten geldiğini doğrula.
5. Anahtarı geçersiz bir değerle değiştirip tekrar dene: hata GÖRÜNMEMELİ, "Çevrimdışı öneri"ye
   sessizce düşmeli — `adb logcat -s FocusAssist/TaskBreakdownRepository:W` ile HTTP 401 gördüğünü
   doğrula.
6. Art arda birkaç farklı görevle hızlıca dene (ücretsiz katmanın dakika başı istek limitine
   yaklaşmak için) — bir HTTP 429 (rate limit) alırsan aynı şekilde sessizce yerel motora düşmeli,
   `parseSteps`'in bu senaryoyu unit testte doğruladığı gibi (bkz. `GeminiTaskBreakdownProviderTest`
   → "breakDown throws on HTTP 429 rate limit").
7. Claude'a geri dönmek istersen: `data/remote/CloudProviderConfig.kt` → `ACTIVE_CLOUD_PROVIDER`'ı
   `CloudProviderType.CLAUDE` yap, `local.properties`'e `anthropic.api.key` ekle, yeniden derle — bu
   adımların hepsi Claude için de (henüz hiç test edilmemiş olsa da) aynı şekilde geçerli.

### 6.2 Gemini Gerçek API Testleri (instrumented, ⚠️ MALİYETLİ — elle çalıştırılmalı, CI'a EKLEME)

İki enstrümantasyon testi sınıfı, mock/sahte YOK, `local.properties`'teki gerçek `gemini.api.key` ile
GERÇEK Gemini API'sine karşı çalışır. Her ikisi de `@RealApiTest` ile işaretli (bkz.
`RealApiTest.kt`) — sıradan bir "tüm testleri çalıştır" komutuyla karışmasınlar diye. **Bu oturumda
bağlı bir cihaz/emulator olmadığı için sadece YAZILDI ve `assembleDebugAndroidTest` ile DERLENDİĞİ
doğrulandı — gerçek sonucu almak için aşağıdaki komutları SEN, fiziksel cihazında çalıştırmalısın.**

**⚠️ MALİYET/KOTA UYARISI**: her çalıştırma Gemini ücretsiz katmanından toplam **3 gerçek ağ
çağrısı** yapar (2 başarılı + 1 kasıtlı geçersiz anahtarla başarısız çağrı). Ücretsiz katmanın günlük/
dakikalık kotasını tüketebilir — art arda çok sık çalıştırma. **Bu testler `.github/workflows/ci.yml`'e
EKLENMEMELİ** (zaten eklenmedi, CI hiç `connectedAndroidTest` çalıştırmıyor) — biri ileride
`connectedAndroidTest`'i CI'a eklerse şu argümanla bu sınıfları hariç tutması gerekir:
`-Pandroid.testInstrumentationRunnerArguments.notAnnotation=com.ardatuncay.focusassist.RealApiTest`.

**Çalıştırma** (cihaz bağlıyken, `local.properties`'te `gemini.api.key` doluyken):

```bash
# Sadece Gemini provider'ın gerçek API'ye karşı testleri (3 senaryo: kalite kontrolü, cache, geçersiz anahtar):
./gradlew connectedDebugAndroidTest --tests "*GeminiTaskBreakdownProviderRealApiTest*"

# Sadece UI-düzeyinde uçtan uca test (Görevler ekranından "Adımlara böl" → "Bulut önerisi" etiketi):
./gradlew connectedDebugAndroidTest --tests "*TaskBreakdownFlowRealApiUiTest*"

# İkisini birden:
./gradlew connectedDebugAndroidTest --tests "*RealApiTest*" --tests "*TaskBreakdownFlowRealApiUiTest*"
```

**Sonuçları nereden okuyacaksın**:
- Terminal çıktısı: `PASSED`/`FAILED` özet.
- HTML rapor: `app/build/reports/androidTests/connected/debug/index.html`
- XML (CI/otomasyon için): `app/build/outputs/androidTest-results/connected/debug/`

**Testler ne yapıyor** (`GeminiTaskBreakdownProviderRealApiTest`, `data/remote/gemini/`):
- `breakDown_returnsQualityMicroSteps_forRealisticTask`: "mutfağı temizle" görevini gerçek Gemini'ye
  gönderir, 3-8 adım geldiğini VE her adımın anlamlı uzunlukta (≥10 karakter), boş olmayan bir metin
  olduğunu doğrular (sadece format değil, gerçek bir kalite kontrolü).
- `repository_doesNotCallGeminiAgain_forSameTaskOnSecondRequest`: aynı görevi iki kez sorar (ikincisi
  farklı büyük/küçük harfle), bir sayaç-tutan provider sarmalayıcısıyla ikinci çağrının GERÇEKTEN
  API'ye gitmediğini (call count = 1) doğrular.
- `breakDown_withInvalidApiKey_fallsBackSilentlyToLocalProvider`: kasıtlı olarak geçersiz bir anahtar
  kullanır, hatanın kullanıcıya YANSIMADIĞINI, sonucun sessizce `BreakdownSource.LOCAL` olduğunu
  doğrular.

**UI testi ne yapıyor** (`TaskBreakdownFlowRealApiUiTest`, `ui/breakdown/`): gerçek
`FocusAssistApplication`/`FocusAssistNavHost`'u (MainActivity'yi değil, doğrudan) barındırır,
premium'u `FakeSubscriptionRepository.simulatePurchase` ile simüle eder (bulut çağrısı premium
gerektirir), Görevler ekranında benzersiz bir görev ekler, "Adımlara böl"e dokunur, ve sonuç
ekranında **gerçekten** "Bulut önerisi" etiketinin render edildiğini bekleyip doğrular. Test
sonunda oluşturduğu görevi siler ve premium/onboarding durumunu eski haline getirir — ama yine de
kendi (gerçek) cihazının Room veritabanına geçici olarak yazıyor, tamamen izole değil.

## 7. Dikkat Dağınıklığı Ajanı (Faz 3)

### 7.1 Dağıtıcı Uygulama Seçimi

1. **Ayarlar** sekmesine geç, **"Dağıtıcı uygulamaları yönet"**'e dokun.
2. Cihazdaki yüklü, launcher'ı olan uygulamaların (ikon + isim) listelendiğini doğrula. FocusAssist'in
   kendisinin listede OLMADIĞINI doğrula.
3. Birkaç uygulamayı (ör. Instagram, YouTube, TikTok — hangileri kuruluysa) işaretle.
4. Geri dön, uygulamayı tamamen kapat/yeniden aç, tekrar bu ekrana gir — seçimlerin kalıcı olduğunu
   (Room'da saklandığını) doğrula.

### 7.2 Nazik Müdahale Mesajı ve "Göreve dön" Aksiyonu

1. **Görevler** sekmesinde tamamlanmamış bir görev olduğundan emin ol (yoksa bir tane ekle).
2. **Odak** sekmesine geç, "Ne üzerinde çalışıyorsun?" açılır menüsünden o görevi seç, **Odak modunu
   başlat**'a dokun.
3. Seçili bir dağıtıcı uygulamayı aç. Gelen bildirimde:
   - Görev adının mesaj içinde geçtiğini doğrula (ör. "Instagram'a geçtin. '<görev adı>' seni
     bekliyor...").
   - Bildirime dokun (veya "Göreve dön" aksiyonuna dokun) — uygulamanın **Odak** sekmesini açması
     gerekiyor (uygulama arka plandaysa da, tamamen kapalıysa da).
4. **Odak modunu durdur**, sonra tekrar **hiçbir görev seçmeden** ("Genel odaklanma") başlat, bir
   dağıtıcı uygulama aç — bu sefer mesajın görev adı OLMADAN genel bir ifade kullandığını doğrula.
5. **Odak modunu durdurup** (aktif oturum yokken) bir dağıtıcı uygulama aç — HİÇBİR bildirim
   gelmemeli (roadmap.md gereksinimi: aktif oturum yoksa müdahale yok).

### 7.3 Ton ve Cooldown Ayarları

1. **Ayarlar** sekmesinde müdahale tonunu "Kısa ve net" veya "Esprili" olarak değiştir.
2. Odak modunu başlat, bir dağıtıcı uygulama aç — bildirim metninin değişen tona uygun olduğunu
   doğrula (bkz. `InterventionMessages.kt`).
3. Cooldown'ı "1 dakika" yap, aynı dağıtıcı uygulamayı arka arkaya birkaç kez aç/kapat (30sn içinde) —
   **sadece ilk seferde** bildirim gelmeli, sonrakiler cooldown dolana kadar sessiz kalmalı (throttle
   doğrulaması). 1 dakika sonra tekrar açtığında bildirim tekrar gelmeli.
4. "Dikkat dağınıklığı bildirimleri" anahtarını kapat, bir dağıtıcı uygulama aç — hiçbir bildirim
   gelmemeli (aktif oturum olsa bile).

## 8. Zamanlayıcı ve Guilt-Free Tasarım (Faz 4)

### 8.1 Görsel Zamanlayıcı ve Faz Geçişi

1. **Ayarlar** sekmesinde odak süresini kısa bir teste uygun olsun diye **5 dakika**, mola süresini
   **1 dakika** yap (kaydırıcıları sürükle).
2. **Odak** sekmesine geç, "5 dakikalık bir odak oturumu başlayacak" yazısını gördüğünü doğrula,
   **Odak modunu başlat**'a dokun.
3. Dairesel zamanlayıcının göründüğünü, ortasında geri sayımın (mm:ss) ve "Odaklanıyorsun" etiketinin
   olduğunu doğrula. Halkanın zamanla dolduğunu (birkaç saniye bekleyip tekrar bak) gözlemle.
4. 5 dakika bekle (veya süreyi test için 1dk'ya indirip tekrar dene) — süre dolunca:
   - Odak oturumunun otomatik bittiğini (kalıcı "Odak modu aktif" bildiriminin kaybolduğunu) doğrula.
   - Zamanlayıcının otomatik olarak **mola** fazına geçtiğini (halka rengi/etiket "Mola zamanı" olarak
     değişmeli, süre mola süresine sıfırlanmalı) doğrula.
5. Mola süresi de dolunca: **"Mola bitti"** başlıklı, nazik bir bildirim gelmeli (agresif bir alarm
   sesi/titreşim YOK) ve ekran otomatik olarak boşta (görev seçme) durumuna dönmeli. Uygulamanın
   kendiliğinden yeni bir odak oturumu BAŞLATMADIĞINI doğrula (guilt-free ilkesi: karar kullanıcıda).

### 8.2 Erken Durdurma ve Nötr Özet

1. Odak modunu tekrar başlat, birkaç saniye bekle, **Odak modunu durdur**'a dokun (süre dolmadan).
2. Çıkan diyalogda **"Oturumu bitirdin"** başlığını ve "X dakika odaklandın" metnini gördüğünü
   doğrula. "Erken bıraktın", "tamamlanmadı", "başarısız" gibi bir ifade OLMAMALI.
3. Mola fazındayken de "Molayı bitir" düğmesine dokunup molayı manuel bitirebildiğini doğrula (bu
   durumda özet diyaloğu görünmemeli — mola bir FocusSession değil).

### 8.3 Guilt-Free Görev Listesi

1. Bir görev ekle, sonra sistem saatini birkaç gün ileri alamayacağın için (emulator'de mümkünse
   `adb shell date` ile cihaz saatini 4 gün ileri al, gerçek cihazda dikkatli ol) ya da kodda
   `TaskStatusEvaluator.WAITING_THRESHOLD_MILLIS`'i geçici olarak küçültüp derleyerek test et.
2. 3 günden eski, tamamlanmamış bir görevin satırının hafif bir arka plan tonu aldığını ve altında
   **"Bu görev bekliyor"** yazdığını doğrula. Kırmızı renk, ünlem işareti, "kaçırdın"/"geciktin" gibi
   bir ifade KESİNLİKLE olmamalı.
3. Görevi tamamlandı işaretle — nötr "bekliyor" durumunun kaybolup normal tamamlandı görünümüne
   (üstü çizili) döndüğünü doğrula.

### 8.4 Mola Bildirimi Güvenilirlik Düzeltmesi (uygulama kapalıyken/süreç öldürüldüğünde)

Bu, Faz 4'ün bir güvenilirlik düzeltmesi — "Mola bitti" bildirimi artık WorkManager ile (kalıcı,
process/reboot'tan bağımsız) planlanıyor, sadece bellekteki ticker'a bağlı değil.

1. **Ayarlar**'da odak süresini **1 dakika**, mola süresini **1 dakika** yap (hızlı test için).
2. **Odak** sekmesinde bir oturum başlat.
3. **Hemen** (odak fazı daha bitmeden), uygulamayı son uygulamalar listesinden tamamen kapat (kaydırıp
   kapat — sadece ana ekrana dönme değil, süreci gerçekten öldür). Cihaz üreticine göre bu bazen
   "arka plan uygulamalarını sınırla" ayarını kapatmayı gerektirebilir.
4. Yaklaşık 2 dakika bekle (1dk odak + 1dk mola), uygulamayı **açmadan**: "Mola bitti" bildiriminin
   geldiğini doğrula. Bu, WorkManager işinin oturum BAŞLADIĞI anda (mola başladığında değil) toplam
   gecikmeyle kuyruğa alındığını doğruluyor — uygulama süreci hayatta olmasa bile çalışması gerekiyor.
5. Bildirime dokunmadan uygulamayı aç: zamanlayıcının **boşta** (görev seçme ekranı) durumda olduğunu,
   "sanki hâlâ mola sürüyormuş" gibi görünmediğini doğrula.
6. Aynı testi tekrarla ama bu sefer mola başlamadan (odak fazındayken) **Odak modunu durdur**'a dokun:
   birkaç dakika sonra HİÇBİR "Mola bitti" bildirimi gelmemeli (WorkManager işi iptal edilmiş olmalı).
7. Bir oturum başlat, uygulamayı **kapatmadan** arka plana al (ana ekrana dön, süreci öldürme), odak
   fazı bitene kadar bekle: zamanlayıcının otomatik olarak mola fazına geçtiğini (uygulamayı tekrar
   açtığında görebilirsin) doğrula, mola bitince tek bir "Mola bitti" bildirimi gelmeli (ÇİFT bildirim
   gelmemeli — hem bellekteki ticker hem WorkManager aynı anda tetiklenebileceği için bu önemli bir
   kontrol).
8. **Cihaz yeniden başlatma (reboot) senaryosu bu ortamda test EDİLEMEDİ** — WorkManager'ın kalıcı işleri
   dokümantasyonuna göre reboot sonrası da hayatta kalması gerekiyor (kütüphanenin kendi manifest'i bunu
   otomatik halleder, ek bir izin/kod gerekmez), ama bunu gerçek bir cihazda fiilen doğrulaman gerekiyor:
   mola başlat, hemen cihazı yeniden başlat, bildirim yine de gelsin mi diye bekle.

## 9. Monetizasyon Akışı ve Onboarding (Faz 5)

Gerçek bir RevenueCat anahtarı olmadan (bkz. README "Play Console Kurulumu") uygulama otomatik olarak
`FakeSubscriptionRepository`'yi kullanır — bu, gerçek bir satın alma ekranı olmadan TÜM akışı uçtan
uca test etmeni sağlıyor (Play Billing'e hiç dokunmuyor, sahte).

### 9.1 Onboarding ve "Aha Momenti"

1. Uygulamayı **ilk kez** kur (veya Ayarlar'da geliştirici seçeneklerinden "Uygulama verilerini sil"
   ile sıfırla) ve aç — doğrudan onboarding karşılama ekranına düşmelisin (alt navigasyon çubuğu
   GÖRÜNMEMELİ).
2. "Devam et" — ikinci ekranda bir görev yaz (ör. "mutfağı temizle"), "Adımlara böl"e dokun. Birkaç
   saniye içinde mikro adımların göründüğünü doğrula (2 dakikadan kısa sürede "aha momenti" — roadmap.md
   gereksinimi). "Devam et"e dokun.
3. Üçüncü ekranda **hiçbir zorla paywall görünmemeli** — "Premium'a göz at" ve "Uygulamaya başla" (Atla)
   seçenekleri eşit ağırlıkta sunulmalı, ikisi de kolayca erişilebilir olmalı.
4. "Uygulamaya başla"ya dokun — Görevler sekmesine düşmelisin, alt navigasyon çubuğu artık görünür
   olmalı, ve 2. adımda yazdığın görevin listede olduğunu doğrula (demo görev otomatik kaydediliyor).
5. Uygulamayı tamamen kapat/yeniden aç — onboarding'in TEKRAR GÖRÜNMEDİĞİNİ doğrula (kalıcı
   `hasCompletedOnboarding` bayrağı, Room).

### 9.2 Paywall ve Sahte Satın Alma

1. **Görevler** sekmesinde yeni bir görev üzerinde "Adımlara böl"e dokun (onboarding'de kullanmadığın
   bir metin) — sonucun altında "Çevrimdışı öneri" etiketiyle birlikte nazik bir **"Premium'a göz at"**
   ipucu görünmeli (zorunlu bir dialog DEĞİL, listenin altında sakin bir satır).
2. İpucuna dokun — Paywall ekranı açılmalı. Doğrula: agresif bir geri sayım/FOMO YOK, yıllık ($49.99,
   "7 gün ücretsiz dene" ibaresiyle) ve ömür boyu ($89.99) seçenekleri, "Satın Alımları Geri Yükle"
   düğmesi, otomatik yenilenme/iptal metni, sağ üstte kolay bir "Kapat" (X) düğmesi.
3. Ekranın altında **"Test modu"** etiketli bir anahtar görmelisin (sadece gerçek RevenueCat anahtarı
   yokken görünür) — açık konuma getir, `SubscriptionStatus`'ın Premium'a döndüğünü, Paywall'ın
   otomatik kapandığını doğrula.
4. **Ayarlar** sekmesine geç — "Abonelik" bölümünün artık "Premium" gösterdiğini doğrula.
5. Aynı (veya yeni) bir görevde "Adımlara böl"e tekrar dokun — artık **hiçbir upsell ipucu
   görünmemeli** (zaten premium).
6. Ayarlar'da test modu anahtarını kapatıp tekrar Paywall'a git, "Yıllık" veya "Ömür boyu" düğmesine
   dokun (test modunda gerçek bir satın alma UI'ı açılmaz, doğrudan başarı simüle edilir) — aynı
   sonucu (Premium'a geçiş) doğrula.

### 9.3 Gerçek RevenueCat Anahtarı Eklendiğinde (bu oturumda test EDİLEMEDİ)

`local.properties`'e gerçek bir `revenuecat.api.key` eklendiğinde:

1. Play Console'da README'deki adımları takip ederek yıllık (7 günlük deneme fazlı) ve ömür boyu
   ürünleri oluşturup RevenueCat'te bir Offering'e `annual`/`lifetime` paket türleriyle bağla.
2. Paywall'daki "Test modu" anahtarının artık GÖRÜNMEDİĞİNİ doğrula (gerçek `RevenueCatSubscriptionRepository`
   kullanılıyor demektir).
3. Gerçek bir satın alma dene (test/sandbox hesabıyla) — Play Billing'in kendi native ekranının
   açıldığını, 7 günlük deneme koşullarının doğru göründüğünü doğrula.
4. "Satın Alımları Geri Yükle"yi başka bir cihazda/hesapta dene.
5. Paywall'daki sabit fiyat metinlerini (`PLACEHOLDER_ANNUAL_PRICE`/`PLACEHOLDER_LIFETIME_PRICE`,
   `ui/paywall/PaywallScreen.kt`) gerçek `StoreProduct.price.formatted` değerleriyle değiştirmeyi
   değerlendir (yerel para birimine göre doğru gösterim için) — bkz. CLAUDE.md Faz 5 notu.

## Bilinen Sınırlamalar (v1 spike)

- Polling aralığı sabit 3sn, bilinçli olarak değiştirilmedi (bkz. CLAUDE.md "Bekleyen Kararlar" —
  fiziksel cihaz testi sonucuna göre gözden geçirilecek).
- Emulator'de `UsageStatsManager` olayları bazen gecikmeli/tutarsız gelebilir — mümkünse fiziksel cihazda test et.
- `ClaudeTaskBreakdownProvider` bu geliştirme oturumunda gerçek bir API anahtarıyla hiç test edilmedi (bkz. CLAUDE.md Faz 2 notları). İlk denemede beklenmedik bir hata alırsan `parseSteps` fonksiyonundaki JSON çıkarma mantığını kontrol et. **Not (2026-09-02)**: şu an aktif sağlayıcı bu değil, `GeminiTaskBreakdownProvider` (bkz. § 6.1 ve CLAUDE.md "Yeni Kararlar") — Claude'un kendisi hâlâ hiç test edilmedi, sadece devre dışı.
- `FocusViewModel`, "odak modu aktif mi" durumunu sadece Room'daki açık bir `FocusSession` satırı olup olmadığına bakarak belirliyor — gerçek `FocusMonitorService`'in çalışıp çalışmadığını değil. Uygulama işlemi (process) servis çalışırken sistem tarafından öldürülürse UI "aktif" göstermeye devam edebilir ama bildirim gelmeyebilir. v1 spike için kabul edilebilir bir sınırlama; gerçek cihazda uzun süreli testte bu senaryoya dikkat et.
- Faz 3'ün "Göreve dön" aksiyonu `FLAG_ACTIVITY_NEW_TASK/CLEAR_TOP` ile MainActivity'yi açıyor; bazı OEM'lerin agresif arka plan kısıtlamalarında (ör. bazı Xiaomi/Huawei cihazları) davranış farklı olabilir — test ederken not al.
- Faz 5: gerçek RevenueCat/Play Billing akışı (deneme başlatma, gerçek fiyatlar, sandbox satın alma) bu oturumda hiç test EDİLEMEDİ — gerçek anahtar/ürünler yok. `FakeSubscriptionRepository` ile tüm UI akışı (paywall, entitlement gating, ayarlar) doğrulandı ama gerçek Play Billing entegrasyonu (`RevenueCatSubscriptionRepository`) sadece kod incelemesiyle doğru olduğu düşünülüyor, çalıştırılarak doğrulanmadı.
- Paywall'daki fiyatlar ($49.99/$89.99) sabit metin — gerçek RevenueCat ürünlerinden dinamik olarak çekilmiyor (bkz. CLAUDE.md Faz 5 notu, `ui/paywall/PaywallScreen.kt`'teki TODO).
- ~~Faz 4'teki mola zamanlayıcısı bir foreground service DEĞİL...~~ **ÇÖZÜLDÜ** (bkz. CLAUDE.md "Yeni Kararlar" — WorkManager güvenilirlik düzeltmesi): "Mola bitti" bildirimi artık `BreakOverWorker` (WorkManager) ile, oturum başladığı anda (odak+mola gecikmesiyle) kuyruğa alınıyor — uygulama süreci mola sırasında öldürülse bile bildirim gelir. Görsel zamanlayıcı UI'ı hâlâ bellekte tutuluyor ama artık Room'daki `timer_state` tablosundan yeniden kurulabiliyor (bkz. TESTING.md § 8.4).
- `TaskUiStatus.WAITING` eşiği (3 gün) Task'ın bir bitiş tarihi olmadığı için "oluşturulma zamanına göre" hesaplanıyor — gerçek bir "kaçırılmış görev" kavramı değil, sadece "bir süredir listede duran görev" için nötr bir görsel ipucu. Gerçek bir due-date özelliği eklenirse bu mantık gözden geçirilmeli.

## Otomatik Test Sonuçları (fiziksel cihaz, otonom oturum, 2026-09-02)

Cihaz: vivo V2247 (Android, USB üzerinden adb). Amaç: CLAUDE.md "Bekleyen Kararlar"daki 5 riskten
4'ünü (RevenueCat hariç — gerçek hesap gerektiriyor) mümkün olduğunca adb ile otomatik test etmek.
Kullanım erişimi izni `adb shell appops set com.ardatuncay.focusassist android:get_usage_stats allow`
ile, bildirim izni ise (aşağıda anlatılan bug düzeltildikten sonra) uygulamanın kendi çalışma zamanı
isteğiyle verildi.

### Test sırasında bulunan ve düzeltilen 3 gerçek hata

Bunlar CLAUDE.md'nin 4 "Bekleyen Karar"ından FARKLI, bu oturumda cihazda test edilirken keşfedilen
yeni sorunlar. Küçük/güvenli düzeltmeler oldukları ve atanan testleri tamamlamayı doğrudan
engelledikleri için otonom olarak düzeltildi (bkz. CLAUDE.md "Yeni Kararlar"):

1. **`SettingsScreen`'de scroll yoktu** — `Column`'a `verticalScroll` modifier'ı eklenmemişti. Bu
   cihazın çözünürlüğünde süre kaydırıcıları ve "Dağıtıcı uygulamaları yönet" satırı ekranın altında
   kalıp HİÇBİR ŞEKİLDE erişilemiyordu (dokunma/scroll işe yaramıyordu, uiautomator dump'ında bu
   elemanlar ağaçta bile yoktu). Dağıtıcı uygulama seçmeden GÖREV 2/3 test edilemezdi. **Düzeltildi.**
2. **`POST_NOTIFICATIONS` (Android 13+) hiç istenmiyordu** — `adb shell dumpsys package` ile
   `granted=false` olduğu doğrulandı; `dumpsys notification` uygulamanın TÜM bildirimlerinin
   `importance=NONE` ile OS seviyesinde engellendiğini gösterdi. Yani gerçek bir kullanıcı hiçbir
   dikkat dağınıklığı hatırlatması, "Odak modu aktif" veya "Mola bitti" bildirimi HİÇ GÖRMÜYORDU. v1
   spike'ında bu iznin isteneceği bir kod yolu yoktu. `MainActivity`'ye launch-time bir
   `ActivityResultContracts.RequestPermission()` isteği eklendi (SDK ≥ 33 ile sınırlı). **Düzeltildi.**
3. **`FocusViewModel.restoreTimerIfNeeded()` FOCUS fazında `FocusMonitorService`'i yeniden
   başlatmıyordu** — process öldürülüp (ör. reinstall, OEM arka plan kısıtlaması, crash) yeniden
   açıldığında, zamanlayıcı UI'da "izleniyor"/geri sayım aktif görünmeye devam ediyordu ama
   `adb shell dumpsys activity services` gerçek `FocusMonitorService`'in ÇALIŞMADIĞINI gösterdi —
   yani dikkat dağınıklığı algılama kullanıcıya hiçbir belirti verilmeden sessizce duruyordu. Bu,
   CLAUDE.md'nin "Bekleyen Karar #3"ünün (isMonitoring gerçek servis durumunu değil kayıtlı bir
   bayrağı okuyor) somut ve ciddi bir tezahürü. FOCUS fazında restore edilirken artık
   `FocusMonitorService.start()` + `_isMonitoring.value = true` çağrılıyor. **Düzeltildi ve
   doğrulandı** (reinstall sonrası `dumpsys activity services` artık `isForeground=true` gösteriyor).

### GÖREV 1 — Debug hızlı test modu

`domain/timer/QuickTestMode.kt` (BuildConfig.DEBUG-gated, release'de her zaman no-op) +
`app/src/debug/java/.../debug/QuickTestModeReceiver.kt` + `app/src/debug/AndroidManifest.xml`
(SADECE debug kaynak setinde — release manifest'inde bu bileşen hiç yok, hem taze `assembleDebug`
hem taze `assembleRelease` sonrası merge edilmiş manifestler karşılaştırılarak doğrulandı).

```bash
adb shell am broadcast -a com.ardatuncay.focusassist.debug.ENABLE_QUICK_TEST \
  --es focus_seconds 30 --es break_seconds 30 -p com.ardatuncay.focusassist
adb shell am broadcast -a com.ardatuncay.focusassist.debug.DISABLE_QUICK_TEST \
  -p com.ardatuncay.focusassist
```

Sonuç: **ÇALIŞTI.** Broadcast sonrası "Odak modunu başlat"a dokunulduğunda zamanlayıcı 25:00 yerine
0:30'dan geri saymaya başladı.

### GÖREV 2 — Dağıtıcı uygulama / gecikme testi

Dağıtıcı olarak WhatsApp, Chrome ve YouTube seçildi (X/Twitter denendi ama uygulama açılışta giriş
ekranına düşüyor — adb ile otomatik ilerletilemedi, gerçek kimlik bilgisi gerektiriyor; Chrome ile
değiştirildi). `DistractionDetector`'ın kendi logladığı `gecikme=` değerleri:

| Uygulama | Gecikme | event→detected (epoch ms) |
|---|---|---|
| com.whatsapp | **1067ms** | 1788298240033 → 1788298241100 |
| com.google.android.youtube | **2684ms** | 1788298727553 → 1788298730237 |
| com.android.chrome | **885ms** | 1788298747544 → 1788298748429 |

Ortalama ≈1545ms — TESTING.md §3'ün öngördüğü "~1500ms civarı" tahminiyle örtüşüyor, hepsi beklenen
0–3000ms aralığında (3sn polling). **Bu veriye göre polling aralığını 3sn'de tutma kararı doğrulandı
— 8-10sn'ye çıkarmayı gerektiren kötü bir sonuç yok** (bkz. aşağıda "Bekleyen Kararlar" notu).

Nazik müdahale bildirimi (POST_NOTIFICATIONS düzeltmesinden sonra) `dumpsys notification` ile
gerçekten sisteme post edildiği doğrulandı — bkz. `docs/test-evidence/gorev2-nudge-bildirimi-arka-plan.png`.

### GÖREV 3 — Mola bildirimi testi

Hızlı test modu (30sn/30sn) ile iki farklı kill senaryosu denendi:

- **`adb shell am force-stop`** (görevde açıkça istenen komut): FOCUS fazının 12.4. saniyesinde
  çalıştırıldı, 90 saniye boyunca (Monitor ile) `dumpsys notification` polling edildi — **bildirim HİÇ
  GELMEDİ.** `dumpsys jobscheduler` force-stop sonrası uygulamanın hiçbir bekleyen işi olmadığını
  gösterdi. **Sebep, bir uygulama hatası değil**: `force-stop` uygulamayı Android'in "durdurulmuş
  durum"una sokuyor, bu durumda sistem uygulama tekrar elle açılana kadar TÜM zamanlanmış
  JobScheduler/WorkManager işlerini iptal ediyor/engelliyor (dokümante edilmiş platform davranışı).
  Bu, TESTING.md §8.4'ün asıl hedeflediği "görev listesinden kaydırarak kapatma" senaryosundan daha
  sert bir test.
- **Ek/karşılaştırmalı test — `adb shell run-as com.ardatuncay.focusassist kill -9 <pid>`**
  (force-stop DEĞİL, gerçek bir OS-seviyesi süreç ölümü, "durdurulmuş durum"a sokmuyor — kaydırarak
  kapatma/OOM-kill'e daha yakın): aynı şekilde FOCUS fazının başında çalıştırıldı, **~45 saniye içinde
  "Mola bitti" bildirimi doğru şekilde geldi** (guilt-free metin: "Hazır olduğunda tekrar odaklanmaya
  başlayabilirsin"). Bkz. `docs/test-evidence/gorev3-mola-bitti-bildirimi.png` (bildirim gölgesi
  ekran görüntüsü). **Bu, Faz 4'teki WorkManager güvenilirlik düzeltmesinin gerçek bir süreç
  ölümünde çalıştığını doğruluyor** — sadece `force-stop`'un kendine özgü, WorkManager'ın
  tasarım gereği hayatta kalamayacağı bir OS kısıtlaması var.

Erken durdurma özeti bu oturumda birkaç kez tekrar gözlemlendi: "Oturumu bitirdin" / "X dakika
odaklandın" — suçlayıcı/olumsuz bir ifade yok, tutarlı.

### GÖREV 4 — Servis durumu / isMonitoring doğruluğu

- Aktif bir odak oturumunda `adb shell dumpsys activity services | grep -i focus` servisin
  `isForeground=true` ile gerçekten çalıştığını doğruladı (temel doğruluk kontrolü, GEÇTİ).
- **Sadece servisi (Activity/process'i öldürmeden) dıştan durdurmayı denedim** — bu, "Bekleyen Karar
  #3"ün en dar/spesifik senaryosunu (servis tek başına ölür, UI hayatta kalır) izole test etmek
  içindi: `adb shell am stopservice -n .../.service.FocusMonitorService` → **"Error stopping
  service"** ile başarısız oldu (servis `exported="false"`, shell/adb dışarıdan bileşeni
  hedefleyemiyor — beklenen bir Android güvenlik kısıtlaması, uygulama hatası değil).
  `adb shell am kill <pkg>` de etkisiz kaldı (foreground service'i olan bir process `am kill`'in
  hedefi olamıyor, sadece cached/arka plan process'leri öldürüyor). **Sonuç: bu dar senaryo adb ile
  (root olmadan) tekrar üretilemedi** — Activity ve Service varsayılan olarak aynı process'i
  paylaştığı için, birini öldürmeden diğerini öldürmek platform seviyesinde mümkün değil.
- Ancak bu endişenin daha geniş ve gerçek dünyada çok daha olası tezahürü (tüm process ölümü sonrası
  UI'ın yanıltıcı "izleniyor" göstermesi) GÖREV 3 sırasında bulundu ve düzeltildi (yukarıdaki "3
  gerçek hata" bölümüne bakın). CLAUDE.md'nin orijinal mimari notu ("isMonitoring kayıtlı bir
  bayrağı okuyor, canlı servis durumunu değil") hâlâ teknik olarak doğru ama artık en tehlikeli
  somut sonucu (process ölümünden sonra sessizce duran izleme) giderildi.

### GÖREV 5 — Pil (kısa versiyon)

**Sonuç GÜVENİLİR DEĞİL** — adb erişimi için cihaz USB'ye bağlı kalmak zorundaydı ve
`adb shell dumpsys battery` boyunca `USB powered: true` gösterdi; pil yüzdesi 10 dakikalık pencerede
**%96'dan %97'ye ÇIKTI** (şarj oluyordu, tüketim değil). Yüzde bazlı bir sonuç bu yüzden anlamsız.
`dumpsys batterystats --reset` çalıştırıldığında `Security exception: Package android does not
belong to 2000` uyarısı çıktı (bazı OEM ROM'larında görülen zararsız bir mesaj, reset'in resettable
sayaçlar için uygulanıp uygulanmadığı tam doğrulanamadı).

Elde edilebilen tek anlamlı sinyal: `FocusMonitorService` ~10 dakika boyunca kesintisiz çalıştı,
`dumpsys batterystats` çıktısında `Starts: 1, launches: 1` (yeniden başlama/çökme yok) ve anormal bir
wakelock süresi gözlenmedi — kaba bir stabilite göstergesi ama pil tüketimi hakkında bir şey
söylemiyor. **Gerçek bir pil ölçümü için cihazın adb sırasında kablosuz (TCP/IP) bağlı olması veya
kullanıcının TESTING.md §4'teki 1 saatlik manuel testi kabloyu çıkararak yapması gerekiyor — bu
otomatik oturumda yapılamadı.**

### Kanıt dosyaları

- `docs/test-evidence/gorev2-nudge-bildirimi-arka-plan.png`
- `docs/test-evidence/gorev3-mola-bitti-bildirimi.png`

## Görünüm (Açık/Koyu) tema seçici — fiziksel cihaz testi (otonom oturum, 2026-09-03)

Cihaz: aynı fiziksel cihaz (adb üzerinden), `adb install -r` ile taze APK kuruldu (Room v6→7
`fallbackToDestructiveMigration` nedeniyle onboarding'in yeniden görünmesi bekleniyordu ve öyle
oldu — veri kaybı v1'in henüz yayınlanmamış olması nedeniyle kabul edilebilir, bkz. CLAUDE.md).

**Üç seçenek de cihazda GERÇEKTEN denendi** (tahmin değil):

1. Sistem uimode `yes` (koyu) iken Ayarlar > Görünüm > **Açık** seçildi → uygulama ANINDA açık
   temaya geçti (yeniden başlatma yok), NavigationBar/arkaplan nötr (mor sızıntısı yok).
2. Aynı ekrandan **Koyu** seçildi → anında koyu temaya geçti.
3. **Belirleyici test**: `adb shell cmd uimode night no` ile SİSTEM açık temaya zorlandı, uygulama
   tercihi hâlâ **Koyu** iken ekran görüntüsü alındı — uygulama koyu KALDI (sistem durumunu
   görmezden geldiği kanıtlandı, sadece rastlantısal eşleşme değil). Bkz.
   `docs/test-evidence/koyu-override-sistem-acikken.png` (alt sistem gezinme çubuğu açık/beyaz,
   uygulama içeriği koyu).
4. **Kalıcılık testi**: sistem hâlâ açık temada, tercih Koyu iken `adb shell am force-stop` +
   yeniden açma yapıldı → uygulama Room'dan okuyup yine KOYU açıldı (Room'da gerçekten kalıcı
   olduğu, sadece o oturumun bellek state'i olmadığı doğrulandı).
5. Test sonunda tercih **Sistem**'e, cihazın sistem teması da başlangıçtaki **koyu** durumuna geri
   alındı — cihaz oturum öncesi haliyle bırakıldı.

Ekran görüntüleri:
- `docs/test-evidence/gorunum-secici-acik-tema.png` — Ayarlar > Görünüm bölümü, açık temada,
  "Açık" seçili.
- `docs/test-evidence/gorevlerim-acik-tema.png` — Görevlerim ekranı açık temada (istenen "açık
  temada bir ekran" kanıtı).
- `docs/test-evidence/koyu-override-sistem-acikken.png` — sistem açık temadayken uygulamanın Koyu
  tercihini koruduğunu gösteren belirleyici test.

### ColorScheme rol denetimi (`error` düzeltmesi) — cihazda görsel olarak doğrulanmadı

Aynı oturumda `Theme.kt`'deki TÜM M3 `ColorScheme` rolleri denetlendi (tam liste ve tablo
CLAUDE.md'de) ve `error`/`onError`/`errorContainer`/`onErrorContainer` rollerindeki alarm-kırmızısı
sızıntısı düzeltildi (`PaywallScreen`'deki satın alma hatası metni). **Bu düzeltme bu oturumda
cihazda GÖRSEL olarak tetiklenip doğrulanmadı** — `PurchaseUiState.Error`'ı tetiklemek gerçek bir
başarısız satın alma denemesi (veya kodda geçici bir debug hook'u) gerektirirdi, bu görev kapsamına
dahil değildi. Sadece derleme (`assembleDebug`/`assembleRelease`) ve renk değerlerinin kod
incelemesiyle doğruluğu teyit edildi. İleride Paywall'da gerçek/simüle bir satın alma hatası
tetiklenirse bu rengin (parlak kırmızı DEĞİL, solgun kil tonu) doğru göründüğü ayrıca kontrol
edilmeli.
