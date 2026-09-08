# FocusAssist

## Proje Durumu

**Özet**: Yetişkin ADHD kullanıcıları için Android odaklanma/görev asistanı — kod tarafı (Faz 0-6)
tamamlandı, gerçek hesap/API anahtarı kurulumu bekleniyor.

**Tamamlanan fazlar (kod tarafı)**:
- Faz 0 — Teknik doğrulama (UsageStatsManager tabanlı dikkat dağınıklığı algılama, AccessibilityService kullanılmıyor)
- Faz 1 — Mimari ve iskelet (Room şeması, RevenueCat placeholder, görev CRUD, CI)
- Faz 2 — AI görev parçalama (bulut LLM + yerel kural motoru fallback, Room önbellek)
- Faz 3 — Dikkat dağınıklığı ajanı (kullanıcı tanımlı dağıtıcı uygulama listesi, ton/cooldown ayarları)
- Faz 4 — Zamanlayıcı/UX (dairesel zamanlayıcı, guilt-free tasarım, gerçek pause/resume)
- Faz 5 — Monetizasyon (RevenueCat soyutlaması, paywall, ücretsiz/premium ayrımı)
- Faz 6 — Test ve lansman hazırlığı (ASO metni, release imzalama iskeleti, gizlilik politikası)

Ayrıca: Claude Design mockup'ıyla piksel/davranış düzeyinde birebir örtüşen bir marka teması
(renk/tipografi/şekil sistemi, maskot "Kütük") ve Görevlerim ekranının mockup'a göre yeniden
tasarımı da tamamlandı — bkz. `CLAUDE.md`.

