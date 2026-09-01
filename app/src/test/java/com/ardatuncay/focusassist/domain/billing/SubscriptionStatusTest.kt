package com.ardatuncay.focusassist.domain.billing

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubscriptionStatusTest {

    @Test
    fun `FREE tier is not premium`() {
        assertFalse(SubscriptionStatus(SubscriptionTier.FREE).isPremium)
    }

    @Test
    fun `TRIAL tier is premium (entitled during trial)`() {
        assertTrue(SubscriptionStatus(SubscriptionTier.TRIAL, trialExpiresAtMillis = 1L).isPremium)
    }

    @Test
    fun `PREMIUM tier is premium`() {
        assertTrue(SubscriptionStatus(SubscriptionTier.PREMIUM).isPremium)
    }

    @Test
    fun `default FREE constant is not premium and has no trial date`() {
        val status = SubscriptionStatus.FREE

        assertFalse(status.isPremium)
        assertFalse(status.willRenew)
    }
}
