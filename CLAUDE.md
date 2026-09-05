# Proje: ADHD Odaklanma/Görev Asistanı (Android)

Bu dosya her oturumda otomatik okunur. Detaylar için `roadmap.md` (yol haritası) ve `research-report.md`ye (pazar araştırması) bak — buraya kopyalama, sadece gerektiğinde oku.

## Kritik Kısıtlar (asla ihlal etme)
- ❌ **AccessibilityService KULLANMA** — Play Store politikası bunu yasaklıyor, uygulamayı askıya alma riski var. Dikkat dağınıklığı algılama için **UsageStatsManager** kullan.
- ❌ Hiçbir tıbbi teşhis/tedavi iddiası yok. "ADHD'yi tedavi eder" gibi ifadeler kesinlikle kullanılmaz. Kategori: Productivity (Health & Fitness/Medical değil).
- ❌ v1'de: iOS yok, gerçek on-device LLM yok, bulut hesap/senkronizasyon yok, streak/gamification yok.
- ❌ "Gerçek zamanlı" derken Android Doze Mode kısıtlarını unutma — foreground service + şeffaf bildirim ile yönetiliyor, sihirli arka plan izleme değil.

## Stack (özet)
Kotlin + Jetpack Compose, Room, RevenueCat + Play Billing (Faz 1'den itibaren kurulu), bulut LLM API + yerel kural motoru fallback.

## Şu An Neredeyiz
- [x] Faz 0: Teknik doğrulama spike'ı — TAMAMLANDI (UsageStatsManager polling + foreground service çalışıyor, derleniyor, unit test geçiyor). Gerçek cihazda gecikme/pil ölçümü kullanıcı tarafından yapılmalı, bkz. TESTING.md.
- [x] Faz 1: Mimari ve iskelet — TAMAMLANDI (Room şeması, RevenueCat placeholder, görev CRUD UI, privacy policy taslağı, CI). RevenueCat gerçek API anahtarı ve Play Console kurulumu kullanıcıdan bekleniyor.
- [x] Faz 2: AI görev parçalama — TAMAMLANDI (TaskBreakdownProvider soyutlaması, Claude Messages API implementasyonu, yerel kural motoru fallback, Room önbellek, UI entegrasyonu). Gerçek Anthropic API anahtarı kullanıcıdan bekleniyor, bulut çağrısı bu oturumda uçtan uca test EDİLEMEDİ.
- [x] Faz 3: Dikkat dağınıklığı ajanı — TAMAMLANDI (kullanıcı tanımlı dağıtıcı uygulama listesi, nazik müdahale mantığı, ton/cooldown ayarları, throttle). Not: "ayarlanabilir polling" kapsam dışı bırakıldı — bkz. CLAUDE.md "Bekleyen Kararlar" (kasıtlı olarak dokunulmadı). "Kişiselleşen ton" öğrenen bir algoritma DEĞİL, kullanıcının 3 sabit seçenekten (Nazik/Kısa ve net/Esprili) manuel seçtiği bir ton — roadmap.md'de öğrenen/kişiselleşen algoritma açıkça v2'ye ertelenmiş.
- [x] Faz 4: Zamanlayıcı/UX — TAMAMLANDI (Canvas tabanlı dairesel zamanlayıcı, otomatik odak→mola geçişi, ayarlanabilir süreler, guilt-free görev durumu ve erken-durdurma özeti). FocusViewModel'in isMonitoring göstergesine bilinçli olarak dokunulmadı (bkz. "Bekleyen Kararlar").
- [x] Faz 5: Monetizasyon — TAMAMLANDI (ücretsiz/premium ayrımı: bulut görev parçalama premium, gerisi her zaman ücretsiz; SubscriptionRepository soyutlaması + gerçek/sahte implementasyon; 3 ekranlı onboarding; agresif olmayan paywall; Ayarlar'da abonelik bölümü). Gerçek RevenueCat anahtarı/Play Console ürünleri kullanıcıdan bekleniyor, gerçek satın alma akışı bu oturumda uçtan uca test EDİLEMEDİ (FakeSubscriptionRepository ile UI akışı doğrulandı).
- [x] Faz 6: Test ve lansman — **KOD TARAFI TAMAMLANDI**, gerçek hesap/cihaz gerektiren kısımlar KASITLI OLARAK YAPILMADI (bkz. `docs/launch-checklist.md`). ASO/Play Store listing taslağı (`docs/play-store-listing.md`), release imzalama iskeleti (placeholder desen), versiyonlama şeması, `CHANGELOG.md`, gizlilik politikası finalize edildi, CI'a `assembleRelease` eklendi. Ekran görüntüsü/feature graphic üretilmedi, Play Console/RevenueCat hesap kurulumu, kapalı test yükleme, ve r/ADHD beta davetleri kullanıcıdan bekleniyor.

*(Bu listeyi ilerledikçe güncelle — hangi fazdaysak Claude Code oradan devam etsin.)*

## Yeni Kararlar Buraya Eklenir
Proje ilerledikçe alınan önemli mimari/ürün kararlarını (ve neden alındıklarını) buraya kısa maddeler halinde ekle. Detaylı gerekçe için roadmap.md'deki Risk Kayıt Defteri'ne bak.

### 2026-09-01 — Faz 0 + Faz 1 kurulumu (otonom oturum)
- **Paket adı**: `com.ardatuncay.focusassist` — geliştiricinin kendi adı kullanıldı (domain sahipliği gerektirmiyor, solo indie projeler için yaygın pratik). Değiştirilecekse `applicationId` + `namespace` (app/build.gradle.kts) ve tüm Kotlin paket yolları güncellenmeli.
- **minSdk 26 / compileSdk 36 / targetSdk 36**: minSdk kullanıcı talimatıyla 26 sabitlendi (Android 8.0+, UsageStatsManager zaten API 21+'da var ama foreground service davranışı 26+'da daha öngörülebilir). compileSdk 36, bu makinede kurulu en güncel platform.
- **AGP 8.13.2 + Gradle 8.14.5 + Kotlin 2.2.21 + KSP 2.2.21-2.0.5** seçildi (en yeni AGP 9.x / Gradle 9.x DEĞİL). Gerekçe: en güncel androidx kütüphaneleri (core-ktx 1.19, compose BOM 2026.08, lifecycle 2.11 vb.) compileSdk 37 ve AGP 9.1+ istiyor; bu makinede sadece platform 36'ya kadar SDK kurulu ve AGP 9.x'e geçmek yeni, doğrulanmamış bir araç zinciri riski ekliyordu. Bunun yerine compileSdk 36 ile uyumlu, hâlâ stabil ve güncel bir kütüphane kuşağına (core-ktx 1.15, lifecycle 2.8.7, activity-compose 1.9.3, compose BOM 2025.01.01, navigation-compose 2.8.4) sabitlendi. **İleride** platform 37 kurulup AGP 9.x'e geçilirse bu kütüphaneler de güncellenmeli (bkz. `lintDebug` çıktısındaki "newer version available" uyarıları — kasıtlı olarak bırakıldı).
- **KSP versiyonu Kotlin'in en son sürümünü (2.4.x) değil 2.2.21'i takip ediyor** çünkü KSP 2.3.0+ sürümleri Kotlin sürüm önekini bıraktı ve Kotlin 2.4.x ile uyumluluğu bu oturumda doğrulanamadı; 2.2.21-2.0.5 kombinasyonu Room derleyicisiyle test edilip çalıştığı doğrulandı.
- **DI framework yok** (Hilt/Koin eklenmedi) — v1 iskeletinin boyutu için gereksiz karmaşıklık; `FocusAssistApplication` içinde basit manuel singleton kullanıldı. Repository sayısı artarsa yeniden değerlendirilmeli.
- **Dikkat dağınıklığı algılama = polling, push değil**: `UsageStatsManager` gerçek zamanlı callback vermiyor, bu yüzden `FocusMonitorService` 3 saniyede bir `queryEvents()` çağırıyor. Teorik en kötü gecikme 3sn, ortalama ~1.5sn. **Güncelleme (Faz 3)**: bu satırın "Faz 3'te ayarlanabilir yapılacak" ifadesi artık geçerli değil — kullanıcı bu fazda polling aralığına DOKUNMAMAMI istedi, bilinçli olarak sabit bırakıldı (bkz. "Bekleyen Kararlar"). Faz 3'te bunun yerine ayrı bir kavram olan "müdahale sıklığı" (cooldown/throttle, aynı uygulama için art arda bildirim önleme) eklendi — polling aralığıyla karıştırılmamalı.
- **Foreground service type = specialUse**: Android 14+ (API 34) foreground service type zorunluluğu nedeniyle `android:foregroundServiceType="specialUse"` + `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` eklendi. **TODO**: Play Console'da yayına almadan önce specialUse gerekçesi beyan edilmeli.
- **RevenueCat entegrasyonu**: sadece `com.revenuecat.purchases:purchases` eklendi, ayrı bir Play Billing bağımlılığı EKLENMEDİ — RevenueCat SDK'sı Play Billing Library'yi kendi içinde transitive olarak getiriyor ve resmi önerilen entegrasyon şekli bu. Gerçek API anahtarı `RevenueCatInitializer.kt`'de TODO olarak işaretli, placeholder anahtarla SDK configure edilmiyor (anlamsız sunucu çağrısı/crash riskini önlemek için).
- **CI**: GitHub Actions (`.github/workflows/ci.yml`) her push/PR'da `lintDebug` + `testDebugUnitTest` + `assembleDebug` çalıştırıyor, `android-actions/setup-android` ile SDK kuruluyor. Bu depo henüz bir GitHub remote'una push edilmedi, workflow bu oturumda GitHub üzerinde test edilmedi (sadece dosya olarak eklendi, sözdizimi standart).
- **Dağıtıcı uygulama listesi sabit**: Instagram, TikTok (iki farklı paket adı — bölgeye göre değişiyor), YouTube, X/Twitter, Facebook, Reddit, Snapchat, Pinterest. `service/DistractingApps.kt`. Kullanıcı tanımlı liste Faz 3'e ertelendi (roadmap.md'de zaten böyle planlanmıştı).

### 2026-09-01 — Faz 2 kurulumu (otonom oturum)
- **LLM sağlayıcı = Anthropic Claude Messages API, model `claude-haiku-4-5-20251001`**: görev parçalama kısa/ucuz bir çağrı olduğu için Haiku seçildi (Opus/Sonnet'e göre daha düşük gecikme/maliyet). `TaskBreakdownProvider` arayüzü sayesinde ileride farklı bir sağlayıcıya (ör. OpenAI) geçmek yeni bir implementasyon eklemekten ibaret.
- **HTTP istemcisi = OkHttp 4.12.0 (5.x DEĞİL)**: OkHttp 5.5.0 da compileSdk 37 istiyor (aynı Faz 0/1'deki AGP/androidx sınırlaması, bkz. yukarıdaki not). 4.12.0 uzun süredir stabil, compileSdk 36 ile sorunsuz çalışıyor.
- **JSON parsing için org.json (Android'in kendi kütüphanesi) kullanıldı**, ekstra bir kütüphane (kotlinx-serialization/Gson/Moshi) eklenmedi — tek, basit bir API çağrısı için yeterli. **Ama** önbellek tablosunda (`TaskBreakdownCacheEntity`) org.json KULLANILMADI: org.json Android SDK stub'ı olduğu için saf JVM unit testlerinde "not mocked" hatası fırlatıyordu (Robolectric eklemek yerine daha basit bir çözüm tercih edildi) — mikro adımlar yerine newline-ayraçlı düz bir string olarak saklanıyor (adım metinleri tek satırlık, newline içermiyor).
- **Cache anahtarı = normalize edilmiş (trim+lowercase) görev metninin kendisi**, ayrı bir hash fonksiyonu yok — görev metinleri kısa, gereksiz karmaşıklık eklenmedi.
- **RevenueCat'teki placeholder deseni tekrarlandı**: `local.properties`'e `anthropic.api.key=` eklendi (boş, gitignore'da), `BuildConfig.ANTHROPIC_API_KEY` üzerinden okunuyor. Anahtar boşsa `FocusAssistApplication` bulut sağlayıcıyı hiç oluşturmuyor, `TaskBreakdownRepository` otomatik yerel kural motoruna düşüyor — gereksiz/anlamsız ağ çağrısı yapılmıyor.
- **Room versiyonu 1 → 2, `fallbackToDestructiveMigration(dropAllTables = true)` kullanıldı**: v1 henüz yayınlanmadı, gerçek kullanıcı verisi yok; Migration nesneleri yazmak bu aşamada gereksiz. **İlk Play Store yayınından SONRA bu kaldırılıp gerçek Migration'lar yazılmalı.**
- **Hata yönetimi tasarımı**: Bulut çağrısı başarısız olursa (`CancellationException` hariç) sessizce yerel kural motoruna düşülüyor, kullanıcıya hata mesajı YOK — sadece sonucun kaynağını gösteren nötr bir "Bulut önerisi" / "Çevrimdışı öneri" etiketi (guilt-free tasarım ilkesi). `CancellationException` özellikle yeniden fırlatılıyor (yapısal eşzamanlılığı bozmamak için).
- **`testOptions.unitTests.isReturnDefaultValues = true` eklendi**: `android.util.Log` çağrıları JVM unit testlerinde stub olduğu için exception fırlatıyordu; log çağrıları test edilen davranışın parçası olmadığından sessiz no-op'a çevrildi.
- **Bulut entegrasyonu uçtan uca test EDİLEMEDİ**: gerçek bir Anthropic API anahtarı olmadığı için `ClaudeTaskBreakdownProvider` bu oturumda hiç çalıştırılmadı. İstek/yanıt formatı Anthropic Messages API'nin genel sözleşmesine göre yazıldı; gerçek anahtar eklendiğinde bir görev üzerinde "Adımlara böl" denenerek doğrulanmalı (bkz. README).

### 2026-09-01 — Faz 3 kurulumu (otonom oturum)
- **`service/DistractingApps.kt` (sabit paket adı listesi) SİLİNDİ**, yerine Room'da `DistractorAppEntity` tablosu geldi. Kullanıcı Ayarlar → "Dağıtıcı uygulamaları yönet" ekranından `PackageManager.queryIntentActivities` ile listelenen yüklü uygulamalar arasından seçim yapıyor. Bu, Android 11+ paket görünürlük filtrelemesi (`<queries>` manifest bloğu eklendi) gerektirdi — launcher intent'i sorgulamak için.
- **`DistractionDetector` artık dinamik**: sabit `Set<String>` yerine `suspend () -> Set<String>` provider alıyor, her poll'da Room'dan taze okuyor. Kullanıcı listeyi değiştirdiğinde servisi yeniden başlatmasına gerek yok.
- **Müdahale planlama mantığı Android'den tamamen izole edildi**: `domain/intervention/` paketi (InterventionTone, InterventionMessages, InterventionThrottle, InterventionPlanner) hiçbir Room/Service bağımlılığı taşımıyor — `FocusMonitorService` sadece Room entity'lerini bu paketin saf Kotlin tiplerine (`ActiveFocusSession`, `InterventionSettings`) eşleyip `InterventionPlanner.plan()`'a soruyor. Bu ayrım sayesinde "aktif oturum yokken tetiklenmiyor mu" gibi kurallar Robolectric/Room olmadan unit test edilebildi.
- **3 sabit ton seçeneği**: GENTLE (Nazik, varsayılan), DIRECT (Kısa ve net), PLAYFUL (Esprili — alay etmeyen, hafif bir dil). Hiçbiri öğrenen/kişiselleşen değil, roadmap.md'de bu v2'ye ertelenmişti.
- **Cooldown varsayılanı 5 dakika**, Ayarlar'dan 1/5/10/15 dakika arasından seçilebiliyor (`COOLDOWN_OPTIONS_MINUTES`). Aynı paket adı için ayrı ayrı takip ediliyor (`InterventionThrottle`, bellekte, servis her başladığında sıfırlanıyor — kalıcı olması gerekmiyor).
- **FocusSession artık opsiyonel bir görevle ilişkilendirilebiliyor** (`FocusSessionEntity.taskTitle: String?`). Odak ekranında kullanıcı tamamlanmamış görevler arasından seçim yapabiliyor veya "Genel odaklanma" ile görev seçmeden başlayabiliyor. `plannedDurationMinutes` şimdilik sabit 25dk (`FocusSessionRepository.DEFAULT_PLANNED_DURATION_MINUTES`) — gerçek zamanlayıcı UI'ı Faz 4'ün kapsamı, kullanıcıya henüz gösterilmiyor.
- **"Göreve dön" bildirim aksiyonu**: `MainActivity` artık `EXTRA_OPEN_FOCUS` intent extra'sını okuyup (`onCreate` VE `onNewIntent` — uygulama kapalıyken de, arka planda açıkken de çalışsın diye) Compose tarafına bir `MutableState<Boolean>` ile iletiyor; `FocusAssistNavHost` bunu görünce Odak sekmesine navigate edip state'i sıfırlıyor.
- **`UserPreferencesEntity.gentleToneEnabled` (Boolean, Faz0/1'den kalma kullanılmayan alan) `interventionTone` (String) + `interventionCooldownMinutes` (Int) ile DEĞİŞTİRİLDİ**. `nudgePollingIntervalSeconds` alanına KASITLI OLARAK dokunulmadı (bkz. yukarıdaki polling notu) — farklı bir kavram, karıştırılmasın diye entity'nin kendi dokümantasyonuna da yazıldı. Room versiyonu 2→3, yine `fallbackToDestructiveMigration` (v1 henüz yayınlanmadı).
- **`FocusViewModel`'in "izleniyor mu" durumu Room'daki açık FocusSession satırına bakıyor, gerçek servis durumuna değil** — bilinen bir sınırlama, bkz. TESTING.md "Bilinen Sınırlamalar". Servisin fiilen çalışıp çalışmadığını (ör. ActivityManager üzerinden) kontrol etmek bu fazın kapsamı dışında bırakıldı, aşırı mühendislik olurdu.
- **Zamanlayıcı/pil ölçüm testi bu oturumda YAPILAMADI** (önceki fazlarda olduğu gibi — bağlı cihaz/emulator yok). "Göreve dön" aksiyonunun gerçek bir cihazda (özellikle uygulama tamamen kapalıyken) beklendiği gibi çalıştığı da doğrulanamadı — TESTING.md § 7.2'de manuel adım olarak bırakıldı.

### 2026-09-01 — Faz 4 kurulumu (otonom oturum)
- **Zamanlayıcı durum makinesi Android'den tamamen izole** (`domain/timer/FocusTimerEngine` + `TimerState`/`TimerPhase`), Faz 3'teki `domain/intervention/` ile aynı desen: saf Kotlin, Room/Service/Compose bağımlılığı yok, unit test edilebilir. `FocusViewModel` bunu bir `viewModelScope` coroutine'i içinde her 1 saniyede bir `tick()` çağırarak sürüyor.
- **Görsel stil**: dairesel, tek renkli, dolan bir halka (Canvas `drawArc`, `StrokeCap.Round`) + ortada mm:ss geri sayım + faz etiketi. `animateFloatAsState` gibi bir animasyon API'si KASITLI OLARAK kullanılmadı — roadmap.md'nin "sade ve güvenilir, karmaşık animasyon değil" isteğiyle uyumlu, her state güncellemesinde düz bir recomposition/redraw yeterli.
- **Varsayılan süreler: 25dk odak / 5dk mola** (klasik Pomodoro'yla aynı sayılar ama SABİT DEĞİL) — `UserPreferencesEntity.focusDurationMinutes`/`breakDurationMinutes`, Ayarlar'da iki `Slider` ile serbestçe değiştirilebiliyor (odak 5-90dk, mola 1-30dk aralığında, kademeli sabit seçenekler değil). Tiimo'nun ayarlanamayan mola şikayetine doğrudan cevap (research-report.md).
- **Odak→Mola geçişi otomatik, Mola→Odak geçişi OTOMATİK DEĞİL**: `FocusTimerEngine.advancePhaseIfFinished` FOCUS bitince BREAK'e geçiyor ama BREAK bitince yeni bir FOCUS başlatmıyor — kullanıcı kararı. Bu guilt-free ilkesinin doğrudan bir uygulaması: zamanlayıcı kullanıcıyı bir sonraki oturuma zorlamıyor.
- **Mola bir foreground service DEĞİL**: sadece `FocusViewModel`'in `viewModelScope`'unda çalışan bir ticker. Odak fazı hâlâ `FocusMonitorService` tarafından güvence altında (dikkat dağınıklığı algılama kritik); mola sadece görsel bir geri sayım olduğu için ayrı bir foreground service kurmak bu fazın gereksinimine göre aşırı mühendislik olurdu. ~~Bilinen sınırlama: uygulama işlemi mola sırasında öldürülürse "Mola bitti" bildirimi gelmeyebilir~~ **ÇÖZÜLDÜ (2026-09-01, güvenilirlik düzeltmesi oturumu)** — bkz. aşağıdaki yeni bölüm.
- **`FocusViewModel.isMonitoring`'e (ve onu set eden satırlara) DOKUNULMADI** — kullanıcı talimatı gereği. Bunun yerine FocusScreen'in UI dallanması `isMonitoring` yerine yeni `timerState` StateFlow'una taşındı: `timerState != null` hem FOCUS hem BREAK fazını kapsıyor, `isMonitoring` ise sadece "servis aktif mi"yi gösteriyor (BREAK sırasında false olur çünkü `onFocusPhaseCompleted()` servisi durduruyor) — ikisi artık farklı şeyleri temsil ediyor, bu kasıtlı ve doğru bir ayrım.
- **`FocusSessionRepository.startSession` artık `plannedDurationMinutes` parametresi alıyor** (varsayılan hâlâ `DEFAULT_PLANNED_DURATION_MINUTES = 25`, sadece parametre atlanırsa/testlerde kullanılıyor). `FocusViewModel.startMonitoring` artık kullanıcının Ayarlar'da seçtiği süreyi geçiyor.
- **Guilt-free görev durumu**: Task'ın bir bitiş tarihi/due-date'i yok (v1'de hiç eklenmedi, kapsam dışı) — bu yüzden "kaçırılmış görev" yerine `TaskUiStatus.WAITING` (oluşturulma zamanına göre, 3 gün eşiği) kullanıldı: gerçek bir due-date özelliği DEĞİL, sadece "bir süredir listede duran görev" için nötr bir görsel ipucu (hafif arka plan tonu + "Bu görev bekliyor" metni, kırmızı/ünlem yok). `TaskUiStatus` enum'unda ceza ima eden bir değer (FAILED/OVERDUE/MISSED) olmadığı `TaskStatusEvaluatorTest`'te açıkça doğrulandı.
- **Erken durdurma özeti**: `FocusViewModel.stopMonitoring()` artık `endActiveSession()` çağrılmadan ÖNCE aktif oturumu okuyup elapsed dakikayı hesaplıyor, nötr bir `SessionSummary` state'i yayınlıyor ("Oturumu bitirdin. X dakika odaklandın.") — bu, mevcut `_isMonitoring`/`endActiveSession()`/`FocusMonitorService.stop()` çağrılarının SIRASINA veya SEMANTİĞİNE dokunmadan, sadece çevresine eklendi.
- **Zamanlayıcı ve guilt-free UI bu oturumda gerçek cihazda görsel olarak DOĞRULANAMADI** (bağlı cihaz/emulator yok, önceki fazlarda olduğu gibi). Manuel test adımları TESTING.md § 8'e eklendi.

### 2026-09-01 — Mola bildirimi güvenilirlik düzeltmesi (Faz 4 sonrası, otonom oturum)
Bu bir Faz numarası değil — Faz 5'e geçmeden önce yapılan bir güvenilirlik düzeltmesi.
- **Kalıcı state = Room, DataStore DEĞİL**: yeni bir `TimerStateEntity` (`timer_state` tablosu, tek satırlık singleton — `UserPreferencesEntity` ile aynı desen) eklendi. DataStore yerine Room seçildi çünkü proje zaten tamamen Room üzerine kurulu (6 entity, tutarlı bir repository deseni var); ayrı bir persistence mekanizması eklemek gereksiz karmaşıklık olurdu. Room versiyonu 4→5, yine `fallbackToDestructiveMigration` (v1 henüz yayınlanmadı).
- **Kalıcı state SADECE FAZ BAŞLANGICINDA yazılıyor, her tick'te DEĞİL**: kalan süre her zaman "şimdi - kayıtlı başlangıç zamanı" hesabından türetilebiliyor (`domain/timer/TimerStateReconstructor`, saf Kotlin, unit test edilebilir). FOCUS'tan BREAK'e doğal geçişte bile kalıcı satır YENİDEN YAZILMIYOR — reconstructor, orijinal FOCUS kaydından "şu an aslında BREAK fazındayız, X kalan" sonucunu her seferinde doğru kaskadla türetiyor. Bu, gereksiz Room yazımlarından kaçınan bilinçli bir basitleştirme.
- **WorkManager = tek "Mola bitti" bildirim kaynağı**: `BreakOverWorker`, oturum BAŞLADIĞI anda (kullanıcının önerdiği gibi "mola başladığında" DEĞİL) gecikmesi `odakSüresi + molaSüresi` olacak şekilde `enqueueUniqueWork(..., ExistingWorkPolicy.REPLACE, ...)` ile kuyruğa alınıyor. Gerekçe: eğer sadece mola başladığında (FOCUS→BREAK geçiş anında) kuyruğa alınsaydı, uygulama süreci FOCUS fazının ortasında öldürülüp bir daha hiç açılmazsa bu geçiş hiç gerçekleşmez ve iş asla kuyruğa alınmazdı — bildirim tamamen kaybolurdu. Oturum başında planlamak bu riski tamamen ortadan kaldırıyor. **Bu, kullanıcının talimatındaki öneriden kasıtlı bir sapma** — daha sağlam olduğu için tercih edildi.
- **Çift bildirim önlendi**: bellekteki ticker (`FocusViewModel.onBreakPhaseCompleted`) artık kendi "Mola bitti" bildirimini GÖSTERMİYOR — sadece kalıcı state'i temizliyor. Uygulama açıkken de kapalıyken de tek bildirim kaynağı `BreakOverWorker.doWork()`. `doWork()` içindeki `endActiveSession()`/`timerStateRepository.clear()` çağrıları idempotent (zaten yapılmışsa no-op) — hem bellek hem WorkManager yolu güvenle iç içe geçebiliyor.
- **İptal noktaları**: `stopMonitoring()` (kullanıcı erken durdurursa, FOCUS veya BREAK fazının herhangi birinde) `BreakOverWorker.cancel()` çağırıyor. Yeni bir oturum başlarsa `ExistingWorkPolicy.REPLACE` zaten eskisini otomatik değiştiriyor, ayrı bir cancel çağrısına gerek yok.
- **`FocusViewModel.isMonitoring`'e YİNE dokunulmadı** — kullanıcı talimatı gereği (bkz. "Bekleyen Kararlar", bu oturumda o listeden hiçbir madde kaldırılmadı, hepsi hâlâ geçerli). Restore akışında FOCUS→BREAK kaskadı tespit edilirse `_isMonitoring.value = false` set ediliyor ama bu, zaten var olan `onFocusPhaseCompleted()`'daki AYNI satırın restore yolundan da tetiklenmesi — mekanizma değişmedi, sadece bir tetikleme noktası daha eklendi.
- **WorkManager versiyonu 2.9.1** (en güncel 2.11.2 DEĞİL) — aynı Faz0/1'deki compileSdk 36 sınırlaması nedeniyle, bu oturumdaki diğer androidx kütüphaneleriyle aynı nesil seçildi, ilk denemede sorunsuz derlendi.
- **`BreakOverWorkerSchedulerTest` (androidTest, WorkManagerTestInitHelper kullanıyor) bu oturumda ÇALIŞTIRILAMADI** — bağlı cihaz/emulator yok (önceki fazlardaki `TaskDaoTest` ile aynı durum). Sadece derlendiği doğrulandı (`compileDebugAndroidTestKotlin`). Gerçek cihazda `./gradlew connectedAndroidTest` ile çalıştırılmalı.
- **Reboot senaryosu test EDİLEMEDİ** — WorkManager'ın kalıcı işleri dokümantasyonuna göre reboot sonrası hayatta kalıyor (kütüphanenin kendi manifest'i BOOT_COMPLETED'ı otomatik ele alıyor, bizim eklediğimiz bir kod/izin yok), ama gerçek cihazda fiilen doğrulanmadı — bkz. TESTING.md § 8.4.

### 2026-09-01 — Faz 5 kurulumu (otonom oturum)
- **Ücretsiz/premium ayrımı**: bulut tabanlı AI görev parçalama (`ClaudeTaskBreakdownProvider`) PREMIUM — her çağrının gerçek bir API maliyeti var. Yerel kural motoru, dikkat dağınıklığı ajanı, zamanlayıcı, görev listesi HER ZAMAN ÜCRETSİZ — bunlar farklılaşma noktası, kilitlemek "aha momenti"ni engellerdi. Kullanıcının önerdiği mantık aynen kabul edildi, değiştirilmedi.
- **`RevenueCatInitializer`'daki eski hardcoded `"TODO_REVENUECAT_PUBLIC_SDK_KEY"` sabiti KALDIRILDI**, Anthropic anahtarıyla (Faz 2) AYNI desene taşındı: `local.properties` → `BuildConfig.REVENUECAT_API_KEY`. Eski hâli gerçek bir anahtarın kaynağa gömülmesini gerektiriyordu (git'e commit edilme riski) — bu, Faz 5'in gerçek çalışması için düzeltilmesi gereken bir önkoşuldu, kapsam dışına atmak yerine düzeltildi.
- **`SubscriptionRepository` soyutlaması** (`domain/billing/`, Faz 3/4'teki `domain/intervention/`/`domain/timer/` ile aynı desen: saf Kotlin arayüz + model'ler). İki implementasyon: `RevenueCatSubscriptionRepository` (gerçek SDK, AAR'ı decompile edip API'sini doğrulayarak yazıldı — `Purchases.sharedInstance.{purchase, restorePurchases, getOfferings, awaitCustomerInfo}`, `CustomerInfo.entitlements.active["premium"]`) ve `FakeSubscriptionRepository`.
- **`FakeSubscriptionRepository` HEM test hem üretim varsayılanı**: gerçek RevenueCat anahtarı yoksa (`RevenueCatInitializer.isConfigured() == false`) `FocusAssistApplication` bunu kullanır — her zaman FREE ile başlar, sunucu çağrısı yapmaz (Anthropic/RevenueCat init placeholder'larıyla aynı "güvenli varsayılan" deseni). Paywall'da SADECE bu kullanılıyorken görünen bir "Test modu" anahtarı (`simulatePurchase`) eklendi — gerçek bir satın alma olmadan TÜM UI akışını (paywall, entitlement gating, ayarlar) uçtan uca test edebilmek için. Gerçek kullanıcıya asla gösterilmez (repository türüne göre koşullu).
- **Entitlement kontrolü `TaskBreakdownRepository`'ye DEĞİL, çağrı zamanına bağlı bir parametreye taşındı**: `getBreakdown(taskTitle, allowCloud: Boolean = true)`. Repository billing'i hiç bilmiyor — `TaskBreakdownViewModel` normal akışta `subscriptionRepository.status.value.isPremium`'u geçiyor, onboarding demo ekranı ise HER ZAMAN `allowCloud = true` geçiyor (roadmap.md: "deneme süresi boyunca bulut özelliği kısıtlama olmadan göster"). Varsayılan `true` — mevcut çağrı yerleri (var olan testler dahil) değişmeden çalışmaya devam ediyor.
- **RevenueCat purchase API'si `purchasePackage()` DEĞİL, modern `purchase()` + `PurchaseParams.Builder` kullanıyor** — eski API derleme sırasında deprecated uyarısı verdi, düzeltildi.
- **Paket eşleştirme `offering.annual`/`offering.lifetime` convenience getter'larıyla (paket TÜRÜNE göre), tam ürün ID string'ine göre DEĞİL** — daha sağlam (Play Console'da ürün ID'si RevenueCat dashboard'da farklı bir paket adıyla sarmalanabilir). Placeholder Play Console ürün ID'leri (`focusassist_annual`, `focusassist_lifetime`) sadece dokümantasyon/README amaçlı, kodda doğrudan referans edilmiyor.
- **Fiyatlandırma: Yıllık $49.99 (7 gün deneme), Ömür boyu $89.99** — kullanıcının verdiği aralıkların ($39-59 / $79-99) ortasına yakın, sabit metin olarak Paywall'a gömüldü (gerçek ürün yok, dinamik fiyat çekilemiyor). TODO: gerçek ürünler tanımlandığında `StoreProduct.price.formatted` ile değiştirilmeli.
- **Onboarding karmaşık bir pager kütüphanesi kullanmıyor** — Faz 4'teki zamanlayıcı widget'ındaki "sade ve güvenilir" kararıyla tutarlı, basit bir `step: Int` state'iyle 3 ekran arasında geçiş yapılıyor.
- **`UserPreferencesEntity.hasCompletedOnboarding` eklendi** (Room versiyonu 5→6, yine `fallbackToDestructiveMigration`). `FocusAssistNavHost` ilk Room okumasını bekleyip (`collectAsState(initial = null)`, null iken hiçbir şey render etmiyor) start destination'ı buna göre seçiyor.
- **Paywall tonu**: geri sayım/FOMO YOK, her zaman kolay kapatılabilir (X düğmesi + "Atla"), "Satın Alımları Geri Yükle" zorunlu Play Store gereksinimi olarak eklendi, otomatik yenilenme/iptal metni görünür (Play Store politika gereksinimi).
- **Gerçek satın alma akışı bu oturumda hiç test EDİLEMEDİ** (gerçek anahtar/ürün yok). `RevenueCatSubscriptionRepository`'nin doğruluğu sadece AAR'ın gerçek API yüzeyini (javap ile decompile edilerek) inceleyip ona göre yazılarak sağlandı, çalıştırılarak doğrulanmadı. `FakeSubscriptionRepository` ile TÜM UI akışı (onboarding, paywall, entitlement gating, ayarlar) doğrulandı.

### 2026-09-01 — Faz 6 kurulumu (otonom oturum, kod-tarafı Test/ASO/Lansman işleri)
Bu görevde gerçek bir Play Console hesabına, imzalama sertifikasına veya RevenueCat anahtarına
KASITLI OLARAK dokunulmadı/istenmedi — amaç, bu bilgiler eklendiğinde tek yapılması gerekenin
"değerleri yapıştırıp yüklemek" olacağı bir hazırlık bırakmaktı.
- **Play Store listing dili İNGİLİZCE seçildi** (`docs/play-store-listing.md`) — research-report.md'deki ASO bulguları (Google Play'in İngilizce/global aramaları: "focus timer" KD 14, "adhd task manager" trafik 69) doğrudan İngilizce terimlere dayanıyor; uygulamanın kendisi ve iç dokümantasyon Türkçe kalmaya devam ediyor, bu sadece bir pazarlama dili kararı. Title 29/30, short description 78/80, full description 2236/4000 karakter — hepsi `wc -c` ile doğrulandı.
- **Release imzalama = Anthropic/RevenueCat anahtarlarıyla AYNI güvenli desen**: `local.properties` → 4 ayrı özellik (`release.store.file/password`, `release.key.alias/password`). Dördü de doluysa gerçek imzalama; biri bile eksikse `signingConfig` HİÇ ATANMIYOR (debug keystore'a fallback YAPILMIYOR) — AGP bu durumda `app-release-unsigned.apk` üretiyor. Bu, kullanıcının talimatındaki "imzasız haliyle derlensin" ifadesine tam karşılık geliyor; ilk tasarımda debug-signing'e fallback düşünülmüştü ama daha literal/doğru olan bu seçildi.
- **Release build type artık `isMinifyEnabled = true` + `isShrinkResources = true`** (önceden `false`'tu, Faz 0'dan beri hiç değiştirilmemişti). `./gradlew assembleRelease` İLK DENEMEDE R8 hatası vermeden derlendi — Room/Compose/OkHttp/RevenueCat/WorkManager'ın kendi consumer-rules.pro'ları yeterli oldu, `proguard-rules.pro`'ya ekstra `-keep` kuralı eklemeye gerek kalmadı. **Ama bu sadece "derleniyor" demek — imzalı release APK gerçek bir cihazda hiç ÇALIŞTIRILMADI** (minify'ın runtime'da bir şeyi kırıp kırmadığı bilinmiyor), bkz. launch-checklist.md.
- **Versiyonlama şeması**: `versionName` (semver) tek doğruluk kaynağı, `versionCode` ondan türetiliyor (`major*10_000 + minor*100 + patch`). Basit tutuldu (git tag/CI otomasyonu YOK — henüz bir remote/CI çalıştırması yok, eklemek bu aşamada aşırı mühendislik olurdu).
- **`CHANGELOG.md` v0.1.0 girişi Faz 0-6'nın TÜMÜNÜ özetliyor** (kullanıcı talimatı gereği tek bir ilk giriş, faz faz ayrı girişler değil — henüz hiçbir sürüm yayınlanmadığı için hepsi aynı "henüz yayınlanmadı" sürüme ait).
- **Gizlilik politikası "henüz aktif değil" notları kaldırıldı**: Faz 2 (Anthropic'e giden görev metni) ve Faz 5 (RevenueCat'e giden anonim abonelik verisi) artık kodda gerçekten var, taslak buna göre güncellendi. Hâlâ açıkça "hukuki tavsiye değildir, yayın öncesi gözden geçirilmeli" notu taşıyor — bu YAPAY ZEKA TARAFINDAN YAZILAN bir metnin hukuki geçerliliği olamayacağı için bilinçli bir sınır.
- **`docs/launch-checklist.md` — bu fazın ana çıktısı**: roadmap.md Faz 6, CLAUDE.md "Bekleyen Kararlar" (4 madde) ve TESTING.md'deki (§1-9) TÜM "test EDİLEMEDİ" notlarıyla tek tek çapraz kontrol edilerek oluşturuldu, hiçbir madde atlanmadı. RevenueCat entegrasyonu için özellikle "resmi Kotlin quickstart dokümanıyla karşılaştır" notu eklendi (javap ile decompile edilerek yazıldığı için ekstra dikkat gerektiriyor).
- **Ekran görüntüleri, feature graphic, gerçek marka simgesi bu oturumda ÜRETİLMEDİ** — bağlı bir cihaz/emulator yok, ve marka/görsel tasarım kod yazmaktan farklı bir beceri seti; launch-checklist.md'de açık bir madde olarak bırakıldı.
- **CLAUDE.md "Bekleyen Kararlar" bölümündeki dört maddeye DOKUNULMADI** — kullanıcı talimatı gereği, bu görevle ilgileri yoktu. Hepsi launch-checklist.md § 2-3'te referans veriliyor ama içerikleri değiştirilmedi.

## Bekleyen Kararlar / Test Aşamasında Gözden Geçirilecekler
Sadece gerçekten açık olan maddeler — çözülmüş/doğrulanmış olanlar için bkz. aşağıdaki "Çözülmüş /
Doğrulanmış Kararlar" bölümü.

- **RevenueCatSubscriptionRepository gerçek bir RevenueCat anahtarı/ürünüyle hiç test edilmedi**
  (bkz. Faz 5 notu) — **HÂLÂ EN RİSKLİ KALAN MADDE.** Play Console hesabı ($25 tek seferlik ücret)
  henüz açılmadı. Implementasyon AAR'ı `javap` ile decompile edip API yüzeyini inceleyerek yazıldı
  (resmi dokümantasyondan değil, bu proje eğitim kesim tarihinin ötesinde olduğu için) — bu yüzden
  gerçek anahtar/ürünlerle test edilene kadar özellikle dikkatli gözden geçirilmeli. Gerçek anahtar
  ve Play Console ürünleri eklendiğinde satın alma, geri yükleme ve entitlement senkronizasyonunun
  uçtan uca çalıştığı doğrulanmalı.
- **Pil tüketimi hâlâ güvenilir şekilde ölçülmedi.** 2026-09-02'deki fiziksel cihaz turunda denendi
  ama cihaz adb için USB'ye bağlı kalmak zorunda olduğundan (şarj oluyordu — pil yüzdesi 10dk'da
  %96→%97 çıktı) sonuç geçersizdi. Gerçek bir ölçüm ya kablosuz (TCP/IP) adb ile ya da kullanıcının
  kabloyu çıkararak yapacağı manuel 1 saatlik testle (TESTING.md § 4) mümkün — hâlâ AÇIK.
- **ClaudeTaskBreakdownProvider gerçek bir API anahtarıyla hiç test edilmedi** (bkz. Faz 2 notu) —
  **düşük öncelikli kalan madde.** Gemini paralel sağlayıcısı (`ACTIVE_CLOUD_PROVIDER = GEMINI`)
  ücretsiz ve gerçek cihazda 8/8 testle doğrulanmış durumda olduğu sürece bu acil değil — ama
  Claude'un kendisi (kod hiç değişmedi, sadece şu an aktif olan sağlayıcı o değil) hâlâ hiç
  çalıştırılmadı. Gerçek anahtar eklendiğinde istek/yanıt formatının Anthropic Messages API ile
  uyumlu olduğu doğrulanmalı; ilk denemede hata alınırsa önce `parseSteps` içindeki JSON çıkarma
  mantığını kontrol et.

## Çözülmüş / Doğrulanmış Kararlar
Bu maddeler daha önce "Bekleyen Kararlar"daydı, 2026-09-02'deki fiziksel cihaz test turunda gerçek
kanıtla doğrulandı/çözüldü — detaylı süreç için ilgili tarihli "Yeni Kararlar" bölümlerine bakın.

- **Polling aralığı (3sn)** — FocusMonitorService'teki UsageStatsManager polling aralığı sabit 3sn.
  **Kanıt**: fiziksel cihazda 3 farklı uygulamada ölçülen gerçek gecikme 885-2684ms (ortalama
  ~1545ms), hepsi beklenen aralıkta — bkz. TESTING.md "Otomatik Test Sonuçları" GÖREV 2. 8-10sn'ye
  çıkarmayı gerektiren kötü bir sonuç yok, değişiklik gerekmedi. **[2026-09-02]**
- **Bulut AI görev parçalama (Gemini pipeline)** — `GeminiTaskBreakdownProviderRealApiTest` +
  `TaskBreakdownFlowRealApiUiTest`. **Kanıt**: gerçek cihazda gerçek Gemini API'sine karşı **8/8 test
  başarılı (BUILD SUCCESSFUL)**. Kalite kontrolü, cache davranışı, hatalı-anahtar fallback'i, ve
  UI'daki "Bulut önerisi" etiketi hepsi doğrulandı. **[2026-09-02]** **ÖNEMLİ NOT**: bu,
  `ACTIVE_CLOUD_PROVIDER` şu an `GEMINI`'ye ayarlı olduğu için Gemini'yi doğruluyor —
  `ClaudeTaskBreakdownProvider`'ın kendisi hâlâ gerçek bir Anthropic API anahtarıyla hiç test
  edilmedi (bkz. yukarıdaki düşük öncelikli "Bekleyen Karar").
- **isMonitoring göstergesi (process-restart senaryosu)** — FocusViewModel'deki "izleniyor mu"
  göstergesi gerçek FocusMonitorService durumunu değil, Room'daki açık FocusSession satırını
  okuyordu; process öldürülüp yeniden açıldığında (restore akışı) FOCUS fazında
  `FocusMonitorService` hiç yeniden başlatılmıyordu. **Kanıt**: bug bulunup
  `FocusViewModel.restoreTimerIfNeeded()`'da düzeltildi, `dumpsys activity services` ile
  doğrulandı. **[2026-09-02]** Mimari not hâlâ teknik olarak geçerli (isMonitoring canlı servis
  durumunu değil, kayıtlı bir bayrağı okumaya devam ediyor) ama en tehlikeli somut sonucu (process
  ölümünden sonra sessizce duran izleme) giderildi. ("Servis tek başına ölür, Activity/process
  hayatta kalır" gibi daha dar bir senaryo adb ile — root olmadan — test edilemedi, bkz. TESTING.md
  GÖREV 4 — ama bu, kalan bir risk olarak kabul edilebilir küçüklükte.)
- **Mola bildirimi güvenilirliği** — WorkManager tabanlı "Mola bitti" bildirimi. **Kanıt**: gerçek
  bir süreç ölümüyle (`kill -9`, `force-stop` DEĞİL) test edildi, bildirim doğru geldi (guilt-free
  metinle). **[2026-09-02]**

### 2026-09-02 — Fiziksel cihaz otomatik test oturumu (otonom oturum)
Amaç: 5 bekleyen riskten 4'ünü (RevenueCat hariç) adb ile fiziksel cihazda mümkün olduğunca otomatik
test etmek. Detaylı sonuçlar TESTING.md "Otomatik Test Sonuçları" bölümünde; burada sadece kod
değişikliği gerektiren kararlar özetleniyor.
- **`domain/timer/QuickTestMode.kt` eklendi**: odak/mola sürelerini debug build'de saniyelere
  zorlayan bir geçit, `BuildConfig.DEBUG` ile korunuyor (release'de her zaman no-op). Tetikleyicisi
  (`app/src/debug/java/.../debug/QuickTestModeReceiver.kt` + `app/src/debug/AndroidManifest.xml`)
  AYRI bir debug kaynak setinde yaşıyor — release manifest'inde bileşen hiç yok, hem taze
  `assembleDebug` hem taze `assembleRelease` merge edilmiş manifestleri karşılaştırılarak doğrulandı.
  İki bağımsız güvenlik katmanı (kod + kaynak seti ayrımı) kasıtlı bir tasarım kararı.
- **`SettingsScreen`'e `verticalScroll` eklendi** — Column'da scroll modifier'ı yoktu, test cihazının
  çözünürlüğünde süre kaydırıcıları ve "Dağıtıcı uygulamaları yönet" satırı tamamen erişilemezdi.
  Gerçek bir kullanıcı-engelleyici bug, test sırasında keşfedilip düzeltildi.
- **`MainActivity`'ye `POST_NOTIFICATIONS` (Android 13+) çalışma zamanı isteği eklendi** — daha önce
  hiç istenmiyordu, bu yüzden fiziksel cihazda TÜM bildirimler (nazik hatırlatma, "Odak modu aktif",
  "Mola bitti") OS tarafından sessizce engelleniyordu. `dumpsys package`/`dumpsys notification` ile
  doğrulandı. `onCreate`'te SDK ≥ 33 ise `ActivityResultContracts.RequestPermission()` ile isteniyor,
  karmaşık bir "neden gerekli" ekranı v1 kapsamı dışı bırakıldı.
- **`FocusViewModel.restoreTimerIfNeeded()` düzeltildi** — yukarıdaki "Bekleyen Kararlar" notuna
  bakın. FOCUS fazında restore edilirken artık `FocusMonitorService.start()` + `_isMonitoring.value =
  true` çağrılıyor.
- Test edilen 3 uygulamadan biri (X/Twitter) giriş ekranına düştüğü için adb ile otomatik
  ilerletilemedi, Chrome ile değiştirildi — gerçek bir uygulama sınırlaması değil, sadece bu test
  oturumunun bir kısıtlaması.
- `adb shell am force-stop` ile `mola bitti` bildirimi test edilemedi (Android'in force-stop'u
  "durdurulmuş durum"a sokup TÜM zamanlanmış işleri iptal etmesi nedeniyle — platform kısıtlaması,
  uygulama hatası değil). Gerçek bir süreç ölümüne (`kill -9`, force-stop DEĞİL) daha yakın bir
  testte WorkManager güvenilirlik düzeltmesinin çalıştığı doğrulandı.
- Pil tüketimi ölçümü bu oturumda da (Faz 0'daki gibi) güvenilir şekilde YAPILAMADI — adb için cihaz
  USB'ye bağlı kalmak zorunda, bu da şarj oluyor olması demek (yüzde 10dk'da %96→%97 çıktı). Gerçek
  ölçüm kablosuz adb veya kullanıcının kabloyu çıkararak yapacağı manuel 1 saatlik testle mümkün.

### 2026-09-02 — Gemini paralel sağlayıcı ekleme (otonom oturum)
Amaç: ücretsiz/kartsız bir sağlayıcıyla TÜM AI görev parçalama akışını (network → JSON parse →
cache → UI → fallback) maliyetsiz uçtan uca doğrulayabilmek. `ClaudeTaskBreakdownProvider`'a hiç
DOKUNULMADI — yeni, PARALEL bir implementasyon eklendi.
- **`data/remote/CloudProviderConfig.kt` — sağlayıcı seçimi TEK bir yerden kontrol ediliyor**:
  `CloudProviderType` enum'u (`CLAUDE`/`GEMINI`) + `ACTIVE_CLOUD_PROVIDER` tek bir `val`. Değiştirmek
  (ör. Claude'a geri dönmek) SADECE bu değeri değiştirmek. Gerçek instance oluşturma mantığı saf
  Kotlin `CloudProviderFactory.create()`'e ayrıldı ki `FocusAssistApplication`'a (Android'e bağımlı,
  unit test edilemeyen) dokunmadan test edilebilsin — bkz. `CloudProviderConfigTest`.
- **`ACTIVE_CLOUD_PROVIDER` şu an `GEMINI`** — nedeni: ücretsiz, süresiz, kredi kartı gerektirmiyor,
  bu yüzden test/doğrulama amaçlı en düşük sürtünmeli seçenek. **Bu SADECE geçici bir doğrulama
  kararı, kalıcı bir production kararı DEĞİL.** Gemini'nin ücretsiz katmanında Google'ın
  girdi/çıktıyı model geliştirmek için kullanabildiği biliniyor (Anthropic'in ücretli API'sinde
  bu varsayılan olarak YAPILMIYOR) — bu, projenin "gizlilik-öncelikli" konumlandırmasıyla (bkz.
  `docs/privacy-policy-draft.md`, "hesapsız, yerel-öncelikli") tam örtüşmüyor. Gerçek kullanıcı
  verisiyle (görev başlıkları) kalıcı bir production kararı verilmeden önce bu husus AYRICA, bilinçli
  olarak değerlendirilmeli — muhtemelen ücretli/veri-kullanılmayan bir Gemini katmanına geçmek ya da
  Claude'a dönmek gerekecek. v1 lansmanından önce netleştirilmesi gereken bir TODO.
- **`GeminiTaskBreakdownProvider`** (`data/remote/gemini/`): ~~`gemini-2.5-flash-lite` modeli~~ **artık
  `gemini-3.5-flash-lite` (2026-09-02 düzeltmesi — bkz. "Gerçek cihaz testi hata düzeltmeleri"
  bölümü, gemini-2.5-flash-lite gerçek çağrıda HTTP 404 veriyordu)**. Model seçimi (ücretsiz katmanda
  en yüksek dakika başı istek limiti, Claude Haiku'nun buradaki rolüyle aynı gerekçe) hâlâ geçerli,
  sadece somut model ID'si değişti. Anthropic'in Messages API yanıt şeklinden (`content[].text`)
  FARKLI bir format kullanıyor —
  `candidates[0].content.parts[0].text` içine gömülü serbest metin, doğrudan kopyalanmadı. Kimlik
  doğrulama `x-goog-api-key` header'ıyla (URL query param'da DEĞİL — anahtarın loglara/URL geçmişine
  sızma riskini azaltmak için). `generationConfig.responseMimeType = "application/json"` istendi ama
  yine de Claude'daki gibi savunmacı '{'/'}' arama mantığı korundu (ücretsiz katmandaki modelin bunu
  her zaman tam uygulayacağı garanti değil).
- **`BuildConfig.GEMINI_API_KEY` — Anthropic/RevenueCat/keystore ile AYNI güvenli desen**:
  `local.properties` → `gemini.api.key=...` → `BuildConfig`. Asla kaynağa/git'e gömülmez.
- **Cache (`TaskBreakdownCache`) ve yerel kural motoru fallback'i HİÇ DEĞİŞMEDİ** — provider-agnostic
  tasarım doğrulandı, `TaskBreakdownRepository`'ye tek satır dokunulmadı. UI'daki "Bulut önerisi"
  etiketi de provider-agnostic kalmaya devam ediyor (kontrol edildi, zaten `BreakdownSource` enum'una
  bakıyordu, hangi sağlayıcı olduğunu hiç bilmiyor).
- **Test edilemeyen bir altyapı sorunu çözüldü (yan fayda)**: `org.json` Android'in kendi stub'ı
  olduğu için (bkz. Faz 2 notu) `ClaudeTaskBreakdownProvider`'ın JSON parse mantığı hiçbir zaman unit
  test edilememişti. `GeminiTaskBreakdownProviderTest`'in gerçek parse mantığını test edebilmesi için
  test classpath'ine json.org'un GERÇEK referans implementasyonu (`testImplementation`, ana koda
  etkisi yok) eklendi — bu artık Claude'un parse mantığını da test edilebilir kılıyor ama bu görev
  kapsamında Claude'a dokunulmadığı için ona test YAZILMADI.
- Gerçek bir Gemini API anahtarı olmadığı için bulut çağrısı bu oturumda uçtan uca test EDİLEMEDİ —
  sahte (network'süz) HTTP yanıtlarıyla `breakDown`/`parseSteps` unit test edildi (11 test: başarılı
  parse, markdown/prose sarmalı yanıt, eksik `candidates`/`parts`, boş `steps`, bozuk JSON, HTTP
  401/429). Gerçek anahtar eklendiğinde doğrulanması gereken adım TESTING.md'ye eklendi.

### 2026-09-02 — Gerçek Gemini API'sine karşı enstrümantasyon testleri (otonom oturum)
Amaç: artık `local.properties`'te gerçek bir `gemini.api.key` olduğu için, mock DEĞİL gerçek API'ye
karşı çalışan bir test paketi yazmak — cihaza bu oturumda erişim yoktu, testler kullanıcı tarafından
çalıştırılmak üzere hazırlandı. Detaylar TESTING.md § 6.2'de; burada sadece kararlar özetleniyor.
- **`GeminiTaskBreakdownProviderRealApiTest`** (`data/remote/gemini/`, androidTest): 3 gerçek API
  çağrısıyla sınırlı — (a) kalite kontrolü (3-8 adım, her biri ≥10 karakter, boş değil — sadece
  format değil gerçek bir içerik kontrolü), (b) cache doğrulaması (sayaç-tutan bir
  `TaskBreakdownProvider` sarmalayıcısıyla ikinci çağrının GERÇEKTEN API'ye gitmediği, "yanıt süresi
  kısaldı" gibi kırılgan bir zamanlama ölçümü YERİNE kesin bir call-count assertion'ı ile), (c)
  kasıtlı geçersiz anahtarla sessiz yerel-motora-düşme. Her testte taze bir bellek-içi Room DB
  kullanılıyor (cihazın gerçek/kalıcı verisini KİRLETMEMEK için).
- **`TaskBreakdownFlowRealApiUiTest`** (`ui/breakdown/`, androidTest, Compose UI test): gerçek
  `MainActivity` yerine `createComposeRule()` ile doğrudan `FocusAssistNavHost`'u (gerçek
  `FocusAssistApplication` singleton'ıyla, dolayısıyla gerçek `GeminiTaskBreakdownProvider`'la)
  barındırıyor — MainActivity'nin izin isteği gibi UI-dışı yan etkilerini devreye sokmadan. Bulut
  çağrısı premium gerektirdiği için (Faz 5 gating) `FakeSubscriptionRepository.simulatePurchase`
  ile premium simüle ediliyor (gerçek RevenueCat yoksa `assumeTrue` ile testi atlıyor, fail etmiyor).
  Test sonunda oluşturduğu görevi siler, premium/onboarding durumunu eski haline getirir.
- **`TaskListScreen`'e 3 `Modifier.testTag(...)` eklendi** (FAB, görev ekleme metin alanı, ve
  `task.id`'ye göre benzersiz breakdown ikon düğmesi) — sıfır davranış değişikliği, sadece testlerin
  cihazda BİRDEN FAZLA görev varken (ör. önceki test çalıştırmalarından kalanlar) doğru satırı
  güvenilir şekilde hedefleyebilmesi için. `task.id` bazlı tag seçildi (başlık bazlı DEĞİL) çünkü id
  Room tarafından garanti benzersiz.
- **`@RealApiTest` marker annotation eklendi** (`RealApiTest.kt`) — bu iki sınıfı işaretliyor, ileride
  biri `connectedAndroidTest`'i CI'a eklerse `notAnnotation` argümanıyla hariç tutulabilsinler diye.
  Bugün CI'da `connectedAndroidTest` hiç çalışmadığı için (bkz. `.github/workflows/ci.yml`) acil bir
  maliyet riski yok, bu sadece ileriye dönük bir koruma.
- **Bu oturumda GERÇEK bir sonuç ALINAMADI** — sadece `./gradlew assembleDebugAndroidTest` ile
  DERLENDİĞİ doğrulandı (bağlı cihaz/emulator yok, önceki fazlardaki `TaskDaoTest`/
  `BreakOverWorkerSchedulerTest` ile aynı durum). Yukarıdaki "Bekleyen Kararlar"a yeni bir madde
  eklendi — kullanıcı TESTING.md § 6.2'deki komutu çalıştırıp gerçek sonucu görene kadar Gemini
  pipeline'ının uçtan uca çalıştığı iddiası doğrulanmamış sayılmalı.

### 2026-09-02 — Gerçek cihaz testi hata düzeltmeleri (otonom oturum)
Kullanıcı § 6.2'deki testleri gerçek cihazda çalıştırdı, 3 hatayla karşılaştı. Tahmin etmeden,
gerçek Gemini API'sine `curl` ile doğrudan istek atarak (Bash'in internet erişimi var) KESİN kök
nedenler bulundu — aşağıdakiler doğrulanmış gerçekler, varsayım değil.

**HATA 1 — HTTP 404 (kök neden BULUNDU ve DOĞRULANDI)**: `gemini-2.5-flash-lite` modeli, ListModels
endpoint'inde hâlâ katalogda görünmesine rağmen, gerçek bir `generateContent` çağrısında Google'ın
kendi hata mesajıyla şunu döndürüyor: *"This model models/gemini-2.5-flash-lite is no longer
available to new users. Please update your code to use models/gemini-3.5-flash-lite..."* — yani
model KATALOGDA listelense bile bu API anahtarı için (muhtemelen "yeni kullanıcı" kademeli sunum
kısıtlaması nedeniyle) generateContent'te KULLANILAMIYOR. URL yapısı, `x-goog-api-key` header'ı,
`models/` önek deseni — hepsi zaten DOĞRUYDU, sorun SADECE model ID'siydi. **`gemini-3.5-flash-lite`
ile AYNI anahtara karşı doğrudan `curl` ile test edildi: HTTP 200, kaliteli Türkçe JSON yanıt geldi.**
`GeminiTaskBreakdownProvider.kt`'deki `MODEL_ID` bu değere güncellendi (README ve yukarıdaki karar
notu da güncellendi).

**HATA 2 — cache testinde `expected CLOUD but was LOCAL`**: ayrı bir hata DEĞİL, tahmin edildiği gibi
HATA 1'in doğrudan sonucuydu — HTTP 404 → `TaskBreakdownRepository` sessizce `LOCAL`'a düşüyordu →
test `CLOUD` bekliyordu. Model düzeltmesiyle otomatik olarak çözülmesi bekleniyor (bu oturumda cihaz
olmadığı için TEKRAR ÇALIŞTIRILARAK doğrulanamadı — kullanıcının bir sonraki çalıştırmasında
görülecek).

**HATA 3 — "Failed to instantiate test runner class ... AndroidJUnit4ClassRunner" (sadece
`TaskBreakdownFlowRealApiUiTest`'te, Gemini provider testi başarıyla ÇALIŞTI)**: `androidx.test:runner`
daha önce sadece `espresso-core` üzerinden TRANSİTİF olarak geliyordu (1.7.0). Bunu AÇIKÇA bir
`androidTestImplementation` bağımlılığı yapınca, derlenen `debugAndroidTest` manifest'inde SOMUT bir
fark DOĞRULANDI: `<uses-library android:name="android.test.runner" />`,
`androidx.test.core.app.InstrumentationActivityInvoker$BootstrapActivity/EmptyActivity/
EmptyFloatingActivity` aktiviteleri ve `androidx.test.orchestrator/services` için `<queries>` bloğu
artık merge edilmiş manifest'te var (öncesinde sadece `<instrumentation>` etiketi kontrol edilmişti,
bu ek bileşenler eksikti). Bu, `androidx.test:runner`'ın kendi manifest katkısının önceden düzgün
merge edilmediğinin somut kanıtı — standart, resmi olarak önerilen düzeltme (runner'ı transitif
bırakmak yerine açıkça bildirmek) uygulandı. **Cihazda gerçek bir çalıştırmayla TAM doğrulanamadı**
(bu oturumda cihaz yok) — ama manifest diff'i güçlü, somut bir kanıt.

Detaylar TESTING.md'de değişmedi (§ 6.2 hâlâ geçerli) — sadece model ID ve bağımlılık listesi
güncellendi. Diğer 3 bekleyen karara (polling, isMonitoring, RevenueCat) DOKUNULMADI.

### 2026-09-02 — HATA 3'ün GERÇEK kök nedeni (önceki teşhis YANLIŞTI, düzeltme)
**Önceki oturumdaki "androidx.test:runner'ı açıkça bildirmek manifest'i düzeltti" teşhisi
YANLIŞTI.** Kullanıcı düzeltmeyi gerçek cihazda tekrar denedi, AYNI hata devam etti. Bu sefer
tahmin edilmedi — `app/build/outputs/androidTest-results/connected/debug/TEST-V2247 - 15-_app-.xml`
ve aynı klasördeki `testlog/test-results.log` dosyaları okunup "Failed to instantiate test runner
class..." satırının ALTINDAKİ TAM `Caused by:` zinciri çıkarıldı. Gerçek kök neden:

```
Caused by: org.junit.runners.model.InvalidTestClassError: Invalid test class
'com.ardatuncay.focusassist.ui.breakdown.TaskBreakdownFlowRealApiUiTest':
1. Method taskBreakdownFlow_showsCloudBadge_afterRealGeminiCall() should be void
```

**Kesin sebep**: `TaskBreakdownFlowRealApiUiTest.kt`'deki `@Test` metodu
`fun taskBreakdownFlow_showsCloudBadge_afterRealGeminiCall() = runBlocking { ... }` şeklinde bir
İFADE GÖVDESİYDİ, ve `runBlocking` bloğunun SON ifadesi
`composeTestRule.onNodeWithText("Bulut önerisi").assertIsDisplayed()` idi — bu, Compose test
API'sinde `Unit` DEĞİL `SemanticsNodeInteraction` döndürüyor (zincirleme için). Bu yüzden
`runBlocking`'in tip parametresi `SemanticsNodeInteraction` olarak çıkarıldı, metodun kendisi de
`Unit` yerine bu tipi döndürür oldu — JUnit4'ün `@Test` metotları `void` olmalı kuralını ihlal etti.
JUnit bunu `InvalidTestClassError` olarak fırlattı, bu da `AndroidJUnit4ClassRunner`'ın constructor'ını
patlattı, bu da androidx.test'in genel/yanıltıcı "Failed to instantiate test runner class..." üst
seviye mesajıyla sarmalandı. **`GeminiTaskBreakdownProviderRealApiTest`'in tüm `@Test` metotları aynı
`= runBlocking { ... }` desenini kullanıyor ama HEPSİNİN son ifadesi zaten `assertEquals`/`assertTrue`
gibi gerçekten `Unit` döndüren çağrılar — bu yüzden SADECE bu bir dosya etkilendi, provider testleri
hiç sorunsuzdu (kullanıcının da doğruladığı gibi 8 testten 7'si zaten geçiyordu).**

**Düzeltme**: `fun taskBreakdownFlow_showsCloudBadge_afterRealGeminiCall(): Unit = runBlocking { ... }`
— dönüş tipi AÇIKÇA `Unit` olarak bildirildi. Kotlin, dönüş tipi açıkça `Unit` olarak bildirilen bir
ifade-gövdeli fonksiyonda, gövdenin gerçek değerini (Unit olmasa bile) sessizce atar — standart,
derlenen bir çözüm.

**Önceki "manifest diff güçlü kanıt" teşhisi neden yanlış yönlendirdi**: `androidx.test:runner`'ı
açıkça bildirmek gerçekten de merge edilmiş manifest'i değiştirdi (bu gözlem doğruydu) — ama bu
değişiklik OLAYLA NEDENSEL OLARAK İLİŞKİLİ DEĞİLDİ, sadece EŞ ZAMANLIYDI. Gerçek hata JUnit4'ün test
sınıfını DOĞRULAMA aşamasında (sınıf zaten yüklenmiş, sadece metot imzası geçersiz) oluşuyordu — bir
manifest/classloading sorunu hiç değildi. Ders: "bir değişiklik yapınca beklenmedik bir yan etki
gözlemlendi" gözlemi, o yan etkinin ASIL NEDEN olduğu anlamına gelmez — kesin kanıt için her zaman
gerçek stack trace'in TAMAMI (Caused by zinciri dahil) okunmalı, üstteki özet mesajın kendisi asla
yeterli değil (androidx.test bu üst mesajı HER TÜR runner-oluşturma hatası için aynı şekilde sarmalıyor).
`androidx.test:runner` bağımlılığı zararsız/iyi bir pratik olduğu için GERİ ALINMADI ama artık "hata
düzeltmesi" olarak değil, sadece genel bir netleştirme olarak anlaşılmalı.

Bu oturumda cihaz olmadığı için sadece `./gradlew assembleDebugAndroidTest` ile derlendiği doğrulandı
— **kullanıcının `connectedDebugAndroidTest`'i tekrar çalıştırıp gerçek sonucu görmesi gerekiyor.**

### 2026-09-02 — Marka tema sistemi + maskot "Kütük" uygulaması (otonom oturum)
Amaç: `design-reference/` altına export edilen Claude Design çıktısını (FocusAssist Screens.dc.html)
gerçek bir Compose ColorScheme/Typography/Shapes'e çevirip 5 ekrana (+ maskot) uygulamak. Değerler
TAHMİN EDİLMEDİ — HTML'deki gerçek hex/px/rgba değerleri birebir okunup kopyalandı.

- **Renk/tipografi/şekil sistemi HTML'den çıkarıldı, `claude-design-prompt.md`'deki özet tabloyla
  çapraz kontrol edildi**: bazı değerler (badge metin renkleri `#B9822E`/`#4F5A80`, ikincil metin
  `#A79E92`, toggle track off tonları) SADECE gerçek HTML'de vardı, brief'in özet tablosunda yoktu —
  bu yüzden "sadece brief'i oku" yeterli olmazdı, gerçek CSS'i incelemek gerekliydi.
- **Fontlar (Sora/Inter) `fonts.gstatic.com`'dan GERÇEKTEN indirilip `res/font/`'a gömüldü**
  (downloadable-fonts API DEĞİL) — google/fonts GitHub deposunda artık sadece variable font
  (`Sora[wght].ttf`) vardı, statik ağırlık dosyası yoktu; `fonts.googleapis.com/css2` API'sine eski
  bir tarayıcı User-Agent'ıyla (`Mozilla/5.0 ... Safari/534.30`, WOFF2 yerine TTF döndürür) istek
  atılarak 6 gerçek statik TTF (Sora 500/600/700, Inter 400/500/600) elde edildi. Bu, çevrimdışı-
  öncelikli felsefeyle tutarlı — ilk açılışta ağ bağlantısı gerektiren bir font indirme akışına
  bağımlı kalınmadı.
- **Material You dinamik rengi (`dynamicColor` parametresi) Theme.kt'den TAMAMEN kaldırıldı** — brief:
  "Material You'nun mevcut varsayılan moru tamamen kaldırılsın". `CircularTimerView`,
  `Switch`/`RadioButton` gibi mevcut composable'lar ZATEN `colorScheme.primary`/`.tertiary` gibi
  Material3 ROLLERİNİ kullanıyordu — kod hiç değişmeden, sadece bu rollerin renkleri değişerek
  otomatik amber/periwinkle'a döndüler (odak halkası, mola halkası, tüm switch/radio'lar).
- **Maskot "Kütük" (design-reference'te 1c/final seçim) 4 pozda (Onboarding/Focus/Break/Celebration)
  vector drawable olarak elle çevrildi** (`res/drawable/` + `res/drawable-night/`, runtime tint YOK —
  Android'in `-night` qualifier'ı ile otomatik tema eşleşmesi). SVG `rect`/`circle` → VectorDrawable
  `pathData` dönüşümü standart rounded-rect/iki-yarım-ark formülleriyle elle yapıldı (Compose Canvas
  ile runtime çizim YERİNE gerçek kaynak dosyaları tercih edildi — kullanıcı talebi "res/drawable
  altına yerleştir").
- **GÖREV 4 (maskot ↔ FocusTimerEngine bağlantısı)**: `FocusScreen`'deki `PhaseMascot` composable'ı
  doğrudan `TimerState.phase`'e (`TimerPhase.FOCUS`/`BREAK`) bakıyor — ayrı bir state/flag icat
  edilmedi, zaten var olan zamanlayıcı durum makinesi kullanıldı.
- **"Görev Tamamlama" (5. ekran) daha önce hiç var olmayan yeni bir UI anıydı** — reference'te ayrı
  bir "screen" olarak tasarlanmıştı ama uygulamada karşılığı yoktu (görev işaretleme sadece üstü
  çizili göstermekle kalıyordu). ADDITIVE olarak eklendi: `TaskListViewModel.toggleDone()`'a
  DOKUNULMADI, sadece parent composable'da "false->true" geçişini yakalayan bir kutlama overlay'i
  eklendi (geri açarken tetiklenmiyor). Konfeti sabit/statik (parçacık animasyonu DEĞİL) — brief:
  "kısa ve sık olmayan bir an".
- **`TaskListScreen`'deki guilt-free "bekliyor" durumu için renk mantığı düzeltildi**: eski kod
  `colorScheme.surface` (normal) vs `.surfaceVariant` (bekleyen) kullanıyordu; yeni palette'te
  `surface` sayfa zeminiyle AYNI olduğu için bu, normal satırların kart görünümünü tamamen
  kaybetmesine yol açardı. Bunun yerine TÜM satırlar `surfaceVariant` (kart tonu) kullanıyor,
  bekleyen durumu ayırt etmek için üzerine `colorScheme.outline` (marka paletindeki özel "bekleyen
  durum" nötr rengi) %18 alfa ile bindiriliyor — kırmızı/ceza YOK, guilt-free ilke korundu.
- **Görevlerim ve Ayarlar ekranlarında maskot KASITLI OLARAK yok** — brief: "yoğun bilgi ekranları
  sade kalmalı, maskot/canlı renkler bu ekranları domine etmesin".
- **Bu oturumda gerçek cihazda GÖRSEL olarak DOĞRULANAMADI** (bağlı cihaz yok) — sadece
  `testDebugUnitTest`/`lintDebug`/`assembleDebug`/`assembleDebugAndroidTest`/`assembleRelease`
  temiz derlendi. Font render kalitesi, mascot vector path'lerinin piksel-doğruluğu, gradient/
  confetti konumlandırması kullanıcı tarafından cihazda görsel olarak kontrol edilmeli.

### 2026-09-03 — Görünüm (Açık/Koyu) tema seçici + tam ColorScheme rol denetimi (otonom oturum)

**GÖREV 1 — Görünüm seçici**: design-reference mockup'ında var olan ama hiç implement edilmemiş bir
özellik gerçekten inşa edildi. `UserPreferencesEntity.themePreference` (String, Room v6→7) üç durumu
(`SYSTEM`/`LIGHT`/`DARK`, bkz. `domain/theme/ThemePreference.kt`) InterventionTone ile aynı deseni
kullanıyor. Karar mantığı (`resolveDarkTheme(preference, systemDark)`) Compose'a bağımlı olmayan saf
bir fonksiyona ayrıştırıldı ki `isSystemInDarkTheme()` çağrısına dokunmadan unit test edilebilsin
(`ThemePreferenceTest`, 5 test). `FocusAssistTheme`'in imzası `darkTheme: Boolean` yerine
`themePreference: ThemePreference` alacak şekilde değişti; `MainActivity` Room'daki tercihi
`collectAsState` ile canlı okuyup geçiyor — kullanıcı Ayarlar'da seçimi değiştirdiği anda
recomposition tetikleniyor, **uygulamayı yeniden başlatmaya gerek yok**. Ayarlar ekranına mevcut
Ton/Cooldown bölümleriyle AYNI RadioButton+SettingsGroup deseninde bir "Görünüm" bölümü eklendi
(mockup'ta sadece Açık/Koyu vardı, kullanıcı talimatı gereği üçüncü SYSTEM seçeneği de eklendi).

**Cihazda GERÇEKTEN test edildi** (tahmin değil): `adb install -r` ile kurulum, Ayarlar > Görünüm'de
sırasıyla Sistem/Açık/Koyu seçildi, her birinde uygulamanın (NavigationBar, arkaplan, metin
renkleri) anında değiştiği doğrulandı; ardından "Koyu" seçiliyken `adb shell am force-stop` +
yeniden açma ile tercihin Room'da kalıcı olduğu (uygulama koyu açıldı) doğrulandı. Ekran görüntüleri
`TESTING.md`'ye eklendi: Ayarlar > Görünüm bölümü + Açık temada Görevlerim ekranı.

**GÖREV 2 — Tüm M3 ColorScheme rollerinin denetimi**: `androidx.compose.material3:material3-android
1.3.1` (bu projenin kullandığı compose BOM 2025.01.01'in getirdiği sürüm) `ColorScheme.class`
`javap -p` ile decompile edilerek TAM, kesin rol listesi çıkarıldı (36 rol — tahmin edilmedi, gerçek
constructor imzasından okundu). Aşağıdaki tablo `Theme.kt`'de açıkça tanımlı olanları ve M3 Baseline
varsayılanına düşenleri gösteriyor:

| Rol | Theme.kt'de tanımlı mı? | Not |
|---|---|---|
| primary / onPrimary / primaryContainer / onPrimaryContainer | ✅ | Odak amber |
| secondary / onSecondary / secondaryContainer / onSecondaryContainer | ✅ | Mola periwinkle (container yumuşatılmış, bkz. 2026-09-03 önceki NavigationBar notu) |
| tertiary / onTertiary | ✅ | Mola periwinkle (secondary ile aynı, CircularTimerView burayı kullanıyor) |
| background / onBackground | ✅ | Sayfa zemini |
| surface / onSurface | ✅ | `background` ile aynı (bilinçli, ayrı bir "kart zemini" kavramı `surfaceVariant`'ta) |
| surfaceVariant / onSurfaceVariant | ✅ | Kart tonu (SettingsGroup, TaskListScreen satırları) |
| outline | ✅ | Marka'nın özel "bekleyen/nötr" rengi (LightWaiting/DarkWaiting) |
| scrim | ✅ | Modal karartması |
| surfaceContainer / -Low / -High / -Lowest / -Highest | ✅ | **2026-09-03'te ÖNCE sızıntı bulunup düzeltildi** (bkz. yukarıdaki NavigationBar notu) — hepsi nötr kart tonuna sabit |
| error / onError / errorContainer / onErrorContainer | ✅ **(bu denetimde YENİ düzeltildi)** | Aşağıya bakın — gerçek bir sızıntıydı |
| tertiaryContainer / onTertiaryContainer | ❌ (M3 Baseline) | **Kontrol edildi, şu an görünmüyor**: uygulama kodunda hiç referans yok (grep), Switch/RadioButton/Slider/Button/TopAppBar/NavigationBar/Card/AlertDialog/DropdownMenu/TextField gibi kullanılan hiçbir stok bileşen varsayılan olarak buna düşmüyor |
| inversePrimary / inverseSurface / inverseOnSurface | ❌ (M3 Baseline) | **Kontrol edildi, şu an görünmüyor**: bunlar Snackbar/Tooltip varsayılanlarında kullanılıyor, uygulamada Snackbar/Tooltip hiç yok (grep) |
| surfaceTint | ❌ (M3 Baseline) | **Kontrol edildi, şu an görünmüyor**: sadece `tonalElevation > 0` olduğunda `surfaceColorAtElevation()` üzerinden karışıyor — `Surface()` çağrılarımız varsayılan (0dp), `MenuDefaults.TonalElevation` = `ElevationTokens.Level0` (0dp, decompile ile doğrulandı), `PaywallScreen`'deki tek `Card(...)` çağrısı da varsayılan (Filled Card, 0dp elevation) |
| outlineVariant | ❌ (M3 Baseline) | **Kontrol edildi, şu an görünmüyor**: `Divider`/`HorizontalDivider` (kullanılmıyor, grep) ve chip/segmented-button kenarlıklarının varsayılanı — bunlardan hiçbiri uygulamada yok |
| surfaceBright / surfaceDim | ❌ (M3 Baseline) | **Kontrol edildi, şu an görünmüyor**: `ModalBottomSheet`/`NavigationDrawer` varsayılanlarında kullanılıyor, uygulamada ikisi de yok (grep) |

**Bulunan ve düzeltilen ikinci gerçek sızıntı: `error` rolü.** `PaywallScreen.kt`'deki satın alma
hatası metni (`purchaseState is PurchaseUiState.Error`) `MaterialTheme.colorScheme.error`
kullanıyordu ama bu rol Theme.kt'de HİÇ tanımlanmamıştı — M3'ün varsayılan parlak alarm kırmızısına
düşüyordu. `design-reference/extracted/uploads/claude-design-prompt.md` madde 99 açıkça şunu
söylüyor: *"Kırmızı/turuncu-alarm rengi — hiçbir yerde 'hata/başarısızlık/kaçırıldı' anlamında
kullanılmasın."* — bu, `surfaceContainer`/NavigationBar sızıntısıyla AYNI KATEGORİDEN, marka
kuralını doğrudan ihlal eden ikinci bir sızıntıydı. Düzeltme: `LightError`/`DarkError` (+ `onError`/
`errorContainer`/`onErrorContainer`) marka paletine uyan solgun bir kil/toprak tonu olarak
tanımlandı (`Color.kt`) — parlak alarm kırmızısı/turuncusu DEĞİL, ama "satın alma başarısız oldu"
gibi gerçek bir olayı "kaçırılan görev" gibi suçlayıcı olmayan bir durumdan ayırt edecek kadar
belirgin. `errorContainer`/`onErrorContainer` şu an hiçbir bileşen tarafından tetiklenmiyor (hiçbir
`OutlinedTextField` `isError=true` geçmiyor, grep ile doğrulandı) ama aile eksik bırakılmasın diye
proaktif olarak tamamlandı.

**Denetim yöntemi ve dürüstlük notu**: 9 tanımsız rolün TAMAMI kontrol edildi (hiçbiri
"atlandı"/"kontrol edilmedi" değil) — ama doğrulama yöntemi kod-seviyesinde (uygulama kodunda grep +
kullanılan M3 bileşenlerinin `material3-android:1.3.1` AAR'ından `javap` ile decompile edilen
varsayılan token/elevation değerleri) yapıldı, TEK TEK cihazda debug-renkle görsel olarak
doğrulanmadı (bu, `surfaceContainer` ve `error` için yapılan gerçek cihaz doğrulamasından farklı bir
kesinlik seviyesi — okuyucu bunu karıştırmasın). Sadece `surfaceContainer` ailesi (önceki oturumda)
ve `error` (bu oturumda) GERÇEK cihazda görsel olarak da doğrulandı, çünkü ikisi de doğrudan uygulama
kodunda referans edilen, kanıtlanmış görünür sızıntılardı.

### 2026-09-05 — Görevlerim + Odak Modu'nun mockup'a göre yapısal yeniden tasarımı (otonom oturum)
Bu, aynı gün içindeki 8-görevlik renk/davranış düzeltme turunun (aşağıdaki bölüm) HEMEN ARDINDAN,
kullanıcının "bu tasarımı hâlâ hiçbir yerde görmedim, tamamen aynı tarzda istiyorum" geri bildirimiyle
başladı. Kök neden: önceki turlar (bu gün dahil) mockup'ı sadece RENK/DAVRANIŞ seviyesinde
karşılaştırmıştı — `design-reference/extracted/FocusAssist Screens.dc.html`'in HAM CSS/HTML'i bu
oturumda İLK KEZ satır satır okunup gerçek koda karşı YAPISAL olarak karşılaştırıldı, bu da rengin
ötesinde iki gerçek boşluk ortaya çıkardı: (1) Görevlerim'in kart yapısı (checkbox şekli, mikro adım
çipleri, FAB konumu) mockup'la hiç eşleşmiyordu; (2) Odak Modu'nun aktif ekranında mockup'ta 3 kontrol
(duraklat/pil/oynat) vardı ama uygulamada pause/resume kavramı HİÇ YOKTU. İkisi de ürün kararı
gerektirdiği için `AskUserQuestion` ile netleştirildi, sonra uygulandı.

**Karar 1 (kullanıcı onayı)**: Pause/resume GERÇEKTEN eklenecek (sahte/işlevsiz buton YOK).
**Karar 2 (kullanıcı onayı)**: Mikro adım çipleri, önbellekte VARSA listede gösterilecek — yeni bir
AI çağrısı tetiklenmeyecek, sparkle ikonu (yeni bölme başlatmak için) kalacak.

**Görevlerim yeniden tasarımı** — `TaskListScreen.kt`, `TaskListViewModel.kt`,
`TaskBreakdownRepository.kt`:
- `TaskCheckbox`: Material'ın kare/checkmark'lı `Checkbox`'ı TAMAMEN kaldırıldı, yerine mockup'taki
  gibi dolu (tamamlandı, `colorScheme.primary` dolgu) / halka (tamamlanmadı, `colorScheme.outline`
  2dp border) bir daire — `toggleable(role = Role.Checkbox)` ile erişilebilirlik korunarak.
- `TaskBreakdownRepository.findCached(taskTitle)` eklendi — mevcut `getBreakdown()`'a HİÇ
  dokunulmadı, sadece önbellekte (`TaskBreakdownCacheDao`) bir sonuç varsa onu döner, yoksa null;
  provider'a hiç gitmez. `TaskListViewModel.cachedSteps: StateFlow<Map<Long, List<MicroStep>>>`
  bunu `tasks` akışıyla birleştirip her görev için (task.id -> adımlar) eşlemesi expose ediyor.
  `TaskRow` bu adımları VARSA `FlowRow` içinde mockup'taki gibi amber/periwinkle çerçeveli,
  dolgu­suz pill çipler olarak, başlığın hemen altında, SABİT/her zaman görünür şekilde gösteriyor.
- Silme artık ayrı bir `IconButton` değil, `SwipeToDismissBox` ile sağa kaydırma (arkada
  `errorContainer` zeminli bir çöp kutusu ikonu beliriyor) — mockup'ta kartta hiç silme ikonu yok,
  bu şekilde kart sade kalırken silme işlevi korunuyor.
- "+ Görev ekle": `Scaffold`'ın `floatingActionButton`'ı (köşede yüzen `ExtendedFloatingActionButton`)
  TAMAMEN kaldırıldı, yerine `LazyColumn`'un ALTINA, `Column` içinde ortalanmış sabit bir pill
  `Button` — mockup'ta buton hep bu şekilde. Aynı `testTag("add_task_fab")` korundu (mevcut
  `TaskBreakdownFlowRealApiUiTest` bozulmasın diye).
- **Cihazda GERÇEKTEN doğrulandı** (tahmin değil): bir görev eklendi, sparkle ile bölündü (yerel
  kural motoru — "Çevrimdışı öneri"), Görevlerim'e dönüldüğünde 3 adımın hepsi çip olarak kartta
  göründü (ekran görüntüsü), sağa kaydırılarak silindi (liste tekrar boşaldı, ekran görüntüsüyle
  doğrulandı).

**Odak Modu — gerçek pause/resume + molaya atlama** — `FocusViewModel.kt`, `FocusScreen.kt`,
`TimerStateEntity.kt`, `TimerStateReconstructor.kt`, `TimerStateRepository.kt`:
- Üç kontrol, üçü de GERÇEK: sol daire = **Durdur** (mevcut erken-durdurma akışı, `stopMonitoring()`,
  DAVRANIŞI DEĞİŞMEDİ), orta pil = **Duraklat/Devam et** (YENİ, `pauseTimer()`/`resumeTimer()`),
  sağ daire = **Molaya atla** (YENİ, `skipToBreak()`). SADECE FOCUS fazında gösteriliyor — BREAK
  fazı hâlâ eski tek-buton "Molayı bitir" UI'ını kullanıyor (bir molayı "duraklatmak" ürün olarak
  bir şey ifade etmiyor, kapsam dışı bırakıldı, kullanıcı sorusunda da bu şekilde çerçevelenmedi).
- `skipToBreak()` doğal tamamlanmayla TAMAMEN AYNI yolu izliyor (`onFocusPhaseCompleted()` +
  `FocusTimerEngine.advancePhaseIfFinished(current.copy(remainingMillis = 0))`) — `FocusTimerEngine`'e
  HİÇ dokunulmadı, sadece kalan süreyi beklemeden tetikleniyor. Erken atlandığı için WorkManager'daki
  "Mola bitti" işi de yeni BREAK'in TAM süresine göre yeniden kuyruğa alınıyor (aksi halde orijinal
  oturum-başı zamanlanmış iş yanlış anda ateşlerdi).
- **Pause/resume kalıcılığı** (en riskli kısım): `TimerStateEntity`'ye `isPaused`/
  `pausedRemainingMillis` eklendi (Room v7→v8, yine `fallbackToDestructiveMigration` — v1 henüz
  yayınlanmadı). `TimerStateReconstructor.reconstruct()` artık `isPaused=true` iken duvar saatine
  HİÇ bakmıyor, sabit `pausedRemainingMillis`'i döndürüyor — aksi halde duraklatılmış süre de "geçmiş"
  sayılıp kullanıcı geri döndüğünde beklenenden çok daha az süre kalmış görünürdü. `resumeTimer()`
  kalıcı anchor'ı (`phaseStartedAtMillis`) "şimdi - o ana kadar geçen süre" olacak şekilde YENİDEN
  yazıyor — bu sayede duraklatma + resume sonrası bir process-death restore'u da doğru kalıyor
  (reconstructor'ın "şimdi - başlangıç" hesabı, duraklatılan süreyi anchor kaymasıyla otomatik
  dışarıda bırakıyor). Duraklatınca `FocusMonitorService` de durduruluyor (kullanıcı gerçek bir mola
  veriyor, dikkat dağınıklığı bildirimi almamalı) ve bekleyen `BreakOverWorker` iptal ediliyor;
  resume'da kalan gerçek süreye (`remainingMillis + breakMillis`) göre YENİDEN kuyruğa alınıyor.
- Yeni unit testler (`TimerStateReconstructorTest`): paused iken devasa bir `nowMillis` verilse bile
  sonucun HİÇ etkilenmediği, ve `pausedRemainingMillis == null` durumunda tam faz süresine düştüğü
  doğrulandı.
- **Cihazda GERÇEKTEN doğrulandı** (`QuickTestMode` debug broadcast'iyle hızlandırılmış sürelerle):
  Duraklat'a basınca süre GERÇEKTEN dondu (4 saniye ara ile alınan iki ekran görüntüsünde "0:03"
  değişmedi, buton "Devam et"e döndü) — Devam et'e basınca kaldığı yerden saymaya devam etti. Skip
  ikonuna basınca FOCUS'tan (0:57 kalan) anında BREAK'e (dolu periwinkle halka, "Sıradaki: Odak",
  "Mola" rozeti) geçti, `BreakOverWorker` yeniden zamanlama çökmedi.

**Bilinen sınırlama (bilinçli, kapsam dışı)**: BREAK fazında duraklatma YOK — sadece "Molayı bitir"
var, DEĞİŞMEDİ. Odak süresi/mola süresi Ayarlar'daki slider'lar hâlâ mockup'ın statik "25 dk" satırından
FARKLI (ayarlanabilir) — bu Faz 4'ten kalma BİLİNÇLİ bir iyileştirme, mockup'a GERİ ALINMADI (bkz.
research-report.md, Tiimo'nun ayarlanamayan mola şikayeti).

**Düzeltme (aynı gün, kullanıcı geri bildirimiyle)**: Yukarıdaki ilk versiyonda iki yerde "gerçek
işlevsellik" "görsel birebirlik"ten önceliklendirilmişti (sparkle ikonu her zaman kalsın, Odak
ikonları semantik olarak Durdur/Skip'e atansın diye mockup'ın bars/triangle glifleri kullanılmadı).
Kullanıcı açıkça "sadece görevlerden ziyade görünüş olarak aynı durmasını istiyorum" dedi — öncelik
sırası TERS ÇEVRİLDİ:
- Görevlerim: sparkle `IconButton` TAMAMEN kaldırıldı — kart artık mockup'taki gibi HİÇ ikon
  içermiyor. Bölme tetikleme artık görev metnine (`Modifier.clickable`) dokunarak yapılıyor, aynı
  `testTag("breakdown_button_${task.id}")` o clickable'a taşındı (mevcut `TaskBreakdownFlowRealApiUiTest`
  bozulmadı).
- Odak Modu: sol daire artık GERÇEKTEN mockup'ın duraklat/oynat ikonunu gösteriyor (`Icons.Filled.Pause`
  ↔ `Icons.Filled.PlayArrow`, duruma göre) ve orta pille AYNI gerçek pause/resume eylemini tetikliyor —
  iki farklı görünüm, tek dürüst eylem, "yanlış ikon" değil. "Durdur" (erken bitirme) bu satırdan
  çıkarılıp satırın ALTINA küçük bir `TextButton` olarak taşındı ki 3 öğeli satır (bars daire / Duraklat
  pili / skip daire) görsel olarak mockup'la birebir kalsın.
- **Cihazda GERÇEKTEN doğrulandı**: kart tamamen ikonsuz (ekran görüntüsü), görev metnine dokununca
  bölme ekranı açıldı, Odak kontrol satırı mockup'ın bars/triangle ikon çiftiyle eşleşti, alttaki
  "Odak modunu durdur" bağlantısı oturumu doğru şekilde bitirdi (session summary göründü).
- **Ders**: "mockup'a aynı tarzda" isteği, işlev-atama sırasında ortaya çıkan "hangi ikon hangi
  eylemi temsil etmeli" gibi ikincil tasarım kararlarından önce gelir — bu tür kararlar netleşmeden
  varsayılan olarak GÖRSEL BİREBİRLİK tercih edilmeli, gerekirse ikincil bir eylem (bu örnekte
  "Durdur") satırın dışına, daha az göze çarpan bir yere taşınarak.

### 2026-09-05 — design-mockup karşılaştırma turu + 8 farkın düzeltilmesi (otonom oturum)
Amaç: `design-reference/screenshots/` altına yüklenen Claude Design mockup görsellerini (Açık +
Koyu tema, 5 ekran) hem kodla hem (bağlı cihaz olduğu için) gerçek uygulamayla karşılaştırıp bir
fark listesi çıkarmak, sonra kullanıcının netleştirdiği 8 maddeyi düzeltmek. Karşılaştırma turunda
bulunan MASKOT RENK SIZINTISI cihazda piksel örneklemesiyle (PowerShell `System.Drawing.Bitmap.
GetPixel`) KANITLANDI — tahmin değil, gerçek bir bugdu.

**GÖREV 1 — maskot `-night` qualifier sızıntısı (en öncelikli, gerçek bug)**: 2026-09-02'deki
"Marka tema sistemi" oturumunda maskot vector drawable'ları `drawable-night/` qualifier'ıyla
ayrılmıştı — bu, Android'in GERÇEK sistem koyu mod ayarına göre seçim yapması demekti,
2026-09-03'te eklenen `ThemePreference` override'ına göre DEĞİL. İki özellik birbirini
göz ardı ediyordu. **Kanıt**: sistem koyu modda iken uygulama içinden "Açık" zorlanmışken Odak
ekranındaki maskot piksel rengi `#E3B15C` (DarkFocusAccent) çıktı, olması gereken `#D9A441`
(LightFocusAccent) yerine — arka plan/buton rengi doğru şekilde `#D9A441`/`#FAFAF7` idi, sadece
maskot yanlıştı. Düzeltme: 5 `drawable-night/ic_mascot_*.xml` dosyası `_dark` son ekiyle TEK bir
`drawable/` klasörüne taşındı (`git mv`, `-night` klasörü tamamen kalktı), `Theme.kt`'ye
`LocalDarkTheme` (staticCompositionLocalOf) + `mascotDrawable(light, dark)` composable helper'ı
eklendi — seçim artık `resolveDarkTheme()`'in döndürdüğü GERÇEK etkin temaya göre, composable
içinde yapılıyor. **Cihazda İKİ ÇELİŞKİLİ SENARYODA da doğrulandı**: (a) sistem koyu + app "Açık" →
mascot `#D9A441`, buton `#D9A441` (eşleşti); (b) sistem açık + app "Koyu" → mascot `#E3B15C`,
buton `#E3B15C`, arka plan `#211E1A` (eşleşti). Her iki senaryo da piksel-kesin eşleşme verdi.

**GÖREV 2 — kullanılmayan renk token'ları bağlandı**: `LightToggleTrackOff`/`DarkToggleTrackOff`
artık `focusAssistSwitchColors()` (Theme.kt) üzerinden TÜM `Switch` bileşenlerinin (Ayarlar'daki
"Dikkat dağınıklığı bildirimleri" + Paywall'daki debug "Test modu" toggle'ı) `uncheckedTrackColor`'ına
bağlı. `LightFocusBadgeText`/`LightBreakBadgeText` artık FocusScreen'deki `PhaseBadge`'in metin
rengine bağlı — **ama SADECE açık temada**: koyu tema için mockup'tan hiç ayrı bir token extract
edilmemişti (2026-09-02 notunda da böyle), bu oturumda mockup'ın koyu tema rozet pikselleri
örneklendi (`#E2B162`) ve zaten mevcut `DarkFocusAccent`e (`#E3B15C`) pratikte eşit çıktı — bu
yüzden koyu temada davranış BİLİNÇLİ OLARAK değiştirilmedi (uydurma bir hex değeri kullanmak yerine).

**GÖREV 3 — Ayarlar'da seçili satır vurgusu**: `ToneRow`/`ThemeRow`/`CooldownRow` (üçü de aynı
RadioButton+Row deseni) artık ortak bir `SelectableSettingsRow` composable'ı kullanıyor — seçili
satırın etrafına `MaterialTheme.shapes.extraSmall` (10dp, Shape.kt'de tam bu amaç için tanımlıydı
ama hiç kullanılmamıştı) şeklinde amber/toprak tonlu (`selectableRowHighlight()`, %18 alfa) bir
vurgu arka planı eklendi. **Cihazda GERÇEKTEN doğrulandı**: hem "Bildirim sıklığı" hem "Görünüm"
bölümlerinde seçili satırın etrafında beklenen highlight pill'i göründü (ekran görüntüsü alındı).

**GÖREV 4 — konfeti dağılımı**: Konfeti noktaları eskiden kartın 4 köşesine `Modifier.align()` +
küçük `offset()` ile iğnelenmişti (kartın gerçek boyutuna bağımlı, sıkışık görünüyordu). Artık
`Dialog(properties = DialogProperties(usePlatformDefaultWidth = false))` ile TAM EKRAN boyutu
alınıyor, konfeti `BiasAlignment` ile bu tam ekran `Box`'a göre (kartın boyutundan TAMAMEN
bağımsız) mockup'taki gibi kartın ÜSTÜNDEKİ dimmed alana yayılmış şekilde konumlanıyor. **Cihazda
GERÇEKTEN tetiklenip doğrulandı** (bir görev tamamlanıp modal açıldı, ekran görüntüsü alındı).

**GÖREV 5 — "Kapat" butonu ters kontrast**: Mockup'ta bu buton diğer amber CTA'lardan (Başla/
Duraklat) kasıtlı olarak farklıydı (açık temada siyah zemin + beyaz metin, koyu temada beyaz/krem
zemin + koyu metin) — kod varsayılan amber `Button` kullanıyordu. `Theme.kt`'ye
`inverseButtonContainerColor()`/`inverseButtonContentColor()` eklendi — M3'ün kendi
`inverseSurface`/`inverseOnSurface` rolleri BİLEREK kullanılmadı (Baseline'ın kendi ters rengi bu
projenin markasıyla ilgisiz, mor tabanlı bir ton üretirdi), bunun yerine `onBackground`/
`background`'ın kendisi ters çevrilerek marka paletiyle tutarlı gerçek bir "invert" elde edildi.

**GÖREV 6 — ilerleme halkası yönü DEĞİŞTİRİLDİ (bilinçli davranış değişikliği)**:
`TimerState.progressFraction` eskiden `elapsed/total` (boş başlayıp dolan halka) idi, artık
`remaining/total` (dolu başlayıp süre azaldıkça azalan, geri sayım/tükenme hissi — kullanıcı
talimatıyla onaylandı). `CircularTimerView`'a hiç dokunulmadı (zaten var olan `progressFraction`'ı
okuyordu). Testler güncellendi: `%50 geçti -> 0.5f` testi simetrik olduğu için yönü kanıtlamıyordu,
asimetrik bir orana (`%80 geçti -> 0.2f kaldı`) değiştirildi + ayrı bir "başta 1f, bitişte 0f" testi
eklendi. **Cihazda `QuickTestMode` (debug-only broadcast, `ENABLE_QUICK_TEST` +
`focus_seconds`/`break_seconds` extra'ları) ile GERÇEKTEN doğrulandı**: 20 saniyelik bir FOCUS
oturumunda halka DOLU başlayıp süre geçtikçe küçük bir dilim halinde eksildi (ekran görüntüsü); 6
saniyelik bir FOCUS'un son saniyesinde halka neredeyse tamamen boşalmış hâldeydi.

**GÖREV 7 — rozet metni kısaltıldı + halka içi "sıradaki faz" bilgisi**: `focus_phase_focus_label`/
`focus_phase_break_label` string'leri "Odaklanıyorsun"/"Mola zamanı"den "Odak"/"Mola"ya kısaltıldı.
`CircularTimerView`'ın halka içindeki ikinci satırı (parametre adı `phaseLabel` → `secondaryLabel`
olarak yeniden adlandırıldı) artık GEÇERLİ fazı tekrarlamıyor (rozetle aynı metin, gereksizdi) —
yeni `focus_next_phase_format` ("Sıradaki: %1$s") string'iyle SIRADAKİ fazı gösteriyor.
**Cihazda GERÇEKTEN doğrulandı**: `QuickTestMode` ile hem FOCUS fazında ("Odak" rozeti + "Sıradaki:
Mola") hem BREAK fazında ("Mola" rozeti + "Sıradaki: Odak") ekran görüntüsüyle kanıtlandı — ikisi de
beklenen metni gösterdi.

**Öngörülemeyen bir engel**: `QuickTestMode` broadcast'i ilk denemede (paket adı hedeflenmeden,
`-p` bayrağı olmadan) sessizce hiçbir etki yaratmadı — Android 8+'ta implicit broadcast'ler
uygulamaya ulaşmıyor, `-p com.ardatuncay.focusassist` eklenince (dosyanın kendi doc-comment'inde
zaten belgelenmiş komut) çalıştı. Bu bir kod hatası değildi, sadece ilk komutumun eksikliğiydi.

**Test/temizlik notu**: Karşılaştırma turunda oluşturulan bir test görevi ("Test") YANLIŞLIKLA
silinmeden bırakılmıştı (önceki oturumun sonunda silindiği varsayılmış ama görsel olarak
DOĞRULANMAMIŞTI) — bu oturumun başında fark edilip gerçekten silindi (bu sefer boş liste ekran
görüntüsüyle doğrulandı). Ders: bir temizlik adımının sonucu HER ZAMAN görsel olarak doğrulanmalı,
"tıkladım, çalışmış olmalı" varsayımı yeterli değil. Oturum sonunda tema tercihi "Sistem"e, sistem
koyu mod ayarı orijinal durumuna (`yes`) geri alındı — cihaz oturum başındaki hâliyle bırakıldı.