**Hâlâ açık olanlar** (tam liste: `docs/launch-checklist.md`):
- RevenueCat hesabı + Play Console kurulumu, gerçek ürün/entitlement tanımı
- Gerçek Anthropic API anahtarı (şu an test/doğrulama amacıyla ücretsiz Gemini aktif)
- Fiziksel cihazda güvenilir pil tüketimi ölçümü (USB'ye bağlı ölçümler şarj nedeniyle geçersiz çıktı)
- Küçük arayüz cilası (ör. Görevlerim ekranının boş durum illüstrasyonu gibi eksikler)

> v1 kod tamamlandı; yayına alma (Play Console kaydı, RevenueCat entegrasyonu) adımları bekleniyor.
> Kaldığı yerden devam etmek için `CLAUDE.md` (kararlar/geçmiş) ve `roadmap.md` (plan) yeterli.

---

Yetişkin ADHD kullanıcıları için göreve başlama paralizisi ve dikkat dağınıklığına odaklanan bir
üretkenlik asistanı (Android). Proje bağlamı ve kararlar için `CLAUDE.md`, ürün/pazar bağlamı için
`research-report.md`, plan için `roadmap.md`.

**Bu bir tıbbi teşhis/tedavi ürünü değildir.** Kategori: Productivity.

## Gereksinimler

- JDK 17 (proje bu JDK ile derlenip test edildi; `JAVA_HOME` bunu göstermeli)
- Android SDK: `compileSdk`/`targetSdk` 36, `minSdk` 26 (platform 34/35/36 ve build-tools 36.0.0 ile test edildi)
- İnternet erişimi (ilk derlemede Gradle 8.14.5 dağıtımı indirilir)

## Derleme

```bash
./gradlew assembleDebug      # debug APK
./gradlew assembleRelease    # release APK — gerçek keystore yoksa İMZASIZ üretilir (bkz. aşağıda)
./gradlew testDebugUnitTest  # JVM unit testleri
./gradlew lintDebug          # Android Lint
./gradlew connectedAndroidTest  # cihaz/emulator bağlıyken enstrümantasyon testleri (Room DAO testi dahil)
```

`local.properties` içindeki `sdk.dir` bu makineye özel bir mutlak yoldur (gitignore'da) — başka bir
makinede projeyi açarken Android Studio bunu otomatik oluşturur/günceller.

## Release İmzalama (Keystore) — Faz 6

`assembleRelease` şu an minify+shrinkResources açık şekilde derleniyor (R8, `./gradlew assembleRelease`
ile bu oturumda hatasız test edildi) ama gerçek bir keystore olmadığı için **imzasız** bir APK üretiyor
(`app/build/outputs/apk/release/app-release-unsigned.apk`) — Play Store'a bu haliyle YÜKLENEMEZ, sadece
"derleniyor mu" doğrulaması için yeterli.

Gerçek bir keystore oluşturmak için (bir kez, sonsuza kadar saklanmalı — **kaybedilirse uygulamayı asla
güncelleyemezsin**):

```bash
keytool -genkey -v -keystore focusassist-release.keystore -alias focusassist \
  -keyalg RSA -keysize 2048 -validity 10000
```

Sorulan bilgileri doldur (isim, organizasyon vb. — gerçek olması gerekmiyor ama tutarlı olsun), iki ayrı
şifre belirlemen istenecek (keystore şifresi + key şifresi, aynı da olabilirler). `.keystore` dosyasını
**proje dizini DIŞINDA**, güvenli bir yerde sakla (asla git'e ekleme — zaten gitignore'da `*.keystore`
var) ve bir şifre yöneticisine yedekle.

Sonra `local.properties`'e (gitignore'da, commit edilmez) şu satırları ekle:

```properties
release.store.file=C\:\\tam\\yol\\focusassist-release.keystore
release.store.password=...
release.key.alias=focusassist
release.key.password=...
```

Dördü de dolu olduğunda `./gradlew assembleRelease` otomatik olarak bu keystore ile imzalanmış bir APK
üretir — kod tarafında hiçbir değişiklik gerekmez (bkz. `app/build.gradle.kts`'teki
`hasReleaseSigningConfig` mantığı, Anthropic/RevenueCat anahtarlarıyla aynı desen).

**Play Store için**: Google Play App Signing kullanmanı öneririz (Play Console ilk yüklemede senden bir
"upload key" ister, Google kendi "app signing key"ini ayrıca tutar) — yukarıdaki keystore, upload key
olarak kullanılabilir. Detaylar: https://support.google.com/googleplay/android-developer/answer/9842756

## Versiyonlama

`versionName` (semver: `MAJOR.MINOR.PATCH`, `app/build.gradle.kts`'te `appVersionName`) tek doğruluk
kaynağı — `versionCode` ondan otomatik türetiliyor (`major*10_000 + minor*100 + patch`), elle
senkronize etmen gerekmiyor. Yeni bir sürüm çıkarırken:

1. `app/build.gradle.kts`'teki `appVersionName`'i güncelle (ör. `"0.1.0"` → `"0.2.0"`).
2. `CHANGELOG.md`'ye yeni bir giriş ekle.
3. MINOR ve PATCH değerlerinin her biri 0-99 aralığında kalmalı (aksi halde `versionCode` çakışabilir
   — bu şema küçük/orta ölçekli bir v1 projesi için yeterli, aksini gerektirecek bir sürüm hacmine
   ulaşılırsa gözden geçirilmeli).

## Mimari (özet)

```
app/src/main/java/com/ardatuncay/focusassist/
├── data/local/          # Room: entity'ler, DAO'lar, AppDatabase
├── data/remote/claude/  # Claude Messages API görev parçalama implementasyonu
├── data/repository/     # Room -> domain model dönüşümü, cache/fallback orkestrasyonu
├── domain/model/        # UI/ViewModel'in gördüğü saf Kotlin modelleri
├── domain/breakdown/    # TaskBreakdownProvider arayüzü + yerel kural motoru
├── domain/intervention/ # Müdahale planlama: ton, mesaj, cooldown/throttle (Android'e bağımsız, saf Kotlin)
├── domain/timer/        # Odak/mola zamanlayıcı durum makinesi (Android'e bağımsız, saf Kotlin)
├── domain/billing/      # SubscriptionRepository arayüzü, SubscriptionStatus, PaywallTrigger (saf Kotlin)
├── service/             # UsageStatsManager polling, foreground service, bildirimler, yüklü uygulama listesi, WorkManager
├── billing/             # RevenueCat kurulum + gerçek/sahte SubscriptionRepository implementasyonları
└── ui/                  # Compose ekranları (tasklist, focus, breakdown, settings, distractors, onboarding, paywall), tema, navigasyon
```

DI framework (Hilt/Koin) kasıtlı olarak eklenmedi — v1 iskeletinin boyutu için gereksiz; ihtiyaç
büyürse (çoklu repository, test edilebilirlik baskısı) yeniden değerlendirilmeli.

## Faz 0 Spike Sonucu — UsageStatsManager Dikkat Dağınıklığı Algılama

`AccessibilityService` KULLANILMADI (Play Store politika riski, bkz. CLAUDE.md). Bunun yerine
`UsageStatsManager` + foreground service polling kullanıldı:

- **Algılama yöntemi**: `FocusMonitorService` her 3 saniyede bir (`FocusMonitorService.DEFAULT_POLLING_INTERVAL_MS`)
  `UsageStatsManager.queryEvents()` çağırıp `MOVE_TO_FOREGROUND` olaylarını kullanıcının Ayarlar'dan
  seçtiği dağıtıcı uygulama listesiyle (`data_local.entity.DistractorAppEntity`, bkz. Faz 3 bölümü)
  karşılaştırıyor.
- **Neden polling?** UsageStatsManager gerçek zamanlı bir callback/push API'si sunmuyor. Bu, teorik en
  kötü durum gecikmesinin polling aralığına (3sn) eşit olduğu, ortalama gecikmenin ~1.5sn olduğu
  anlamına geliyor. Kod içi ölçüm: her algılamada gerçek gecikme (`DistractionEvent.latencyMillis`)
  `Log.d("FocusAssist/DistractionDetector", ...)` ile loglanıyor — gerçek cihazda ölçüm adımları için
  `TESTING.md`ye bakın.
- **Sonuç**: Spike başarılı — derleniyor, mantık çalışıyor (bkz. `TaskDaoTest`, manuel test adımları).
  "Anında" değil ama "birkaç saniye içinde, şeffaf bildirimle" müdahale roadmap.md'deki hedefle uyumlu.
  Pil tüketimi gerçek cihazda ölçülmeli (bkz. TESTING.md). Polling aralığı (3sn) **bilinçli olarak
  hâlâ sabit** — bkz. CLAUDE.md "Bekleyen Kararlar".

## RevenueCat / Play Billing

Gerçek anahtarı girmeden önce:

1. https://app.revenuecat.com üzerinde hesap aç, proje + Android app oluştur.
2. Play Console'da uygulamayı oluştur (paket adı: `com.ardatuncay.focusassist`), RevenueCat'e servis
   hesabı bağla.
3. Anahtarı doğrudan kaynağa YAZMA — `local.properties`'e `revenuecat.api.key=...` ekle (gitignore'da,
   commit edilmez). `app/build.gradle.kts` bunu okuyup `BuildConfig.REVENUECAT_API_KEY` olarak enjekte
   ediyor — Anthropic anahtarıyla (Faz 2) AYNI desen. Boş bırakılırsa uygulama otomatik olarak
   `FakeSubscriptionRepository`'yi kullanır (bkz. Faz 5 bölümü) — gerçek SDK'ya hiç dokunulmaz.

### Play Console Kurulumu (Faz 5 — placeholder ürün ID'leri)

RevenueCat entegrasyonu iki paket türü bekliyor: **annual** (yıllık, 7 günlük ücretsiz deneme fazlı)
ve **lifetime** (tek seferlik, sona ermeyen). Kod bu paketleri `offering.annual`/`offering.lifetime`
convenience getter'larıyla eşleştiriyor (paket TÜRÜNE göre, tam ID string'ine göre değil — bkz.
`RevenueCatSubscriptionRepository`). Play Console'da oluşturman gereken placeholder ürün ID'leri:

