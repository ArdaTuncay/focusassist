# Changelog

Bu proje [Semantic Versioning](https://semver.org/) kullanıyor (`MAJOR.MINOR.PATCH`). Versiyonlama
şemasının kod tarafı için bkz. `README.md` → "Versiyonlama" ve `app/build.gradle.kts`.

## [0.1.0] — 2026-09-01 (henüz yayınlanmadı)

Faz 0'dan Faz 6'nın kod-tarafı işlerine kadar, otonom oturumlar halinde geliştirilen ilk sürüm.
Gerçek bir Play Store yayını henüz yapılmadı — bkz. `docs/launch-checklist.md`.

### Eklenenler

- **Dikkat dağınıklığı ajanı**: `UsageStatsManager` tabanlı, kullanıcı tanımlı dağıtıcı uygulama
  listesi, nazik/yargılamayan müdahale bildirimleri (3 ton seçeneği: Nazik/Kısa ve net/Esprili),
  ayarlanabilir cooldown (spam önleme).
- **AI görev parçalama**: Bulut tabanlı (Anthropic Claude, premium) ve her zaman ücretsiz bir yerel
  kural motoru fallback'i, sonuç önbellekleme.
- **Odak zamanlayıcısı**: Dairesel, sade bir Canvas widget'ı; ayarlanabilir odak/mola süreleri;
  otomatik odak→mola geçişi (mola→odak OTOMATİK DEĞİL — kullanıcı kararı); "Mola bitti" bildirimi
  WorkManager ile process death'e dayanıklı şekilde planlanıyor.
- **Guilt-free tasarım**: Uzun süredir bekleyen görevler için nötr bir "bekliyor" durumu (kırmızı/ceza
  YOK), erken durdurulan odak oturumları için nötr bir özet ("X dakika odaklandın").
- **Görev listesi**: Ekleme/listeleme/tamamlama/silme, Room ile yerel kalıcılık.
- **Monetizasyon**: Onboarding (3 ekran, canlı görev parçalama demosu), agresif olmayan bir paywall
  (yıllık $49.99/7 gün deneme + ömür boyu $89.99, placeholder fiyatlar), RevenueCat entegrasyonu
  (gerçek anahtar/ürün olmadan `FakeSubscriptionRepository` ile güvenli varsayılan).
- **Gizlilik**: Hesapsız, yerel-öncelikli veri saklama; gizlilik politikası taslağı
  (`docs/privacy-policy-draft.md`).
- **ASO/Play Store**: Listing metni taslağı (`docs/play-store-listing.md`).
- **CI**: GitHub Actions ile her push'ta lint + unit test + assembleDebug + assembleRelease
  (henüz gerçek bir remote'a push edilmedi, hiç çalıştırılmadı).

### Bilinen Sınırlamalar / Test Edilmemiş Alanlar

Bkz. `CLAUDE.md` → "Bekleyen Kararlar" ve `docs/launch-checklist.md`. Özet: polling aralığı (3sn),
Anthropic API entegrasyonu, RevenueCat entegrasyonu ve `isMonitoring` göstergesi gerçek anahtarlarla/
cihazlarla henüz doğrulanmadı — hepsi kod incelemesi ve unit testlerle (mock/fake veriyle)
doğrulandı, uçtan uca değil.
