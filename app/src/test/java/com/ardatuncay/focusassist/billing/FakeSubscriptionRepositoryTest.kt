package com.ardatuncay.focusassist.billing

import com.ardatuncay.focusassist.domain.billing.PurchaseResult
import com.ardatuncay.focusassist.domain.billing.SubscriptionStatus
import com.ardatuncay.focusassist.domain.billing.SubscriptionTier
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * SubscriptionRepository'nin sahte implementasyonuyla entitlement kontrolü (roadmap.md Faz 5).
 * [FakeSubscriptionRepository] gerçek RevenueCat anahtarı yokken uygulamanın canlı varsayılanı
 * olduğu için (bkz. FocusAssistApplication) burada test edilen davranış = gerçek çalışma zamanı davranışı.
 */
class FakeSubscriptionRepositoryTest {

    @Test
    fun `starts as FREE by default`() {
        val repository = FakeSubscriptionRepository()

        assertEquals(SubscriptionTier.FREE, repository.status.value.tier)
        assertFalse(repository.status.value.isPremium)
    }

    @Test
    fun `purchaseAnnual grants premium entitlement`() = runTest {
        val repository = FakeSubscriptionRepository()

        val result = repository.purchaseAnnual(activityStub())

        assertEquals(PurchaseResult.Success, result)
        assertTrue(repository.status.value.isPremium)
        assertEquals(SubscriptionTier.PREMIUM, repository.status.value.tier)
    }

    @Test
    fun `purchaseLifetime grants premium entitlement`() = runTest {
        val repository = FakeSubscriptionRepository()

        val result = repository.purchaseLifetime(activityStub())

        assertEquals(PurchaseResult.Success, result)
        assertTrue(repository.status.value.isPremium)
    }

    @Test
    fun `simulatePurchase toggles entitlement without a purchase call`() {
        val repository = FakeSubscriptionRepository()

        repository.simulatePurchase(SubscriptionTier.PREMIUM)
        assertTrue(repository.status.value.isPremium)

        repository.simulatePurchase(SubscriptionTier.FREE)
        assertFalse(repository.status.value.isPremium)
    }

    @Test
    fun `starts from a custom initial status when provided`() {
        val repository = FakeSubscriptionRepository(initialStatus = SubscriptionStatus(SubscriptionTier.TRIAL, trialExpiresAtMillis = 999L))

        assertEquals(SubscriptionTier.TRIAL, repository.status.value.tier)
        assertTrue(repository.status.value.isPremium)
    }

    // Activity'nin gerçek bir instance'ına ihtiyaç yok — FakeSubscriptionRepository onu hiç kullanmıyor.
    private fun activityStub(): android.app.Activity = MockActivity()

    private class MockActivity : android.app.Activity()
}
