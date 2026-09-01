package com.ardatuncay.focusassist.billing

import android.app.Activity
import android.util.Log
import com.ardatuncay.focusassist.domain.billing.PurchaseResult
import com.ardatuncay.focusassist.domain.billing.SubscriptionRepository
import com.ardatuncay.focusassist.domain.billing.SubscriptionStatus
import com.ardatuncay.focusassist.domain.billing.SubscriptionTier
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Offering
import com.revenuecat.purchases.Offerings
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PeriodType
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.PurchasesError
import com.revenuecat.purchases.awaitCustomerInfo
import com.revenuecat.purchases.interfaces.PurchaseCallback
import com.revenuecat.purchases.interfaces.ReceiveCustomerInfoCallback
import com.revenuecat.purchases.interfaces.ReceiveOfferingsCallback
import com.revenuecat.purchases.models.StoreTransaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Gerçek RevenueCat SDK çağrılarını yapan implementasyon. Sadece `RevenueCatInitializer.isConfigured()`
 * true olduğunda (yani SDK gerçekten `Purchases.configure(...)` ile başlatıldığında) oluşturuluyor —
 * bkz. FocusAssistApplication. `Purchases.isConfigured` her çağrıda ek bir güvenlik kontrolü olarak
 * tekrar kontrol ediliyor.
 */
class RevenueCatSubscriptionRepository(externalScope: CoroutineScope) : SubscriptionRepository {

    private val _status = MutableStateFlow(SubscriptionStatus.FREE)
    override val status: StateFlow<SubscriptionStatus> = _status.asStateFlow()

    init {
        externalScope.launch { refresh() }
    }

    override suspend fun refresh() {
        if (!Purchases.isConfigured) return
        runCatching { Purchases.sharedInstance.awaitCustomerInfo() }
            .onSuccess { _status.value = it.toSubscriptionStatus() }
            .onFailure { Log.w(TAG, "CustomerInfo alınamadı", it) }
    }

    override suspend fun purchaseAnnual(activity: Activity): PurchaseResult =
        purchase(activity) { it.annual }

    override suspend fun purchaseLifetime(activity: Activity): PurchaseResult =
        purchase(activity) { it.lifetime }

    private suspend fun purchase(activity: Activity, selectPackage: (Offering) -> Package?): PurchaseResult {
        if (!Purchases.isConfigured) return PurchaseResult.Failed("RevenueCat yapılandırılmadı")
        val offering = fetchCurrentOffering() ?: return PurchaseResult.Failed("Teklif bulunamadı")
        val selected = selectPackage(offering) ?: return PurchaseResult.Failed("Paket bulunamadı")

        val params = PurchaseParams.Builder(activity, selected).build()
        return suspendCancellableCoroutine { continuation ->
            Purchases.sharedInstance.purchase(
                params,
                object : PurchaseCallback {
                    override fun onCompleted(storeTransaction: StoreTransaction, customerInfo: CustomerInfo) {
                        _status.value = customerInfo.toSubscriptionStatus()
                        if (continuation.isActive) continuation.resume(PurchaseResult.Success)
                    }

                    override fun onError(error: PurchasesError, userCancelled: Boolean) {
                        if (continuation.isActive) {
                            continuation.resume(
                                if (userCancelled) PurchaseResult.Cancelled else PurchaseResult.Failed(error.message)
                            )
                        }
                    }
                }
            )
        }
    }

    override suspend fun restorePurchases(): PurchaseResult {
        if (!Purchases.isConfigured) return PurchaseResult.Failed("RevenueCat yapılandırılmadı")
        return suspendCancellableCoroutine { continuation ->
            Purchases.sharedInstance.restorePurchases(object : ReceiveCustomerInfoCallback {
                override fun onReceived(customerInfo: CustomerInfo) {
                    _status.value = customerInfo.toSubscriptionStatus()
                    if (continuation.isActive) continuation.resume(PurchaseResult.Success)
                }

                override fun onError(error: PurchasesError) {
                    if (continuation.isActive) continuation.resume(PurchaseResult.Failed(error.message))
                }
            })
        }
    }

    private suspend fun fetchCurrentOffering(): Offering? = suspendCancellableCoroutine { continuation ->
        Purchases.sharedInstance.getOfferings(object : ReceiveOfferingsCallback {
            override fun onReceived(offerings: Offerings) {
                if (continuation.isActive) continuation.resume(offerings.current)
            }

            override fun onError(error: PurchasesError) {
                Log.w(TAG, "Offerings alınamadı: ${error.message}")
                if (continuation.isActive) continuation.resume(null)
            }
        })
    }

    private fun CustomerInfo.toSubscriptionStatus(): SubscriptionStatus {
        val entitlement = entitlements.active[PREMIUM_ENTITLEMENT_ID] ?: return SubscriptionStatus.FREE
        val tier = if (entitlement.periodType == PeriodType.TRIAL) {
            SubscriptionTier.TRIAL
        } else {
            SubscriptionTier.PREMIUM
        }
        return SubscriptionStatus(
            tier = tier,
            trialExpiresAtMillis = entitlement.expirationDate?.time,
            willRenew = entitlement.willRenew
        )
    }

    companion object {
        private const val TAG = "FocusAssist/RevenueCatSubscriptionRepository"

        // TODO: RevenueCat dashboard'da tanımlanacak entitlement kimliğiyle eşleşmeli
        // (Play Console ürünleri bu entitlement'a bağlanmalı).
        const val PREMIUM_ENTITLEMENT_ID = "premium"

        // TODO: Play Console'da oluşturulması gereken placeholder ürün ID'leri (bkz. README "Play
        // Console Kurulumu"). Kodda doğrudan KULLANILMIYOR — satın alma offering.annual/.lifetime
        // (paket TÜRÜNE göre) eşleştiriyor, bu ID'ler sadece Play Console/RevenueCat tarafında
        // doğru ürünlerin oluşturulduğunu doğrulamak için referans.
        const val PLACEHOLDER_ANNUAL_PRODUCT_ID = "focusassist_annual"
        const val PLACEHOLDER_LIFETIME_PRODUCT_ID = "focusassist_lifetime"
    }
}
