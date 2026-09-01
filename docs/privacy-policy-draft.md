# Gizlilik Politikası (TASLAK — henüz yayınlanmadı)

> **Durum**: Bu bir taslaktır ve **hukuki tavsiye değildir**. Gerçek Play Store lansmanından önce
> senin (mümkünse bir avukatın) tarafından gözden geçirilmesi gerekiyor — bkz.
> `docs/launch-checklist.md`. Yer tutucu URL'ler ve tarihler `[TODO]` ile işaretlendi. Faz 6'da,
> Faz 0-5'te gerçekte inşa edilen veri akışlarına göre güncellendi (artık "henüz aktif değil"
> notları yok — özellikler kodda var, sadece gerçek API anahtarları/hesaplar eksik).

**Son güncelleme**: [TODO: yayın tarihi]
**Uygulama**: FocusAssist
**Geliştirici**: [TODO: geliştirici/şirket adı], iletişim: ardatuncay05@gmail.com

## Özet (kısa versiyon)

FocusAssist **yerel-öncelikli**: görevlerin, odak oturumu geçmişin ve tercihlerin cihazında kalır.
Hesap oluşturman gerekmez, bulut senkronizasyonu yoktur (v1). İki özellik cihazından veri gönderir ve
her ikisi de **opsiyoneldir**: (1) bulut destekli AI görev parçalama açıkça kullanırsan görev metnini
Anthropic'e gönderir, (2) premium'a abone olursan satın alma bilgin RevenueCat/Google Play üzerinden
işlenir. Bu iki özelliği hiç kullanmazsan hiçbir verin cihazından çıkmaz.

## Topladığımız Veriler

### Cihazda kalan veriler (bize/üçüncü taraflara gönderilmez)

- **Görevler**: eklediğin görev başlıkları, tamamlanma durumu, oluşturulma zamanı (Room/SQLite, yerel).
- **Odak oturumları**: başlangıç/bitiş zamanı, planlanan süre, dikkat dağınıklığı sayısı, hangi göreve
  bağlı olduğu (varsa).
- **Kullanım erişimi verisi**: `UsageStatsManager` API'si aracılığıyla, Odak Modu açıkken hangi
  uygulamaların ön plana geçtiği bilgisi — SADECE senin Ayarlar'dan seçtiğin "dağıtıcı uygulamalar"
  listesiyle cihaz üzerinde karşılaştırmak için kullanılır, cihaz dışına hiç gönderilmez, sunucuda
  saklanmaz.
- **Dağıtıcı uygulama seçimlerin ve tercihlerin**: bildirim tonu, cooldown süresi, odak/mola süreleri
  gibi ayarlar (Room, yerel).
- **Görev parçalama önbelleği**: daha önce sorduğun görevlerin mikro-adım sonuçları (Room, yerel) —
  aynı görevi tekrar sorduğunda API'ye tekrar gitmemek için.

### Bulut AI görev parçalama kullanırsan (opsiyonel, açıkça tetiklenen bir eylem)

Bir görevin yanındaki "Adımlara böl" düğmesine dokunduğunda ve bulut özelliği aktifse (premium/deneme
kullanıcısı VE geliştirici tarafında gerçek bir API anahtarı yapılandırılmışsa): **görev başlığının
metni Anthropic'e (Claude API sağlayıcısı) gönderilir**, mikro adımlara bölünüp sana gösterilir.
Anthropic'in kendi gizlilik politikası geçerlidir: https://www.anthropic.com/legal/privacy

Bu özellik yoksa VEYA çağrı başarısız olursa, tamamen cihaz üzerinde çalışan bir yerel şablon motoru
kullanılır — hiçbir veri cihaz dışına çıkmaz. Hangi kaynaktan geldiği ("Bulut önerisi" / "Çevrimdışı
öneri") uygulama içinde her zaman gösterilir.

### Premium'a abone olursan (opsiyonel)

Satın alma/abonelik işlemleri Google Play Billing ve RevenueCat üzerinden yürütülür:

- **Google Play**: ödeme bilgilerin doğrudan Google tarafından işlenir, FocusAssist'e hiç ulaşmaz.
- **RevenueCat**: abonelik durumunu (aktif/deneme/iptal, satın alma tarihi gibi) senkronize etmek için
  anonim bir kullanıcı/cihaz kimliği ve satın alma meta verisi RevenueCat'e gönderilir — isim, e-posta
  veya ödeme bilgisi DEĞİL. RevenueCat'in gizlilik politikası: https://www.revenuecat.com/privacy

## Ne Toplamıyoruz

- Konum verisi
- Kişi/rehber verisi
- Diğer uygulamaların İÇERİĞİ (ekran görüntüsü, metin, vb.) — yalnızca hangi uygulamanın ön planda
  olduğu bilgisi, UsageStatsManager aracılığıyla (bkz. Teknik Not)
- İsim, e-posta, telefon numarası (uygulama hesapsız çalışır)
- Reklam kimlikleri veya üçüncü taraf reklam/izleme SDK'ları

## Teknik Not: UsageStatsManager vs Erişilebilirlik Hizmetleri

FocusAssist, dikkat dağınıklığı algılama için Android'in `UsageStatsManager` API'sini kullanır — bu,
Forest ve Opal gibi uygulamaların da kullandığı, Google Play politikasına uygun, standart bir
kullanım-istatistiği API'sidir. **AccessibilityService (erişilebilirlik hizmeti) KULLANILMAZ.** Bu
izin ekran içeriğinizi okumaz; yalnızca hangi uygulamanın ön planda olduğunu bilir.

## Veri Saklama ve Silme

Cihazda kalan tüm veriler (görevler, odak geçmişi, ayarlar, önbellek) uygulamayı kaldırdığında
(uninstall) silinir. Bulut AI çağrısında gönderilen görev metninin Anthropic tarafında ne kadar
saklandığı Anthropic'in kendi politikasına tabidir (bkz. yukarıdaki link). RevenueCat'e giden anonim
abonelik verisi için RevenueCat'in kendi saklama politikası geçerlidir.
[TODO v2: bulut senkronizasyonu eklenirse bu bölüm sunucu tarafı saklama/silme politikasını
içerecek şekilde güncellenmeli.]

## Çocukların Gizliliği

FocusAssist 13 yaş altı çocuklara yönelik değildir. [TODO: yaş sınırı ve COPPA/GDPR-K uyumluluğu
hukuki gözden geçirmeden sonra netleştirilecek.]

## Tıbbi Sorumluluk Reddi

FocusAssist bir tıbbi teşhis veya tedavi aracı DEĞİLDİR. ADHD veya başka bir sağlık durumunu
tedavi ettiği/iyileştirdiği iddia edilmez. Bir üretkenlik/odaklanma aracıdır. Sağlık kararları için
bir sağlık uzmanına danışın.

## İletişim

Sorularınız için: ardatuncay05@gmail.com [TODO: yayın öncesi kalıcı bir destek e-postası/formu ile
değiştirilebilir]

## Değişiklikler

Bu politika güncellenirse, önemli değişiklikler uygulama içinde bildirilecektir.

| Tarih | Değişiklik |
|---|---|
| 2026-09-01 | Faz 6: taslak, Faz 0-5'te inşa edilen gerçek veri akışlarına göre (UsageStats, Anthropic, RevenueCat) güncellendi. |
| [TODO] | İlk yayın tarihi ve hukuki gözden geçirme sonrası son hâli. |
