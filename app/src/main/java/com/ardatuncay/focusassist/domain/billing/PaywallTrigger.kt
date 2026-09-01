package com.ardatuncay.focusassist.domain.billing

import com.ardatuncay.focusassist.domain.breakdown.BreakdownSource

/**
 * Paywall'ı ne zaman/nerede öne çıkaracağımıza karar veren saf mantık (bkz. roadmap.md Faz 5:
 * "değer gösterildikten sonra, hemen açılışta değil" — hiçbir yerde zorla/otomatik açılan bir
 * paywall YOK, sadece bir giriş noktasının vurgulanıp vurgulanmayacağına karar veriliyor).
 */
object PaywallTrigger {

    /**
     * Görev parçalama sonucu yerel motordan geldiğinde (kullanıcı premium değilken) TaskBreakdownScreen'de
     * nazik bir "Premium'a göz at" ipucu gösterilsin mi? Sonuç zaten bulut kaynaklıysa (kullanıcı
     * zaten premium/deneme aşamasında VEYA bu bir onboarding demo çağrısıysa) ya da kullanıcı zaten
     * premium/deneme aşamasındaysa göstermenin bir anlamı yok.
     */
    fun shouldShowBreakdownUpsell(status: SubscriptionStatus, source: BreakdownSource): Boolean =
        !status.isPremium && source == BreakdownSource.LOCAL
}