- `focusassist_annual` — abonelik, yıllık faturalama, **7 günlük ücretsiz deneme fazı Play Console'da
  yapılandırılmalı** (RevenueCat purchase çağrısı aynı, deneme mekaniği tamamen Play Billing'in
  ürün konfigürasyonundan geliyor).
- `focusassist_lifetime` — tek seferlik yönetilmeyen ürün (managed product), sona ermez.

RevenueCat dashboard'da bu ikisini bir Offering'e ekleyip standart "Annual"/"Lifetime" paket türleriyle
işaretle, ve `RevenueCatSubscriptionRepository.PREMIUM_ENTITLEMENT_ID` ("premium") ile eşleşen bir
entitlement oluştur — her iki ürün de bu entitlement'a bağlanmalı.

## AI Görev Parçalama (Faz 2)

Bir görevin yanındaki "Adımlara böl" (✨) düğmesi `TaskBreakdownProvider` soyutlaması üzerinden çalışır:

1. Önce Room'daki `task_breakdown_cache` tablosuna bakılır (aynı görev daha önce sorulduysa API'ye
   hiç gidilmez).
2. Önbellekte yoksa ve aktif bulut sağlayıcının (`data/remote/CloudProviderConfig.kt` →
   `ACTIVE_CLOUD_PROVIDER`) gerçek bir API anahtarı yapılandırılmışsa o sağlayıcı denenir.
