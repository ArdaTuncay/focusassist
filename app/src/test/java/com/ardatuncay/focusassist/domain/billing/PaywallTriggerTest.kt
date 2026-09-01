package com.ardatuncay.focusassist.domain.billing

import com.ardatuncay.focusassist.domain.breakdown.BreakdownSource
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaywallTriggerTest {

    @Test
    fun `free user with local result should see upsell`() {
        val shouldShow = PaywallTrigger.shouldShowBreakdownUpsell(
            status = SubscriptionStatus(SubscriptionTier.FREE),
            source = BreakdownSource.LOCAL
        )

        assertTrue(shouldShow)
    }

    @Test
    fun `free user with cloud result should not see upsell`() {
        // Bulut sonucu geldiyse (onboarding demo gibi bir istisna nedeniyle) ısrarcı bir ipucu göstermenin anlamı yok.
        val shouldShow = PaywallTrigger.shouldShowBreakdownUpsell(
            status = SubscriptionStatus(SubscriptionTier.FREE),
            source = BreakdownSource.CLOUD
        )

        assertFalse(shouldShow)
    }

    @Test
    fun `premium user should never see upsell regardless of source`() {
        val premium = SubscriptionStatus(SubscriptionTier.PREMIUM)

        assertFalse(PaywallTrigger.shouldShowBreakdownUpsell(premium, BreakdownSource.LOCAL))
        assertFalse(PaywallTrigger.shouldShowBreakdownUpsell(premium, BreakdownSource.CLOUD))
    }

    @Test
    fun `trial user should never see upsell regardless of source`() {
        val trial = SubscriptionStatus(SubscriptionTier.TRIAL, trialExpiresAtMillis = 123L)

        assertFalse(PaywallTrigger.shouldShowBreakdownUpsell(trial, BreakdownSource.LOCAL))
        assertFalse(PaywallTrigger.shouldShowBreakdownUpsell(trial, BreakdownSource.CLOUD))
    }
}
