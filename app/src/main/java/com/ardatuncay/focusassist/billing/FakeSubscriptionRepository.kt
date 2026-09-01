package com.ardatuncay.focusassist.billing

import android.app.Activity
import com.ardatuncay.focusassist.domain.billing.PurchaseResult
import com.ardatuncay.focusassist.domain.billing.SubscriptionRepository
import com.ardatuncay.focusassist.domain.billing.SubscriptionStatus
import com.ardatuncay.focusassist.domain.billing.SubscriptionTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Gerçek bir RevenueCat API anahtarı olmadan (bkz. RevenueCatInitializer) uygulamanın güvenli
 * varsayılanı — her zaman FREE ile başlar, hiçbir sunucu çağrısı yapmaz. Aynı zamanda unit testler
 * için de kullanılıyor (bkz. roadmap.md Faz 5 "sahte implementasyon" gereksinimi).
 *
 * [simulatePurchase] gerçek bir satın alma UI akışını (RevenueCat'in gösterdiği native Play Billing
 * ekranı olmadan) test etmek için var — Ayarlar ekranında sadece bu repository kullanılıyorken
 * görünen bir "Test modu" anahtarıyla tetikleniyor, gerçek kullanıcıya asla gösterilmiyor.
 */
class FakeSubscriptionRepository(
    initialStatus: SubscriptionStatus = SubscriptionStatus.FREE
) : SubscriptionRepository {

    private val _status = MutableStateFlow(initialStatus)
    override val status: StateFlow<SubscriptionStatus> = _status.asStateFlow()

    /** Test/debug amaçlı: gerçek bir satın alma çağrısı yapmadan durumu değiştirir. */
    fun simulatePurchase(tier: SubscriptionTier) {
        _status.value = SubscriptionStatus(tier = tier)
    }

    override suspend fun refresh() {
        // Sunucu yok, saklanacak bir şey yok — no-op.
    }

    override suspend fun purchaseAnnual(activity: Activity): PurchaseResult {
        _status.value = SubscriptionStatus(tier = SubscriptionTier.PREMIUM, willRenew = true)
        return PurchaseResult.Success
    }

    override suspend fun purchaseLifetime(activity: Activity): PurchaseResult {
        _status.value = SubscriptionStatus(tier = SubscriptionTier.PREMIUM, willRenew = false)
        return PurchaseResult.Success
    }

    override suspend fun restorePurchases(): PurchaseResult = PurchaseResult.Success
}
