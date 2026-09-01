# Gizlilik Politikası (TASLAK — henüz yayınlanmadı)

> **Durum**: Bu bir taslaktır, gerçek Play Store lansmanından önce hukuki gözden geçirmeden
> geçmelidir. Yer tutucu URL'ler ve tarihler `[TODO]` ile işaretlendi.

**Son güncelleme**: [TODO: yayın tarihi]
**Uygulama**: FocusAssist
**Geliştirici**: [TODO: geliştirici/şirket adı], iletişim: ardatuncay05@gmail.com

## Özet (kısa versiyon)

FocusAssist verilerinizi **cihazınızda** tutar. Hesap oluşturmanız gerekmez, bulut senkronizasyonu
yoktur (v1). Görevleriniz ve odak oturumu geçmişiniz yalnızca telefonunuzda, yerel bir veritabanında
saklanır.

## Topladığımız Veriler

### Cihazda kalan veriler (bize gönderilmez)
- **Görevler**: eklediğiniz görev başlıkları, tamamlanma durumu (Room/SQLite, yerel).
- **Odak oturumları**: başlangıç/bitiş zamanı, planlanan süre, dikkat dağınıklığı sayısı.
- **Kullanım erişimi verisi**: `UsageStatsManager` API'si aracılığıyla, siz Odak Modu'nu açtığınızda
  hangi uygulamaların ön plana geçtiği bilgisi (yalnızca ayarlarınızda tanımlı "dağıtıcı uygulamalar"
  listesiyle karşılaştırmak için, cihaz dışına gönderilmez).

### Bize/üçüncü taraflara gönderilen veriler
- **AI görev parçalama** (Faz 2, henüz aktif değil): Bir görevi "adımlara ayır" özelliğini
  kullandığınızda, görev metni bulut LLM sağlayıcısına gönderilir. [TODO: sağlayıcı adı ve linki
  eklenecek — o zaman bu bölüm güncellenmeli].
- **Abonelik/satın alma**: Google Play Billing ve RevenueCat üzerinden satın alma işlemleri
  yürütülür; RevenueCat'in kendi gizlilik politikası (https://www.revenuecat.com/privacy) geçerlidir.
  Kişisel kimlik bilgisi değil, anonim bir kullanıcı/cihaz kimliği paylaşılır.
- **Analitik** (Faz 5+, henüz aktif değil): Gizlilik-öncelikli, minimal analitik eklenirse bu bölüm
  güncellenecek ve hangi verinin toplandığı açıkça listelenecek.

## Ne Toplamıyoruz

- Konum verisi
- Kişi/rehber verisi
- Diğer uygulamaların içeriği (yalnızca hangi uygulamanın ön planda olduğu, UsageStatsManager
  aracılığıyla — bu bir erişilebilirlik/ekran okuma değildir, bkz. Teknik Not)

## Teknik Not: UsageStatsManager vs Erişilebilirlik Hizmetleri

FocusAssist, dikkat dağınıklığı algılama için Android'in `UsageStatsManager` API'sini kullanır — bu,
Forest ve Opal gibi uygulamaların da kullandığı, Google Play politikasına uygun, standart bir
kullanım-istatistiği API'sidir. **AccessibilityService (erişilebilirlik hizmeti) KULLANILMAZ.** Bu
izin ekran içeriğinizi okumaz; yalnızca hangi uygulamanın ön planda olduğunu bilir.

## Veri Saklama ve Silme

Tüm veriler cihazınızda kalır. Uygulamayı kaldırdığınızda (uninstall) tüm yerel veriler silinir.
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

Bu politika güncellenirse, önemli değişiklikler uygulama içinde bildirilecektir. [TODO: versiyon
geçmişi tablosu eklenecek.]
