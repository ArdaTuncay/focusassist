package com.ardatuncay.focusassist.domain.intervention

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InterventionThrottleTest {

    @Test
    fun `first intervention for a package is always allowed`() {
        val throttle = InterventionThrottle(clock = { 1_000L })

        assertTrue(throttle.shouldIntervene("com.instagram.android", cooldownMillis = 60_000L))
    }

    @Test
    fun `second intervention within cooldown window is blocked`() {
        var now = 0L
        val throttle = InterventionThrottle(clock = { now })

        assertTrue(throttle.shouldIntervene("com.instagram.android", cooldownMillis = 60_000L))
        now += 30_000L // cooldown 60sn, sadece 30sn geçti
        assertFalse(throttle.shouldIntervene("com.instagram.android", cooldownMillis = 60_000L))
    }

    @Test
    fun `intervention allowed again after cooldown elapses`() {
        var now = 0L
        val throttle = InterventionThrottle(clock = { now })

        assertTrue(throttle.shouldIntervene("com.instagram.android", cooldownMillis = 60_000L))
        now += 60_001L
        assertTrue(throttle.shouldIntervene("com.instagram.android", cooldownMillis = 60_000L))
    }

    @Test
    fun `cooldown is tracked independently per package`() {
        var now = 0L
        val throttle = InterventionThrottle(clock = { now })

        assertTrue(throttle.shouldIntervene("com.instagram.android", cooldownMillis = 60_000L))
        // Farklı bir uygulama için cooldown hiç başlamamış olmalı, hemen izin vermeli.
        assertTrue(throttle.shouldIntervene("com.google.android.youtube", cooldownMillis = 60_000L))
    }
}