3. Anahtar yoksa VEYA bulut çağrısı herhangi bir sebeple başarısız olursa (ağ hatası, timeout,
   geçersiz anahtar) **sessizce** `LocalRuleBreakdownProvider`'a (anahtar kelime tabanlı, 6 kategorili
   offline şablon motoru) düşülür — kullanıcıya hata mesajı gösterilmez, sadece sonucun altında nötr
   bir "Bulut önerisi" / "Çevrimdışı öneri" etiketi görünür (hangi sağlayıcı olduğu UI'da HİÇ
   gösterilmez, kasıtlı — kullanıcı için önemli olan bulut/yerel ayrımı).

### İki bulut sağlayıcı var — hangisi aktif?

- **`ClaudeTaskBreakdownProvider`** (Anthropic Messages API, `claude-haiku-4-5-20251001`).
- **`GeminiTaskBreakdownProvider`** (Google Gemini API, `gemini-3.5-flash-lite`) — **şu an aktif olan
  bu**, ücretsiz/kartsız doğrulama amacıyla seçildi (bkz. CLAUDE.md "Yeni Kararlar" — gizlilik notu
  dahil, kalıcı bir production kararı DEĞİL). Model 2026-09-02'de `gemini-2.5-flash-lite`'tan
  değiştirildi — o model gerçek cihaz testinde HTTP 404 ile başarısız oldu (Google yeni anahtarlar
  için kullanımdan kaldırmış), bkz. CLAUDE.md.

Hangisinin aktif olduğunu değiştirmek **tek satırlık bir değişiklik**:
`data/remote/CloudProviderConfig.kt` içindeki `ACTIVE_CLOUD_PROVIDER` değerini
`CloudProviderType.CLAUDE` veya `CloudProviderType.GEMINI` yap.

### Gerçek Anthropic API anahtarını nereye koyacaksın

`app/src/main/java/com/ardatuncay/focusassist/data/remote/claude/ClaudeTaskBreakdownProvider.kt`
kod tarafında hazır — anahtarı **kaynağa yazma**:

1. https://console.anthropic.com üzerinde bir API anahtarı oluştur.
2. `local.properties` dosyasını aç (gitignore'da, commit edilmez), şu satırı doldur:
   ```properties
   anthropic.api.key=sk-ant-...
   ```
3. Anahtar `app/build.gradle.kts` tarafından okunup `BuildConfig.ANTHROPIC_API_KEY` olarak enjekte
   ediliyor.
4. `ACTIVE_CLOUD_PROVIDER`'ı `CloudProviderType.CLAUDE` yapmadıkça bu anahtar kullanılmaz (şu an
   Gemini aktif). **Bu oturumda gerçek bir anahtar olmadığı için bulut çağrısı hiç test edilmedi** —
   Anthropic'e geri dönersen aynı doğrulama adımını (aşağıdaki Gemini bölümündekiyle aynı mantık)
   uygula.

