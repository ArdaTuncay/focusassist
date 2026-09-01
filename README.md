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
├── data/local/       # Room: entity'ler, DAO'lar, AppDatabase
├── data/repository/  # Room -> domain model dönüşümü
├── domain/model/     # UI/ViewModel'in gördüğü saf Kotlin modelleri
├── service/          # UsageStatsManager polling, foreground service, bildirimler
├── billing/          # RevenueCat kurulum placeholder'ı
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

## Privacy Policy

`docs/privacy-policy-draft.md` — taslak, henüz yayınlanmadı (Play Store listing'i öncesi tamamlanacak).
