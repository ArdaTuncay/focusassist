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
- [ ] Faz 2: AI görev parçalama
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

## Bekleyen Kararlar / Test Aşamasında Gözden Geçirilecekler
- FocusMonitorService'teki UsageStatsManager polling aralığı şu an 3 saniye. Fiziksel cihaz testinde (gecikme + 1 saatlik pil ölçümü) sonuçlar kötü çıkarsa 8-10 saniyeye çıkarılması değerlendirilecek. Bilinçli olarak şimdilik değiştirilmedi.
