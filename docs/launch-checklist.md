# Lansman Öncesi Kontrol Listesi

> Bu liste, kod tarafında **YAPILAMAYAN** — gerçek hesaplar, gerçek bir cihaz veya senin/bir avukatın
> onayını gerektiren — her şeyi topluyor. `roadmap.md` Faz 6, `CLAUDE.md` → "Bekleyen Kararlar" ve
> `TESTING.md`'de birikmiş tüm "bu oturumda test EDİLEMEDİ" notlarıyla çapraz kontrol edildi (2026-09-01).
> Kod tarafında bu oturumda yapılabilecek her şey yapıldı — geri kalanı burada.

---

## 1. Hesaplar ve Kimlik Bilgileri

Hiçbiri kod ortamında oluşturulamaz — hepsi senin gerçek hesaplarınla yapılmalı.

- [ ] **RevenueCat hesabı** aç (https://app.revenuecat.com), bir proje + Android app oluştur.
- [ ] **Play Console geliştirici hesabı** aç (tek seferlik $25 ücret), FocusAssist için uygulama kaydı
      oluştur (paket adı: `com.ardatuncay.focusassist`).
- [ ] Play Console'u RevenueCat'e bağla (servis hesabı / API erişimi) — RevenueCat dokümantasyonundaki
      "Play Store setup" adımlarını takip et.
- [ ] Play Console'da gerçek ürünleri oluştur (placeholder ID'ler zaten kodda/README'de belgeli):
  - [ ] `focusassist_annual` — abonelik, yıllık, **7 günlük ücretsiz deneme fazı yapılandırılmış**
  - [ ] `focusassist_lifetime` — tek seferlik, sona ermeyen yönetilen ürün
- [ ] RevenueCat dashboard'da bir Offering oluştur, bu iki ürünü sırasıyla "Annual"/"Lifetime" paket
      türleriyle ekle, ve `"premium"` adında bir entitlement oluşturup her iki ürünü de ona bağla
      (bkz. `RevenueCatSubscriptionRepository.PREMIUM_ENTITLEMENT_ID`).
- [ ] Gerçek RevenueCat **public** SDK anahtarını al, `local.properties`'e `revenuecat.api.key=...`
      olarak ekle (README → "RevenueCat / Play Billing").
- [ ] Gerçek Anthropic API anahtarını al (https://console.anthropic.com), `local.properties`'e
      `anthropic.api.key=...` olarak ekle (README → "AI Görev Parçalama" — bu Faz 2'den kalma,
      hâlâ eksik).
- [ ] Release keystore'u oluştur (`keytool` komutu README → "Release İmzalama (Keystore)"'da),
      **güvenli bir yere yedekle** (kaybedilirse uygulama bir daha güncellenemez), `local.properties`'e
      `release.store.file`/`release.store.password`/`release.key.alias`/`release.key.password` olarak ekle.

## 2. Gerçek Anahtarlarla Kod Doğrulaması

Bu ikisi **javap ile RevenueCat'in AAR'ı decompile edilerek ve Anthropic'in genel API sözleşmesine
göre yazıldı — hiçbiri gerçek bir ağ çağrısıyla hiç çalıştırılmadı.** Gerçek anahtarları ekledikten
sonra öncelik sırayla bunlar:

- [ ] **Anthropic entegrasyonu** (bkz. CLAUDE.md → "Bekleyen Kararlar", `TESTING.md` § 6.4-6.5): bir
      görev üzerinde "Adımlara böl"ü dene, etiketin "Bulut önerisi" olduğunu ve adımların
      şablon-metinlerinden farklı, göreve özel olduğunu doğrula. Hata alırsan önce
      `ClaudeTaskBreakdownProvider.parseSteps()`'teki JSON çıkarma mantığını kontrol et (Claude'un
      gerçek yanıt formatı beklenenden farklı sarmalanmış olabilir).
- [ ] **RevenueCat entegrasyonu** (bkz. CLAUDE.md → "Bekleyen Kararlar", `TESTING.md` § 9.3):
      **özellikle dikkatli test edilmeli** çünkü kod javap ile decompile edilerek yazıldı, çalıştırılarak
      doğrulanmadı. Resmi RevenueCat Kotlin/Android quickstart dokümanıyla
      (https://www.revenuecat.com/docs/getting-started/quickstart) karşılaştırmanı öneririz —
      özellikle `purchase()`/`PurchaseParams.Builder`, `getOfferings()`, `awaitCustomerInfo()`
      çağrılarının güncel SDK sürümüyle hâlâ uyumlu olduğunu doğrula.
  - [ ] Sandbox/test hesabıyla gerçek bir satın alma dene (hem yıllık hem ömür boyu).
  - [ ] 7 günlük deneme koşullarının Play Billing native ekranında doğru göründüğünü doğrula.
  - [ ] "Satın Alımları Geri Yükle"yi başka bir cihazda/hesapta dene.
  - [ ] Paywall'daki "Test modu" anahtarının artık **görünmediğini** doğrula (gerçek anahtar
        yapılandırılınca `FakeSubscriptionRepository` yerine gerçek implementasyon devreye giriyor).
