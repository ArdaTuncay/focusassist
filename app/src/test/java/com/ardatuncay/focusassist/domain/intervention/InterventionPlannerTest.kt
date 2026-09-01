package com.ardatuncay.focusassist.domain.intervention

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InterventionPlannerTest {

    private fun settings(
        nudgesEnabled: Boolean = true,
        tone: InterventionTone = InterventionTone.GENTLE,
        cooldownMillis: Long = 60_000L
    ) = InterventionSettings(nudgesEnabled = nudgesEnabled, tone = tone, cooldownMillis = cooldownMillis)

    @Test
    fun `no active session means no intervention`() {
        val planner = InterventionPlanner(InterventionThrottle(clock = { 0L }))

        val plan = planner.plan(
            distractingPackageName = "com.instagram.android",
            distractingAppLabel = "Instagram",
            activeSession = null,
            settings = settings()
        )

        assertNull(plan)
    }

    @Test
    fun `nudges disabled means no intervention even with active session`() {
        val planner = InterventionPlanner(InterventionThrottle(clock = { 0L }))

        val plan = planner.plan(
            distractingPackageName = "com.instagram.android",
            distractingAppLabel = "Instagram",
            activeSession = ActiveFocusSession(id = 1L, taskTitle = "Rapor yaz"),
            settings = settings(nudgesEnabled = false)
        )

        assertNull(plan)
    }

    @Test
    fun `active session and enabled nudges produce a plan with correct tone`() {
        val planner = InterventionPlanner(InterventionThrottle(clock = { 0L }))

        val plan = planner.plan(
            distractingPackageName = "com.instagram.android",
            distractingAppLabel = "Instagram",
            activeSession = ActiveFocusSession(id = 1L, taskTitle = "Rapor yaz"),
            settings = settings(tone = InterventionTone.DIRECT)
        )

        assertTrue(plan != null)
        assertEquals(1L, plan!!.sessionId)
        assertEquals("Instagram açık. \"Rapor yaz\" için geri dön.", plan.content.text)
    }

    @Test
    fun `cooldown blocks a second intervention for the same package`() {
        var now = 0L
        val planner = InterventionPlanner(InterventionThrottle(clock = { now }))
        val session = ActiveFocusSession(id = 1L, taskTitle = null)

        val first = planner.plan("com.instagram.android", "Instagram", session, settings())
        now += 1_000L // cooldown 60sn, sadece 1sn geçti
        val second = planner.plan("com.instagram.android", "Instagram", session, settings())

        assertTrue(first != null)
        assertNull(second)
    }

    @Test
    fun `message has no task reference when session has no linked task`() {
        val planner = InterventionPlanner(InterventionThrottle(clock = { 0L }))

        val plan = planner.plan(
            distractingPackageName = "com.google.android.youtube",
            distractingAppLabel = "YouTube",
            activeSession = ActiveFocusSession(id = 2L, taskTitle = null),
            settings = settings(tone = InterventionTone.GENTLE)
        )

        assertEquals("YouTube'a geçtin. Odaklanmaya devam etmek ister misin?", plan!!.content.text)
    }
}
