# ADHD Odaklanma/Görev Asistanı — Geliştirme Yol Haritası

> Bu doküman, `research-report.md` dosyasındaki pazar araştırmasına dayanarak hazırlanmış, bir bağımsız kritik incelemeden geçirilerek revize edilmiş final proje planıdır. Claude Code bu klasörde başlatıldığında proje brief'i olarak kullanılabilir.

---

## 1. Proje Özeti

**Ürün**: Yetişkin ADHD kullanıcıları için, göreve başlama paralizisini (task initiation) ve dikkat dağınıklığını hedefleyen bir odaklanma asistanı uygulaması.

**Konumlandırma**: Play Store'da **Productivity** kategorisi (Health & Fitness / Medical DEĞİL). Hiçbir tedavi/teşhis iddiası yok. Pazarlama dili: *"ADHD göz önünde bulundurularak tasarlandı"*, *"odaklanmana ve göreve başlamana yardımcı olur"* — Llama Life ve Goblin Tools'un kullandığı, kanıtlanmış-güvenli dil kalıbı.

**Fark yaratan üç özellik (research-report.md'deki pazar boşluğuna dayanarak)**:
1. AI destekli görev parçalama (Goblin Tools'un "Magic ToDo"suna benzer, ama bulut+yerel fallback hibrit)
2. Dikkat dağınıklığı anında **yakın-gerçek-zamanlı, nazik** müdahale (hiçbir büyük rakipte yok)
3. Cezalandırmayan, "guilt-free" görsel zamanlayıcı (Tiimo'nun stabil, buggy olmayan versiyonu)

**Platform**: Android/Kotlin, sadece Play Store (v1). iOS, Apple'ın Family Controls entitlement onay süreci ve Screen Time API kısıtları nedeniyle v2'ye ertelendi (bkz. Risk Kayıt Defteri #2).

**Gerçekçi süre tahmini**: 8 hafta (geliştirme) + 2 hafta (test/lansman) = **~10 hafta**, tek geliştirici, ileri seviye.

---

## 2. Kapsam Dışı Bırakılanlar (v1 Non-Goals)

Kapsam kaymasını önlemek için v1'de KESİNLİKLE yapılmayacaklar:
- ❌ iOS sürümü
- ❌ Gerçek on-device LLM inference (bulut API + yerel kural motoru fallback yeterli)
- ❌ Bulut hesap/senkronizasyon (yerel-öncelikli, hesapsız — bu bir farklılaşma noktası, karmaşıklık değil)
- ❌ Body-doubling / canlı topluluk özellikleri
- ❌ Herhangi bir tıbbi teşhis/tedavi iddiası veya dili
- ❌ Streak/gamification öğeleri (ADHD kullanıcılarında kaçırılan streak'ler suçluluk/terk etme tetikleyebilir)

---

## 3. Teknik Mimari Kararları

| Karar Alanı | Seçim | Gerekçe |
|---|---|---|
| Platform | Kotlin + Jetpack Compose | Native performans, Play Store politika uyumu için tam kontrol |
| Yerel veritabanı | Room | Offline-first, hesapsız çalışma |
| Dikkat dağınıklığı algılama | **UsageStatsManager** (Kullanım Erişimi izni) | AccessibilityService YASAK — Play Store politikası bu API'yi gerçek dışı erişilebilirlik amaçlı kullanımda askıya alıyor. Forest/Opal'ın kullandığı meşru yöntem bu. |
| Arka plan izleme | Foreground service (kalıcı düşük öncelikli bildirim) + WorkManager yedek | Doze Mode kısıtları nedeniyle gerçek "arka planda sessiz sürekli izleme" mümkün değil. Bu bilinçli bir UX kararı olarak kullanıcıya şeffaf gösterilecek ("Odak modu açık" bildirimi). |
| AI görev parçalama | Bulut LLM API (v1) + yerel kural motoru (offline fallback) | Gerçek on-device model v1 için gereksiz AR-GE yükü; v2 stretch goal. |
| Ödeme/abonelik | RevenueCat + Google Play Billing — **Faz 1'de kurulacak**, sona ertelenmeyecek | Erken kurulum, geç entegrasyon sürtünmesini önler |
| Analitik | Gizlilik-öncelikli, minimal (PostHog self-host veya benzeri) | "Verin cihazdan çıkmaz" konumlandırmasıyla tutarlı olmalı |

---

## 4. Faz Faz Yol Haritası

### Faz 0 — Teknik Doğrulama Spike'ı (2-3 gün) — **YENİ, kritik incelemeden eklendi**
- [x] UsageStatsManager + foreground service kombinasyonunu minimal bir prototipte test et: gerçekten "TikTok açıldı → 5 saniye içinde bildirim" senaryosu çalışıyor mu? — **ÇÖZÜLDÜ, gerçek cihazda DOĞRULANDI (2026-09-02)**: 3 farklı uygulamada ölçülen gerçek gecikme 885-2684ms (ortalama ~1545ms), hepsi beklenen aralıkta. 3sn polling'de kalma kararı bu veriyle doğrulandı, değişiklik gerekmedi (bkz. CLAUDE.md "Çözülmüş / Doğrulanmış Kararlar", TESTING.md "Otomatik Test Sonuçları" GÖREV 2).
- [ ] Pil tüketimi ölçümü (1 saatlik aktif kullanımda %kaç) — kod ölçüme hazır (Log.v ile döngü süresi loglanıyor). **2026-09-02'de denendi ama SONUÇ GEÇERSİZDİ**: cihaz adb için USB'ye bağlı kalmak zorunda olduğundan şarj oluyordu (pil yüzdesi 10dk'da %96→%97 çıktı). **HÂLÂ AÇIK** — gerçek ölçüm kablosuz (TCP/IP) adb ile veya kullanıcının kabloyu çıkararak yapacağı manuel 1 saatlik testle mümkün (bkz. TESTING.md § 4, CLAUDE.md "Bekleyen Kararlar").
- [ ] Bu spike başarısız olursa: müdahale sıklığını gevşet (WorkManager 15 dk aralık) ve bunu ürün vaadine yansıt — "anında" değil "düzenli aralıklarla" mesajlaşması — *pil ölçümü sonucuna göre karar verilecek, henüz gerekmedi.*

### Faz 1 — Mimari ve İskelet (Hafta 1-2)
- [x] Proje kurulumu, CI/CD (GitHub Actions) — `.github/workflows/ci.yml` eklendi, henüz bir GitHub remote'a push edilmediği için CI bu oturumda gerçek çalıştırılmadı.
- [x] Room veritabanı şeması (görevler, oturumlar, kullanıcı tercihleri) — `TaskEntity`, `FocusSessionEntity`, `UserPreferencesEntity`.
- [x] RevenueCat + Play Billing entegrasyonu (erken kurulum) — SDK eklendi, gerçek API anahtarı TODO (bkz. README). **HÂLÂ EN RİSKLİ BEKLEYEN MADDE (2026-09-02 itibarıyla)**: Play Console hesabı ($25) henüz açılmadı, implementasyon `javap` ile decompile edilerek yazıldığı için gerçek anahtar/ürünlerle hiç test edilmedi — bkz. CLAUDE.md "Bekleyen Kararlar".
- [x] Temel görev listesi + CRUD UI (Compose) — ekleme/listeleme/tamamlama/silme çalışıyor.
- [x] Privacy policy taslağı (geliştirme başında, lansmanda değil) — `docs/privacy-policy-draft.md`.

### Faz 2 — AI Görev Parçalama (Hafta 2-3)
- [x] LLM API entegrasyonu (görev → mikro adımlar) — `TaskBreakdownProvider` arayüzü + `ClaudeTaskBreakdownProvider` (Anthropic Messages API, Haiku modeli). Gerçek API anahtarı olmadığı için uçtan uca test EDİLEMEDİ, bkz. CLAUDE.md. **GÜNCELLEME (2026-09-02) — ÇÖZÜLDÜ (paralel sağlayıcı üzerinden)**: `TaskBreakdownProvider` soyutlamasına PARALEL bir `GeminiTaskBreakdownProvider` eklendi (ücretsiz/kartsız doğrulama amaçlı, `ACTIVE_CLOUD_PROVIDER = GEMINI`), gerçek cihazda gerçek Gemini API'sine karşı **8/8 test başarılı (BUILD SUCCESSFUL)** — bulut→JSON parse→cache→UI→fallback akışının TAMAMI doğrulandı. `ClaudeTaskBreakdownProvider`'ın kendisi (kod değişmedi) hâlâ gerçek bir Anthropic anahtarıyla test edilmedi — düşük öncelikli kalan madde, bkz. CLAUDE.md "Bekleyen Kararlar".
- [x] Yerel kural motoru: yaygın görev kalıpları için offline şablon fallback (ör. "temizlik", "e-posta", "arama yapma") — `LocalRuleBreakdownProvider`, 6 kategori (temizlik, e-posta, arama, alışveriş, evrak, genel varsayılan), unit test ile doğrulandı.
- [x] Sonuç önbellekleme (aynı görev tekrar sorulduğunda API çağrısı yapma) — Room `task_breakdown_cache` tablosu, normalize edilmiş görev metni anahtar. Unit test ile doğrulandı (aynı görev iki kez sorulduğunda sağlayıcı sadece bir kez çağrılıyor).

### Faz 3 — Dikkat Dağınıklığı Ajanı (Hafta 3-5)
- [x] UsageStatsManager entegrasyonu, kullanıcı tanımlı "dağıtıcı uygulamalar" listesi — Faz 0'daki sabit liste kaldırıldı; `DistractorAppEntity` (Room) + PackageManager tabanlı seçim ekranı (Ayarlar → Dağıtıcı uygulamaları yönet).
- [x] Foreground service + düşük öncelikli, şeffaf bildirim ("Odak modu aktif") — Faz 0'da kuruldu, bu fazda değişmedi.
- [x] Nazik müdahale mantığı (kural-tabanlı v1, öğrenen/kişiselleşen v2) — `InterventionPlanner`: aktif FocusSession yoksa müdahale yok, bildirim görev adını referans alıyor, "Göreve dön" aksiyonu var. Öğrenen/kişiselleşen algoritma eklenmedi (v2'ye ertelendiği gibi kaldı).
- [x] Kullanıcının müdahale sıklığını/tonunu özelleştirebilmesi (agresif olmayan varsayılan) — Ayarlar ekranı: 3 ton seçeneği (Nazik/Kısa ve net/Esprili, varsayılan Nazik) + cooldown 1/5/10/15dk (varsayılan 5dk) + genel açma/kapama anahtarı.

### Faz 4 — Zamanlayıcı ve "Guilt-Free" Tasarım (Hafta 4-5, paralel)
- [x] Dairesel/timeline görsel zamanlayıcı widget — `CircularTimerView` (Canvas, dolan halka + mm:ss geri sayım), animasyon API'si kullanmıyor, sade ve öngörülebilir. `domain/timer/FocusTimerEngine` (saf Kotlin) odak→mola geçişini yönetiyor.
- [x] Ayarlanabilir mola süreleri (Tiimo'nun şikayet edilen sabit-mola hatasından kaçın) — Ayarlar ekranında iki kaydırıcı (odak 5-90dk, mola 1-30dk), varsayılan 25dk/5dk ama serbestçe değiştirilebilir.
- [x] Kaçırılan görevlerde kırmızı/cezalandırıcı UI YOK — nötr, yargılamayan dil — `TaskUiStatus.WAITING` (Task'ta due-date olmadığı için "oluşturulma zamanına göre bir süredir bekleyen görev" olarak yorumlandı), hafif arka plan tonu + "Bu görev bekliyor" metni. Ayrıca: erken durdurulan odak oturumları için "Oturumu bitirdin, X dakika odaklandın" nötr özeti (suçlayıcı bir dil yok).

### Faz 5 — Monetizasyon Akışı ve Onboarding (Hafta 5-6)
- [x] 7 günlük deneme + yıllık abonelik ($39-59/yıl) + lifetime seçeneği ($79-99) — Yıllık $49.99 (7 gün ücretsiz deneme), Ömür boyu $89.99 (placeholder fiyatlar, sabit metin — gerçek ürün tanımlandığında dinamik fiyata geçilmeli). `SubscriptionRepository` soyutlaması + RevenueCat/Fake implementasyonları.
- [x] Onboarding: "aha momenti"ni ilk 2 dakikada göster (ilk görev parçalama deneyimi) — 3 ekranlı akış, canlı görev parçalama demosu, ilk görev otomatik kaydediliyor.
- [x] Paywall yeri: değer gösterildikten sonra, hemen açılışta değil — zorla açılan bir paywall YOK; onboarding sonunda opsiyonel bir geçiş + görev parçalama sonucunda (ücretsiz kullanıcı için yerel sonuç geldiğinde) nazik bir ipucu + Ayarlar'da her zaman erişilebilir bir giriş noktası.

### Faz 6 — Test, ASO, Lansman (Hafta 7-8)
- [ ] Kapalı test (internal testing track) — **KOD DIŞI, kullanıcıdan bekleniyor** (gerçek Play Console hesabı gerekiyor). Bkz. `docs/launch-checklist.md` § 6.
- [ ] r/ADHD ve ADHD içerik üreticileriyle beta davetleri (organik, ücretsiz erişim karşılığı geri bildirim) — **KOD DIŞI, pazarlama adımı**. Bkz. `docs/launch-checklist.md` § 7.
- [x] ASO: research-report.md'deki uzun-kuyruk terimler ("adhd task manager", "focus timer adhd" — hacim >20, zorluk <60 penceresi) — `docs/play-store-listing.md`'de title/short/full description taslağı, karakter sınırları doğrulandı (29/30, 78/80, 2236/4000).
- [x] Play Store listing metni: net, tıbbi iddiasız, "productivity" çerçeveli — `docs/play-store-listing.md`, tıbbi iddia yok, açık bir sorumluluk reddi var.
- [ ] Aşamalı yayın (staged rollout %10 → %50 → %100) — **KOD DIŞI**, ilk gerçek yayından sonra Play Console'da yapılacak. Bkz. `docs/launch-checklist.md` § 8.

**Bu fazda ayrıca (roadmap.md'de açıkça listelenmemiş ama Faz 6'nın doğal kapsamı olan) kod-tarafı işler**: release imzalama iskeleti (placeholder desen), release build minify+shrinkResources ile derleniyor, versiyonlama şeması, `CHANGELOG.md`, gizlilik politikası finalize, CI'a `assembleRelease`. Detay için CLAUDE.md → "Yeni Kararlar" Faz 6 bölümüne ve `docs/launch-checklist.md`'ye bak.

---

## 5. Risk Kayıt Defteri

| # | Risk | Olasılık | Etki | Azaltma |
|---|---|---|---|---|
| 1 | AccessibilityService kullanımı Play Store'da askıya alınmaya yol açar | Yüksek (eğer kullanılırsa) | Kritik | **UsageStatsManager kullan, AccessibilityService kullanma** (plana işlendi) |
| 2 | Gerçek zamanlı izleme, Android arka plan kısıtları nedeniyle teknik olarak vaat edildiği gibi çalışmaz | Orta | Yüksek | Faz 0 spike ile erken doğrula; foreground service + şeffaf bildirim ile kullanıcı beklentisini yönet. **ÇÖZÜLDÜ (2026-09-02, fiziksel cihaz)**: gecikme 885-2684ms ölçüldü (3sn polling yeterli), mola bildirimi gerçek süreç ölümünde (`kill -9`) doğru geldi, process-restart sonrası izlemenin sessizce durması bug'ı bulunup düzeltildi — bkz. CLAUDE.md "Çözülmüş / Doğrulanmış Kararlar". |
| 3 | Zaman çizelgesi kayar (solo geliştirici, iş+proje dengesi) | Orta | Orta | 8 haftalık gerçekçi tahmin kullan, "birkaç hafta" değil; Faz 0-2'yi MVP çekirdeği kabul et, Faz 3+ esnetilebilir |
| 4 | Trial-to-paid dönüşümü düşük kalır (<%3) | Orta | Yüksek | Onboarding'de "aha momenti"ni hızlandır; research-report.md'deki %15+ hedefine göre A/B test et |
| 5 | ADHD'ye özel pazarlama dili yanlışlıkla tıbbi iddia sayılır (Play Store/Apple politika ihlali) | Düşük-Orta | Yüksek | Listing metnini "wellness/productivity" çerçevesinde tut, tedavi/iyileştirme kelimelerinden kaçın |
| 6 | VC destekli rakipler (Motion, Inflow) pazarlama bütçesiyle görünürlüğü boğar | Orta | Orta | Performans reklamıyla yarışma; organik TikTok/Reddit + niş içerik üreticileri stratejisi kullan |

---

## 6. Başarı Metrikleri ve Karar Eşikleri

(research-report.md'deki önerilerden uyarlanmıştır)

- **Ay 2 (lansmandan sonra)**: Trial-to-paid <%3 ise → onboarding'i yeniden tasarla, %15 hedefle
- **Ay 7**: $1K MRR altındaysa → ana edinim kanalını değiştir (organik içerik stratejisini gözden geçir)
- **Herhangi bir zaman**: Play Store puanı 4.0 altına düşerse → yeni özellik geliştirmeyi durdur, bug/UX'e odaklan
- **Herhangi bir zaman**: Pil tüketimi/gecikme şikayetleri artarsa → foreground service sıklığını/UsageStatsManager polling aralığını küçült

---

## 7. Claude Code için İlk Adımlar

Bu klasörde Claude Code başlatıldığında önerilen ilk komut sırası:

1. `research-report.md` ve bu dosyayı oku, projeyi özetle
2. Faz 0 (teknik spike) için minimal bir Android projesi iskeleti oluştur
3. UsageStatsManager + foreground service prototipini kur ve test et
4. Spike sonucuna göre Faz 1'e geç

Bu dosya, proje ilerledikçe güncellenmesi gereken canlı bir dokümandır — yeni kararlar ve öğrenilenler buraya eklenmelidir.