- [ ] `./gradlew assembleRelease` çalıştır (artık gerçek keystore ile İMZALI bir APK üretecek), gerçek
      bir cihaza kur, en azından ana akışları (görev ekle, odak başlat, "Adımlara böl", paywall) dene —
      release build'in **minify edilmiş haliyle çalıştığı** bu oturumda hiç test edilmedi (sadece
      derlendiği doğrulandı).
- [ ] Paywall'daki sabit fiyat metinlerini (`$49.99`/`$89.99`, `ui/paywall/PaywallScreen.kt`) gerçek
      `StoreProduct.price.formatted` değerleriyle değiştirmeyi değerlendir (yerel para birimi desteği).

## 3. Fiziksel Cihazda Birikmiş Doğrulamalar

`TESTING.md`'deki TÜM adımlar bu oturumda (hiçbir fazda) gerçek bir cihaz/emulator olmadığı için
hiç çalıştırılmadı. Öncelik sırasına göre:

- [ ] **Dikkat dağınıklığı gecikmesi** (`TESTING.md` § 3): dağıtıcı bir uygulama açıldığında gerçekten
      kaç saniyede bildirim geldiğini ölç, `latencyMillis` loglarını not al.
- [ ] **Pil tüketimi** (`TESTING.md` § 4): 1 saatlik aktif kullanımda FocusAssist'in pil yüzdesi. %5/saat
      üstü çıkarsa polling aralığını (şu an sabit 3sn, bkz. CLAUDE.md "Bekleyen Kararlar" #1)
      gözden geçir.
- [ ] **"Göreve dön" bildirim aksiyonu** (`TESTING.md` § 7.2): özellikle uygulama tamamen kapalıyken
      bildirime dokununca Odak sekmesinin açıldığını doğrula (bazı OEM'lerin arka plan kısıtlamaları
      farklı davranabilir).
- [ ] **Mola bildirimi güvenilirliği** (`TESTING.md` § 8.4): uygulamayı kapatıp mola bildiriminin yine
      de geldiğini doğrula; **reboot senaryosu** (mola başlat, cihazı yeniden başlat, bildirim gelsin mi)
      hiç test edilmedi.
- [ ] **`isMonitoring` göstergesi** (bkz. CLAUDE.md → "Bekleyen Kararlar" #3): uzun süreli kullanımda,
      sistem servisi öldürdüğünde UI'ın "aktif" göstermeye devam edip etmediğini gözlemle — bu bilinen
      bir mimari sınırlama, düzeltme gerekip gerekmediğine bu gözlemden sonra karar ver.
- [ ] **Guilt-free "bekliyor" durumu** (`TESTING.md` § 8.3): 3 günden eski bir görevin nötr göründüğünü
      (kırmızı/ceza YOK) gerçek bir görev listesiyle doğrula.
- [ ] **Bulut AI etiketi** (`TESTING.md` § 6): gerçek anahtar eklendikten sonra "Bulut önerisi" etiketinin
      doğru göründüğünü doğrula (yukarıda § 2'de de var, burada da tekrar edildi çünkü hem "cihaz" hem
      "gerçek anahtar" testi).
- [ ] Görsel zamanlayıcı, onboarding, paywall UI'ının gerçek bir ekranda **görsel olarak** doğru
      göründüğünü doğrula (bu oturumda hiç ekran görüntüsü alınamadı).

## 4. Play Console Kurulumu

- [ ] **İçerik derecelendirme anketi** doldur (IARC) — tıbbi/sağlık iddiası yok, muhtemelen "Everyone"
      derecesine düşer ama anketi dürüstçe doldur.
- [ ] **Veri güvenliği formu** (Data safety section) doldur — `docs/privacy-policy-draft.md`'deki veri
      akışlarına göre: UsageStatsManager (cihazda kalıyor, paylaşılmıyor), görev metni → Anthropic
      (opsiyonel, kullanıcı tetikliyor), anonim abonelik verisi → RevenueCat. Formun "toplanan veri
      kategorileri" ve "üçüncü taraflarla paylaşım" bölümlerini bu üçüne göre doldur.
- [ ] **Gizlilik politikası URL'si**: `docs/privacy-policy-draft.md`'yi (hukuki gözden geçirmeden sonra,
      bkz. § 5) canlı bir URL'de yayınla (GitHub Pages, kişisel site, vb.) — Play Console bunu zorunlu
      kılıyor.
- [ ] **Store listing metni**: `docs/play-store-listing.md`'den title/short description/full
      description'ı kopyala-yapıştır yap.
- [ ] **Ekran görüntüleri** (en az 2, önerilen 4-8, telefon boyutunda): bu oturumda hiç üretilmedi,
      gerçek cihazda/emulator'de görev listesi, odak zamanlayıcısı, dikkat dağınıklığı bildirimi,
      paywall gibi ekranlardan çekilmeli.
- [ ] **Uygulama simgesi / feature graphic**: şu an sadece Faz 0'da oluşturulan basit bir vektör
      placeholder var (`ic_launcher_foreground.xml`, düz bir daire+nokta) — gerçek bir marka
      simgesi/feature graphic (1024x500) tasarlanmalı.
- [ ] **specialUse foreground service gerekçesi beyanı**: Play Console'un "Foreground Service
      permission declaration" formunda `FocusMonitorService`'in `specialUse` gerekçesini beyan et
      (bkz. CLAUDE.md Faz 0/1 notu — kod tarafında zaten `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` ile
      açıklanmış durumda, formda buna uygun bir metin yazman yeterli).
- [ ] Kategori **Productivity** olarak seçildiğinden emin ol (Health & Fitness/Medical DEĞİL —
      CLAUDE.md Kritik Kısıtlar).
- [ ] Play App Signing'i etkinleştir (README → "Release İmzalama" bölümünde detay).

## 5. Hukuki

- [ ] `docs/privacy-policy-draft.md`'yi sen (ve mümkünse bir avukat) gözden geçir — **bu taslak hukuki
      tavsiye değildir**, sadece kod tarafında gerçekte toplanan verilere göre hazırlanmış bir başlangıç
      noktasıdır.
- [ ] Gerekirse bir Kullanım Şartları (Terms of Service) hazırla — abonelik satışı olduğu için önerilir,
      bu oturumda hiç taslak oluşturulmadı.
- [ ] Çocukların gizliliği (COPPA/GDPR-K) netleştirilmesi gereken `[TODO]` işaretli maddeleri kapat
      (bkz. privacy-policy-draft.md § "Çocukların Gizliliği").

## 6. Test Süreci (roadmap.md Faz 6)

- [ ] Kapalı test (internal testing) track'ine ilk imzalı APK/AAB'yi yükle.
- [ ] Lisanslı test hesabı ekle (kendi Google hesabın + birkaç güvenilir kişi).
- [ ] Birkaç gün gerçek kullanıcı geri bildirimi topla, kritik hataları düzelt.
- [ ] GitHub Actions CI workflow'unu (`.github/workflows/ci.yml`) gerçek bir remote'a push edip **ilk
      kez** çalıştır — bu oturuma kadar hiç çalıştırılmadı, sözdizimi doğru olmalı ama doğrulanmadı.

## 7. Pazarlama (kod dışı, roadmap.md Faz 6)

- [ ] r/ADHD ve ADHD içerik üreticileriyle beta davetleri gönder (organik, ücretsiz erişim karşılığı
      geri bildirim — research-report.md'deki en maliyet-etkin kanal önerisi).

## 8. Lansman

- [ ] Aşamalı yayın: %10 → %50 → %100 (Play Console staged rollout özelliği).
- [ ] Başarı metriklerini (roadmap.md § 6 — Ay 2 trial-to-paid, Ay 7 MRR, Play Store puanı) izlemeye
      başla.

---

## Bu Listenin Kaynakları

Bu liste şunlarla çapraz kontrol edilerek oluşturuldu (hiçbir madde atlanmadı):

- `roadmap.md` → Faz 6 (Kapalı test, beta davetleri, ASO, listing, aşamalı yayın)
- `CLAUDE.md` → "Bekleyen Kararlar / Test Aşamasında Gözden Geçirilecekler" (4 madde: polling aralığı,
  Anthropic doğrulaması, `isMonitoring` göstergesi, RevenueCat doğrulaması)
- `TESTING.md` → tüm bölümler (§ 1-9), özellikle her "bu oturumda test EDİLEMEDİ" notu ve "Bilinen
  Sınırlamalar" bölümü
- `docs/privacy-policy-draft.md`, `docs/play-store-listing.md` — bu oturumda oluşturuldu, burada
  referans veriliyor
