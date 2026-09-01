# FocusAssist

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
./gradlew testDebugUnitTest  # JVM unit testleri
./gradlew lintDebug          # Android Lint
./gradlew connectedAndroidTest  # cihaz/emulator bağlıyken enstrümantasyon testleri (Room DAO testi dahil)
```

`local.properties` içindeki `sdk.dir` bu makineye özel bir mutlak yoldur (gitignore'da) — başka bir
makinede projeyi açarken Android Studio bunu otomatik oluşturur/günceller.

## Mimari (özet)

```
app/src/main/java/com/ardatuncay/focusassist/
├── data/local/        # Room: entity'ler, DAO'lar, AppDatabase
├── data/remote/claude/# Claude Messages API görev parçalama implementasyonu
├── data/repository/   # Room -> domain model dönüşümü, cache/fallback orkestrasyonu
├── domain/model/      # UI/ViewModel'in gördüğü saf Kotlin modelleri
├── domain/breakdown/  # TaskBreakdownProvider arayüzü + yerel kural motoru
├── service/           # UsageStatsManager polling, foreground service, bildirimler
├── billing/           # RevenueCat kurulum placeholder'ı
└── ui/                # Compose ekranları, tema, navigasyon
```

DI framework (Hilt/Koin) kasıtlı olarak eklenmedi — v1 iskeletinin boyutu için gereksiz; ihtiyaç
büyürse (çoklu repository, test edilebilirlik baskısı) yeniden değerlendirilmeli.

## Faz 0 Spike Sonucu — UsageStatsManager Dikkat Dağınıklığı Algılama

`AccessibilityService` KULLANILMADI (Play Store politika riski, bkz. CLAUDE.md). Bunun yerine
`UsageStatsManager` + foreground service polling kullanıldı:

- **Algılama yöntemi**: `FocusMonitorService` her 3 saniyede bir (`FocusMonitorService.DEFAULT_POLLING_INTERVAL_MS`)
  `UsageStatsManager.queryEvents()` çağırıp `MOVE_TO_FOREGROUND` olaylarını `DistractingApps.PACKAGE_NAMES`
  listesiyle karşılaştırıyor.
- **Neden polling?** UsageStatsManager gerçek zamanlı bir callback/push API'si sunmuyor. Bu, teorik en
  kötü durum gecikmesinin polling aralığına (3sn) eşit olduğu, ortalama gecikmenin ~1.5sn olduğu
  anlamına geliyor. Kod içi ölçüm: her algılamada gerçek gecikme (`DistractionEvent.latencyMillis`)
  `Log.d("FocusAssist/DistractionDetector", ...)` ile loglanıyor — gerçek cihazda ölçüm adımları için
  `TESTING.md`ye bakın.
- **Sonuç**: Spike başarılı — derleniyor, mantık çalışıyor (bkz. `TaskDaoTest`, manuel test adımları).
  "Anında" değil ama "birkaç saniye içinde, şeffaf bildirimle" müdahale roadmap.md'deki hedefle uyumlu.
  Pil tüketimi gerçek cihazda ölçülmeli (bkz. TESTING.md) — 3sn'lik polling aralığı ileride
  UserPreferences'tan okunacak şekilde ayarlanabilir hale getirilecek (Faz 3).

## RevenueCat / Play Billing

`app/src/main/java/com/ardatuncay/focusassist/billing/RevenueCatInitializer.kt` içinde bir
`PLACEHOLDER_API_KEY` TODO'su var. Gerçek anahtarı girmeden önce:

1. https://app.revenuecat.com üzerinde hesap aç, proje + Android app oluştur.
2. Play Console'da uygulamayı oluştur (paket adı: `com.ardatuncay.focusassist`), RevenueCat'e servis
   hesabı bağla.
3. Anahtarı doğrudan kaynağa YAZMA — `local.properties`'e ekleyip `BuildConfig` üzerinden oku (henüz
   bu enjeksiyon kurulmadı, gerçek anahtar elde edildiğinde eklenecek).

## AI Görev Parçalama (Faz 2)

Bir görevin yanındaki "Adımlara böl" (✨) düğmesi `TaskBreakdownProvider` soyutlaması üzerinden çalışır:

1. Önce Room'daki `task_breakdown_cache` tablosuna bakılır (aynı görev daha önce sorulduysa API'ye
   hiç gidilmez).
2. Önbellekte yoksa ve gerçek bir Anthropic API anahtarı yapılandırılmışsa `ClaudeTaskBreakdownProvider`
   (Anthropic Messages API, `claude-haiku-4-5-20251001` modeli) denenir.
3. Anahtar yoksa VEYA bulut çağrısı herhangi bir sebeple başarısız olursa (ağ hatası, timeout,
   geçersiz anahtar) **sessizce** `LocalRuleBreakdownProvider`'a (anahtar kelime tabanlı, 6 kategorili
   offline şablon motoru) düşülür — kullanıcıya hata mesajı gösterilmez, sadece sonucun altında nötr
   bir "Bulut önerisi" / "Çevrimdışı öneri" etiketi görünür.

### Gerçek Anthropic API anahtarını nereye koyacaksın

`app/src/main/java/com/ardatuncay/focusassist/data/remote/claude/ClaudeTaskBreakdownProvider.kt`
kod tarafında hazır — anahtarı **kaynağa yazma**:

1. https://console.anthropic.com üzerinde bir API anahtarı oluştur.
2. `local.properties` dosyasını aç (gitignore'da, commit edilmez), şu satırı doldur:
   ```properties
   anthropic.api.key=sk-ant-...
   ```
3. Anahtar `app/build.gradle.kts` tarafından okunup `BuildConfig.ANTHROPIC_API_KEY` olarak enjekte
   ediliyor. Boş bırakılırsa uygulama otomatik olarak yerel kural motorunu kullanır — hiçbir kod
   değişikliği gerekmez.
4. **Bu oturumda gerçek bir anahtar olmadığı için bulut çağrısı hiç test edilmedi.** Anahtarı
   ekledikten sonra bir görev üzerinde "Adımlara böl"ü deneyip sonucun altındaki etiketin "Bulut
   önerisi" olduğunu doğrula — "Çevrimdışı öneri" görürsen `adb logcat -s
   FocusAssist/TaskBreakdownRepository:W` ile hatayı incele.

## Privacy Policy

`docs/privacy-policy-draft.md` — taslak, henüz yayınlanmadı (Play Store listing'i öncesi tamamlanacak).
