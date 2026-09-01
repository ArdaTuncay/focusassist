package com.ardatuncay.focusassist.domain.billing

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

/**
 * RevenueCat CustomerInfo/entitlement kontrolünün soyutlaması — gerçek RevenueCat çağrılarını
 * (`billing/RevenueCatSubscriptionRepository`) sahte/test implementasyonuyla
 * (`billing/FakeSubscriptionRepository`) kolayca değiştirebilmek için (bkz. roadmap.md Faz 5).
 * "Kullanıcı premium mi?" sorusunu tek bir yerden cevaplayan mekanizma budur.
 */
interface SubscriptionRepository {
    val status: StateFlow<SubscriptionStatus>

    suspend fun refresh()
    suspend fun purchaseAnnual(activity: Activity): PurchaseResult
    suspend fun purchaseLifetime(activity: Activity): PurchaseResult
    suspend fun restorePurchases(): PurchaseResult
}
