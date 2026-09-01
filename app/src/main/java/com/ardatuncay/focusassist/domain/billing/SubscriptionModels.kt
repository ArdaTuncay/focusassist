package com.ardatuncay.focusassist.domain.billing

/**
 * Faz 5 — hangi özellik ücretsiz, hangisi premium (bkz. CLAUDE.md "Yeni Kararlar" için gerekçe):
 * - Bulut tabanlı AI görev parçalama (ClaudeTaskBreakdownProvider) = PREMIUM (her çağrının gerçek
 *   bir API maliyeti var).
 * - Yerel kural motoru, dikkat dağınıklığı ajanı, zamanlayıcı, görev listesi = HER ZAMAN ÜCRETSİZ
 *   (çekirdek deneyim/farklılaşma noktası, kilitlemek "aha momenti"ni engeller).
 */
enum class SubscriptionTier { FREE, TRIAL, PREMIUM }

data class SubscriptionStatus(
    val tier: SubscriptionTier,
    /** TRIAL ise deneme bitiş zamanı (epoch millis); PREMIUM/FREE'de anlamsız, null. */
    val trialExpiresAtMillis: Long? = null,
    val willRenew: Boolean = false
) {
    /** Bulut görev parçalama gibi premium özelliklere erişim hakkı olup olmadığı. */
    val isPremium: Boolean get() = tier == SubscriptionTier.TRIAL || tier == SubscriptionTier.PREMIUM

    companion object {
        val FREE = SubscriptionStatus(SubscriptionTier.FREE)
    }
}

sealed interface PurchaseResult {
    data object Success : PurchaseResult
    /** Kullanıcı satın almayı kendi isteğiyle iptal etti — hata DEĞİL, sessizce ele alınmalı. */
    data object Cancelled : PurchaseResult
    data class Failed(val message: String) : PurchaseResult
}