### TODO: Gerçek Gemini API anahtarını nereye koyacaksın

`app/src/main/java/com/ardatuncay/focusassist/data/remote/gemini/GeminiTaskBreakdownProvider.kt`
kod tarafında hazır ve şu an aktif sağlayıcı — anahtarı **kaynağa yazma**:

1. **https://aistudio.google.com adresinden ücretsiz bir API anahtarı al** (kredi kartı gerekmiyor,
   "Get API key" düğmesi).
2. `local.properties` dosyasını aç (gitignore'da, commit edilmez), şu satırı doldur:
   ```properties
   gemini.api.key=AIza...
   ```
3. Anahtar `app/build.gradle.kts` tarafından okunup `BuildConfig.GEMINI_API_KEY` olarak enjekte
   ediliyor. Boş bırakılırsa uygulama otomatik olarak yerel kural motorunu kullanır — hiçbir kod
   değişikliği gerekmez.
4. **Bu oturumda gerçek bir anahtar olmadığı için bulut çağrısı hiç uçtan uca test edilmedi** —
   sadece sahte (mock) HTTP yanıtlarıyla `parseSteps`/`breakDown` mantığı unit test edildi (bkz.
   `GeminiTaskBreakdownProviderTest`). Anahtarı ekledikten sonra bir görev üzerinde "Adımlara böl"ü
   deneyip sonucun altındaki etiketin "Bulut önerisi" olduğunu doğrula — "Çevrimdışı öneri" görürsen
   `adb logcat -s FocusAssist/TaskBreakdownRepository:W` ile hatayı incele. Detaylı adımlar
   TESTING.md'de.

## Dikkat Dağınıklığı Ajanı (Faz 3)

Faz 0'daki sabit dağıtıcı uygulama listesi kaldırıldı; artık kullanıcı **Ayarlar → Dağıtıcı
uygulamaları yönet**'ten cihazdaki yüklü uygulamalar arasından seçim yapıyor (`DistractorAppEntity`,
Room'da saklanıyor). Akış:

1. `FocusMonitorService` bir dağıtıcı uygulama algıladığında `InterventionPlanner`'a soruyor:
   - Bildirimler kapalıysa (Ayarlar) → müdahale YOK.
   - Aktif bir `FocusSession` yoksa (kullanıcı "Odak modunu başlat"a basmadıysa) → müdahale YOK.
   - Aynı uygulama için cooldown dolmadıysa (`InterventionThrottle`, varsayılan 5dk, Ayarlar'dan
     1/5/10/15dk arasında seçilebilir) → müdahale YOK.
   - Hepsi geçerse: `InterventionMessages` seçili tona (Nazik/Kısa ve net/Esprili — Ayarlar'dan
     seçilir, varsayılan Nazik) göre bir mesaj üretir; oturuma bir görev bağlıysa mesaj görev adını
     içerir.
2. Bildirimdeki **"Göreve dön"** aksiyonu `MainActivity`'yi `EXTRA_OPEN_FOCUS` ile açar, uygulama
   Odak sekmesine yönlendirir (uygulama arka planda/kapalı olsa da).
3. Tüm müdahale planlama mantığı (`domain/intervention/`) Android'e bağımlı değil — saf Kotlin,
   Room/Service olmadan unit test edilebiliyor.

**Kasıtlı olarak yapılmadı** (roadmap.md'de v2'ye ertelenmiş): öğrenen/kişiselleşen müdahale
algoritması. Sadece 3 sabit ton seçeneği var, hiçbiri kullanıcı davranışına göre uyum sağlamıyor.

## Zamanlayıcı ve Guilt-Free Tasarım (Faz 4)

- **Görsel zamanlayıcı**: `CircularTimerView` — sade bir Canvas çizimi (dolan dairesel halka + mm:ss
  geri sayım), animasyon API'si kullanmıyor. `domain/timer/FocusTimerEngine` durum geçişlerini
  yönetiyor (Android'e bağımsız, saf Kotlin, unit test edilebiliyor).
- **Odak → Mola geçişi otomatik, Mola → Odak geçişi DEĞİL**: odak süresi dolunca zamanlayıcı otomatik
  molaya geçiyor (nazik bir "mola zamanı" bildirimi yerine sessizce arayüz değişiyor); mola bitince
  nazik bir **"Mola bitti"** bildirimi geliyor ama yeni bir odak oturumu OTOMATİK başlamıyor —
  kullanıcı ne zaman hazır olduğuna kendi karar veriyor (guilt-free ilkesi).
- **Ayarlanabilir süreler**: Ayarlar ekranında iki kaydırıcı (odak: 5-90dk, mola: 1-30dk), sabit
  seçenekler değil — Tiimo'nun "ayarlanamayan mola" şikayetinden kaçınmak için (bkz.
  research-report.md). `UserPreferencesEntity.focusDurationMinutes`/`breakDurationMinutes`.
- **Erken durdurma → nötr özet**: kullanıcı bir odak oturumunu süre dolmadan durdurursa, "Oturumu
  bitirdin. X dakika odaklandın." diyaloğu çıkar — "erken bıraktın"/"tamamlanmadı" gibi bir ifade yok.
- **Guilt-free görev listesi**: `TaskUiStatus`/`TaskStatusEvaluator` — Task'ın bir bitiş tarihi
  olmadığı için "kaçırılmış görev" yerine, 3 günden uzun süredir tamamlanmamış görevler için nötr bir
  `WAITING` durumu var (hafif arka plan tonu + "Bu görev bekliyor" metni). Kırmızı/ünlem/"kaçırdın"
  YOK. `TaskUiStatus` enum'unda ceza ima eden bir değer (FAILED/OVERDUE/MISSED) kasıtlı olarak yok —
  bu, `TaskStatusEvaluatorTest`'te açıkça test ediliyor.

### Mola Bildirimi Güvenilirlik Düzeltmesi

İlk Faz 4 implementasyonunda "Mola bitti" bildirimi sadece bellekteki bir coroutine ticker'a bağlıydı
— uygulama işlemi mola sırasında (hatta odak fazının ortasında) öldürülürse bildirim hiç gelmiyordu.
Bunu çözmek için iki mekanizma eklendi:

1. **Kalıcı zamanlayıcı state'i (Room, `timer_state` tablosu)**: aktif fazın (ODAK/MOLA) başlangıç
   zamanı ve odak/mola süreleri kaydediliyor. Uygulama process death sonrası yeniden açıldığında
   `domain/timer/TimerStateReconstructor` (saf Kotlin, unit test edilebilir) "şimdi - başlangıç"
   hesabıyla doğru kalan süreyi/fazı yeniden kuruyor — hem ODAK'tan MOLA'ya kaskad geçişi hem "her iki
   faz da çoktan bitmiş, boşta dön" durumunu doğru ele alıyor.
2. **WorkManager (`BreakOverWorker`)**: "Mola bitti" bildirimi, oturum BAŞLADIĞI anda (mola başladığında
   değil) gecikmesi (odak + mola süresi) olacak şekilde `enqueueUniqueWork` ile kuyruğa alınıyor — bu
   sayede uygulama odak fazının ortasında kapatılıp bir daha hiç açılmasa bile bildirim WorkManager'ın
   kendi kalıcı (SQLite tabanlı, process/reboot'tan bağımsız) zamanlayıcısı üzerinden gösterilir.
   Bellekteki ticker artık kendi bildirimini GÖSTERMİYOR (sadece kalıcı state'i temizliyor) — tek
   bildirim kaynağı `BreakOverWorker.doWork()`, çift bildirim riski yok. Kullanıcı erken durdurursa
   veya yeni bir oturum başlarsa iş iptal ediliyor/değiştiriliyor (`ExistingWorkPolicy.REPLACE`).

Manuel test adımları TESTING.md § 8.4'te (uygulamayı tamamen kapatıp bildirimi bekleme senaryosu dahil).

## Monetizasyon Akışı ve Onboarding (Faz 5)

### Ücretsiz / Premium Ayrımı

- **Premium**: bulut tabanlı AI görev parçalama (`ClaudeTaskBreakdownProvider`) — her çağrının gerçek
  bir API maliyeti var.
- **Her zaman ücretsiz**: yerel kural motoru (görev parçalama HER ZAMAN çalışır, sadece premium
  değilse bulut kalitesi yerine yerel şablon kullanır), dikkat dağınıklığı ajanı, zamanlayıcı, görev
  listesi — bunlar çekirdek deneyim/farklılaşma noktası, kilitlemek "aha momenti"ni engellerdi.

### Entitlement Kontrolü

`domain/billing/SubscriptionRepository` arayüzü tek soru soruyor: "kullanıcı premium mi?"
(`SubscriptionStatus.isPremium`, TRIAL veya PREMIUM ise true). İki implementasyon:

- `billing/RevenueCatSubscriptionRepository` — gerçek RevenueCat çağrıları (CustomerInfo/entitlement,
  satın alma, geri yükleme).
- `billing/FakeSubscriptionRepository` — gerçek anahtar yokken **uygulamanın canlı varsayılanı**
  (her zaman FREE ile başlar, sunucu çağrısı yapmaz) VE unit testlerde kullanılan sahte implementasyon
  aynı sınıf. Paywall'da sadece bu kullanılıyorken görünen bir "Test modu" anahtarı, gerçek bir satın
  alma yapmadan tüm UI akışını (paywall, ayarlar, upsell ipuçları) uçtan uca test etmeyi sağlıyor.

`TaskBreakdownRepository.getBreakdown(taskTitle, allowCloud: Boolean)` — `allowCloud` çağıran tarafın
(normal akışta `TaskBreakdownViewModel`, kullanıcının abonelik durumuna göre) belirlediği bir bayrak;
repository billing'i hiç bilmiyor. Onboarding demo ekranı `allowCloud = true` ile çağırıyor (deneme
boyunca bulut kalitesi kısıtlama olmadan gösterilsin diye, roadmap.md gereksinimi) — gerçek bir bulut
anahtarı yoksa zaten yerel motora düşüyor, bu sadece entitlement kontrolünü atlıyor.

### Onboarding

İlk açılışta (`UserPreferencesEntity.hasCompletedOnboarding == false`) 3 ekranlık bir akış: karşılama
→ canlı görev parçalama demosu ("aha momenti") → yumuşak bir premium geçişi (zorunlu değil, "Atla"
her zaman var). Karmaşık bir pager kütüphanesi yerine basit bir index-state geçişi kullanıldı (Faz
4'teki zamanlayıcı widget'ında olduğu gibi "sade ve güvenilir" tercih).

### Paywall

`ui/paywall/PaywallScreen` — agresif değil: geri sayım/FOMO yok, kolay kapatılabilir (X düğmesi),
"Satın Alımları Geri Yükle" düğmesi var (Play Store zorunluluğu), otomatik yenilenme/iptal metni
görünür (Play Store politika zorunluluğu). Fiyatlar şimdilik sabit metin (`$49.99`/yıl,
`$89.99`/ömür boyu) — gerçek ürünler tanımlandığında `StoreProduct.price.formatted` ile
değiştirilmeli (yerel para birimi desteği için, bkz. `PaywallScreen.kt`'teki TODO yorumu).

## Privacy Policy

`docs/privacy-policy-draft.md` — taslak, henüz yayınlanmadı (Play Store listing'i öncesi tamamlanacak).
