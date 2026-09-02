# FocusAssist — Tasarım Promptu (Claude Design için)

Bu, Claude Design'a doğrudan yapıştırabileceğin bir tasarım brief'i. Amaç, mevcut jenerik Material3 varsayılan görünümünü (saf siyah/beyaz, sistem fontu, marka kimliği yok) bu uygulamaya özgü, sıcak ve oyunbaz-ama-olgun bir kimliğe dönüştürmek.

---

## Ürün Bağlamı

FocusAssist, yetişkin ADHD kullanıcıları için bir odaklanma/görev asistanı Android uygulaması. Çekirdek özellikler: AI destekli görev parçalama (bunaltıcı bir görevi küçük adımlara bölme), dikkat dağınıklığı anında nazik bildirim, ayarlanabilir odak/mola zamanlayıcısı. Ürünün temel ilkesi **"guilt-free" (suçlandırmayan) tasarım**: kaçırılan görevler için kırmızı/ünlem/ceza göstergesi yok, dil her zaman nötr ve yargılamayan.

Hedef kitle abonelik yorgunluğuna ve agresif/FOMO pazarlamaya karşı hassas; sakin, saygılı, "hustle culture" olmayan bir ton bekliyor.

## Tasarım Prensipleri

1. **Guilt-free by design** — hiçbir ekranda kırmızı/alarm rengi "başarısızlık" anlamında kullanılmaz. Kaçırılan/bekleyen durumlar nötr, sıcak bir tonla gösterilir.
2. **Alarm değil, şafak** — vurgu renkleri aciliyet/oyunlaştırma (kırmızı-yeşil) yerine "bulutların dağılması" metaforunu taşır: odak = güneşin bulutları yarması (amber), mola = gökyüzünün durulması (toz mavisi).
3. **Yoğunluk değil nefes alanı** — ADHD kullanıcıları için bilişsel yükü azaltmak öncelikli: bol boşluk, ekran başına az eşzamanlı seçenek, aşırı yoğun bilgi mimarisinden kaçın.
4. **Ekran başına bir "an"** — dikkat çekici hareket/vurgu tek bir noktada yoğunlaşır (ör. odak zamanlayıcısının halka animasyonu), her yerde saçılmış hover/fade efektleri yok.

## Renk Sistemi

**Açık tema (öncelikli):**
| Rol | Renk | Hex |
|---|---|---|
| Zemin | Sıcak beyaz (kirli beyaz, kliniksel değil — krem/sarıya kaçmaz) | `#FAFAF7` |
| Yüzey/kart | Zeminden hafif ayrışan beyaz | `#F3F2EE` |
| Birincil metin | Sıcak antrasit (saf siyah değil) | `#2B2825` |
| İkincil metin | Yumuşak gri-kahve | `#6F6A62` |
| **Odak vurgusu** (amber/bal) | Sıcak, doygun olmayan amber — birincil aksiyonlar, ODAK fazı | `#D9A441` |
| **Mola vurgusu** (toz mavisi) | Dustanmış periwinkle — MOLA fazı, ikincil aksiyonlar | `#7C87AC` |
| Nötr/bekleyen durum | Ilık taupe (KIRMIZI DEĞİL) | `#A8A296` |

**Koyu tema:**
| Rol | Renk | Hex |
|---|---|---|
| Zemin | Sıcak kömür (saf siyah `#000000` DEĞİL) | `#211E1A` |
| Yüzey/kart | Zeminden hafif ayrışan koyu | `#2A2622` |
| Birincil metin | Sıcak beyazımsı | `#F3F0EB` |
| Odak vurgusu | Aynı amber, koyu zeminde hafif parlatılmış | `#E3B15C` |
| Mola vurgusu | Aynı periwinkle, koyu zeminde hafif parlatılmış | `#95A0C4` |
| Nötr/bekleyen durum | Açık taupe | `#B8B2A6` |

