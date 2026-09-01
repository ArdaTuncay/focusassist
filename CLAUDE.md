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
- [ ] Faz 0: Teknik doğrulama spike'ı (UsageStatsManager + foreground service) — henüz başlanmadı
- [ ] Faz 1: Mimari ve iskelet
- [ ] Faz 2: AI görev parçalama
- [ ] Faz 3: Dikkat dağınıklığı ajanı
- [ ] Faz 4: Zamanlayıcı/UX
- [ ] Faz 5: Monetizasyon
- [ ] Faz 6: Test ve lansman

*(Bu listeyi ilerledikçe güncelle — hangi fazdaysak Claude Code oradan devam etsin.)*

## Yeni Kararlar Buraya Eklenir
Proje ilerledikçe alınan önemli mimari/ürün kararlarını (ve neden alındıklarını) buraya kısa maddeler halinde ekle. Detaylı gerekçe için roadmap.md'deki Risk Kayıt Defteri'ne bak.
