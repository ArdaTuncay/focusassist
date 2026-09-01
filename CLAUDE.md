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
- [ ] Faz 3: Dikkat dağınıklığı ajanı (kullanıcı tanımlı liste, ayarlanabilir polling, kişiselleşen ton)
- [ ] Faz 4: Zamanlayıcı/UX
- [ ] Faz 5: Monetizasyon
- [ ] Faz 6: Test ve lansman

*(Bu listeyi ilerledikçe güncelle — hangi fazdaysak Claude Code oradan devam etsin.)*

## Yeni Kararlar Buraya Eklenir
Proje ilerledikçe alınan önemli mimari/ürün kararlarını (ve neden alındıklarını) buraya kısa maddeler halinde ekle. Detaylı gerekçe için roadmap.md'deki Risk Kayıt Defteri'ne bak.

### 2026-09-01 — Faz 0 + Faz 1 kurulumu (otonom oturum)
- **Paket adı**: `com.ardatuncay.focusassist` — geliştiricinin kendi adı kullanıldı (domain sahipliği gerektirmiyor, solo indie projeler için yaygın pratik). Değiştirilecekse `applicationId` + `namespace` (app/build.gradle.kts) ve tüm Kotlin paket yolları güncellenmeli.
- **minSdk 26 / compileSdk 36 / targetSdk 36**: minSdk kullanıcı talimatıyla 26 sabitlendi (Android 8.0+, UsageStatsManager zaten API 21+'da var ama foreground service davranışı 26+'da daha öngörülebilir). compileSdk 36, bu makinede kurulu en güncel platform.
- **AGP 8.13.2 + Gradle 8.14.5 + Kotlin 2.2.21 + KSP 2.2.21-2.0.5** seçildi (en yeni AGP 9.x / Gradle 9.x DEĞİL). Gerekçe: en güncel androidx kütüphaneleri (core-ktx 1.19, compose BOM 2026.08, lifecycle 2.11 vb.) compileSdk 37 ve AGP 9.1+ istiyor; bu makinede sadece platform 36'ya kadar SDK kurulu ve AGP 9.x'e geçmek yeni, doğrulanmamış bir araç zinciri riski ekliyordu. Bunun yerine compileSdk 36 ile uyumlu, hâlâ stabil ve güncel bir kütüphane kuşağına (core-ktx 1.15, lifecycle 2.8.7, activity-compose 1.9.3, compose BOM 2025.01.01, navigation-compose 2.8.4) sabitlendi. **İleride** platform 37 kurulup AGP 9.x'e geçilirse bu kütüphaneler de güncellenmeli (bkz. `lintDebug` çıktısındaki "newer version available" uyarıları — kasıtlı olarak bırakıldı).
- **KSP versiyonu Kotlin'in en son sürümünü (2.4.x) değil 2.2.21'i takip ediyor** çünkü KSP 2.3.0+ sürümleri Kotlin sürüm önekini bıraktı ve Kotlin 2.4.x ile uyumluluğu bu oturumda doğrulanamadı; 2.2.21-2.0.5 kombinasyonu Room derleyicisiyle test edilip çalıştığı doğrulandı.
- **DI framework yok** (Hilt/Koin eklenmedi) — v1 iskeletinin boyutu için gereksiz karmaşıklık; `FocusAssistApplication` içinde basit manuel singleton kullanıldı. Repository sayısı artarsa yeniden değerlendirilmeli.
- **Dikkat dağınıklığı algılama = polling, push değil**: `UsageStatsManager` gerçek zamanlı callback vermiyor, bu yüzden `FocusMonitorService` 3 saniyede bir `queryEvents()` çağırıyor. Teorik en kötü gecikme 3sn, ortalama ~1.5sn. Faz 3'te bu aralık `UserPreferences`'tan okunacak şekilde ayarlanabilir yapılacak.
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

## Bekleyen Kararlar / Test Aşamasında Gözden Geçirilecekler
- FocusMonitorService'teki UsageStatsManager polling aralığı şu an 3 saniye. Fiziksel cihaz testinde (gecikme + 1 saatlik pil ölçümü) sonuçlar kötü çıkarsa 8-10 saniyeye çıkarılması değerlendirilecek. Bilinçli olarak şimdilik değiştirilmedi.
- ClaudeTaskBreakdownProvider gerçek bir API anahtarıyla hiç test edilmedi (bkz. yukarıdaki Faz 2 notu). Gerçek anahtar eklendiğinde istek/yanıt formatının Anthropic Messages API ile uyumlu olduğu doğrulanmalı; ilk denemede hata alınırsa önce `parseSteps` içindeki JSON çıkarma mantığı (Claude'un yanıtı beklenenden farklı bir formatta sarmalaması ihtimaline karşı) kontrol edilmeli.