Not: Şu anki build'de Material You'nun varsayılan lavanta/mor tonu her yerde kullanılıyor (butonlar, switch'ler) — bu tamamen kaldırılmalı, yukarıdaki amber/periwinkle ikilisiyle değiştirilmeli.

## Maskot ve İllüstrasyon Sistemi

**Konsept**: Küçük, sakin bir tilki karakteri. Tilki seçildi çünkü doğal turuncu-amber tonu zaten "odak" vurgu rengiyle örtüşüyor (maskotun kendi rengi markanın odak rengi) — ve tilkiler hem kısa patlamalı uyanıklık hem de uzun tembel dinlenme dönemleriyle bilinir, bu da ODAK/MOLA ikiliğiyle doğal olarak örtüşüyor. (Bu bir öneri — Claude Design'da başka bir sakin yaratık da denenebilir, ama "manik/enerjik" değil "sakin ama sevimli" karakter olmalı.)

**Davranış/durumlar**:
- MOLA'da: kıvrılmış, gözleri kapalı veya yarı açık, rahat
- ODAK'ta: dik oturan, hafif parlayan/uyanık, ama sakin — heyecanlı/zıplayan değil
- Görev tamamlandığında: küçük, sıcak bir kutlama animasyonu (ör. kuyruk sallama, hafif bir "iyi iş" pozu) — ama bu KISA ve SIK OLMAYAN bir an, her etkileşimde patlamalı bir ödül döngüsü değil
- **Karakter ASLA üzgün/hayal kırıklığına uğramış/suçlayıcı bir pozda gösterilmez** — kaçırılan görev, geciken oturum gibi durumlarda maskot ya hiç görünmez ya da nötr/rahat bir pozda kalır. Duolingo'nun "üzgün baykuş" bildirim mekaniği kesinlikle YOK.

**Nerede görünür (seçici, her yerde değil)**: Onboarding karşılama ekranı, Odak/zamanlayıcı ekranının bir köşesinde (ODAK/MOLA durumuna göre pozu değişir), görev tamamlama anındaki kısa kutlama. Görev listesi ve Ayarlar gibi sık kullanılan/yoğun bilgi ekranlarında maskot YOK ya da çok küçük/arka planda — bu ekranlar sade ve hızlı taranabilir kalmalı.

## Canlılık Dengesi (Renk Sisteminin Uygulanışı)

- **Günlük/fonksiyonel yüzeyler** (görev listesi, ayarlar, genel arayüz kromu): yukarıdaki sakin/pastel renk tablosuna sadık kalın — bol beyaz alan, düşük doygunluk.
- **Maskot ve kutlama anları**: burada daha doygun/canlı tonlar serbest — maskotun kendi rengi (sıcak turuncu-amber), kutlama animasyonundaki parıltı/konfeti gibi detaylar daha canlı olabilir.
- Yani "canlılık" tüm arayüze yayılan bir şey değil, maskotta ve özel anlarda yoğunlaşan bir cep — günlük kullanım sakin kalıp, karakter ve başarı anları sıcak/enerjik hissettiriyor.

## Hafif Oyunlaştırma Kuralları (Cezasız)

- Görev tamamlama = küçük, sıcak bir görsel kutlama (maskot + hafif animasyon). Bu kadar.
- **Streak sayacı YOK.** Kaçırılan gün/görev için hiçbir ceza, uyarı, azalan bir sayaç YOK.
- Bildirimler asla suçlandırıcı olmaz ("Seni özledik" tarzı baskı mesajları yok) — mevcut nazik/kısa-net/esprili müdahale tonu ayarları (Faz 3'te kurulan) bu kutlama anlarına da aynı ilkeyle uygulanır.
- Oyunlaştırma "kaybetmemek için oyna" değil, "başardığında küçük bir an yaşa" mantığında.

## Tipografi

İki aile, net biçimde ayrışan:
- **Başlıklar/UI etiketleri**: Sora (geometrik ama yumuşak köşeli, karakterli — "Görevlerim", "Odak Modu" gibi kısa fonksiyonel başlıklar için)
- **Gövde metni/liste içeriği**: Inter (son derece okunaklı, nötr — görev açıklamaları, ayar metinleri için, ADHD kullanıcılarında hızlı taranabilirlik kritik)

İkisi de Google Fonts üzerinden ücretsiz, Android'de Compose'un downloadable fonts API'siyle kolayca kullanılabilir.

Kaçının: tüm-büyük-harf etiketler, başlıkta tek kelimeyi vurgulamak, gereksiz "eyebrow" etiketleri, ok (→) ile biten buton metinleri.

## Şekil ve Yerleşim Sistemi

- Köşe yarıçapı **hiyerarşiye göre değişsin** — her şeyi aynı yuvarlaklıkta "kart" yapmayın (jenerik SaaS-kart görünümü). Birincil aksiyon butonları tam pill-şekilli kalsın (mevcut haliyle iyi), liste öğeleri daha ölçülü bir yarıçap (12-16dp), üst düzey bölüm konteynerleri neredeyse köşeli (4-8dp) — bu üç seviye görsel hiyerarşi kurar.
- Gölge kullanımı minimal — düz renk/kontrast farkıyla derinlik ver, jenerik "her kartın altında aynı yumuşak gri gölge" tuzağına düşme.
- Bol beyaz alan, yoğun grid değil.

## Ekran Bazlı Yönlendirme

**Onboarding (karşılama ekranı)**: Şu an düz siyah zemin + ortalanmış metin. Buraya TEK bir görsel "an" ekle — amber ve periwinkle'ın yumuşak, bulanık bir gradient olarak birleştiği, "bulutların dağılması" hissi veren bir arka plan illüstrasyonu/gradyanı. Bu, uygulamanın tek büyük görsel imza anı olsun; diğer ekranlar sakin ve statik kalır.

**Görevlerim (liste)**: Boş durum şu an sadece düz metin ("Henüz görev yok..."). Sıcak, çizgisel (line-art) küçük bir illüstrasyon ekleyin — klinik değil, davetkâr. Görev kartları üç seviyeli köşe yarıçapı sistemine uysun.

**Odak Modu (zamanlayıcı)**: Mevcut dairesel zamanlayıcı halkası, ODAK fazında amber, MOLA fazında periwinkle ile dolsun — bu, uygulamanın en önemli görsel "nefes alma" anı, buraya en çok özen gösterilmeli.

**Ayarlar**: Şu anki jenerik Material switch/radio bileşenleri yerine, amber/periwinkle paletine uyan özel stillendirilmiş kontroller. Sistem varsayılan lavanta rengi hiçbir yerde kalmamalı.

## Kesinlikle Kaçının

- AI-üretimi tasarımların klişe imzaları: krem zemin + terrakota vurgu (`#D97757` civarı — bu Anthropic'in kendi arayüz rengi, kullanılırsa "AI ile yapıldı" izlenimi verir), saf siyah zemin + neon vurgu, her kartın altında aynı yumuşak gri gölge, tüm-büyük-harf etiketler, nokta işaretleriyle ayrılmış meta bilgi ("A · B · C").
- Kırmızı/turuncu-alarm rengi — hiçbir yerde "hata/başarısızlık/kaçırıldı" anlamında kullanılmasın.
- Material You'nun mevcut varsayılan mor/lavanta rengi tamamen kaldırılsın.
- Maskotun üzgün/hayal kırıklığına uğramış/suçlayıcı bir versiyonu ASLA çizilmesin — bu, projenin "guilt-free" ilkesini doğrudan ihlal eder. Streak sayacı, azalan ödül göstergesi, veya kaçırılan gün için herhangi bir görsel ceza YOK.
- Maskot/canlı renkler görev listesi ve ayarlar gibi yoğun bilgi ekranlarını domine etmesin — bu ekranlar sade kalmalı, canlılık seçici anlarda (onboarding, odak ekranı, kutlama) yaşanmalı.

## Teknik Not

Nihai uygulama Jetpack Compose + Material3 üzerine kurulu. Claude Design'dan çıkan görsel yönü, daha sonra bir Compose `ColorScheme` (light + dark) ve `Typography` nesnesine çevrilecek — yani renk/tipografi kararlarının net hex değerleri ve rol eşlemeleri olarak (yukarıdaki tablo gibi) çıkması, doğrudan koda aktarılabilir olması açısından önemli.
