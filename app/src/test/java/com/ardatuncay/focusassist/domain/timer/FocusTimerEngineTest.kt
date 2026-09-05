package com.ardatuncay.focusassist.domain.timer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FocusTimerEngineTest {

    private fun engine(focusMinutes: Int = 25, breakMinutes: Int = 5) = FocusTimerEngine(
        focusDurationMillis = focusMinutes * 60_000L,
        breakDurationMillis = breakMinutes * 60_000L
    )

    @Test
    fun `start returns FOCUS phase with full remaining duration`() {
        val state = engine(focusMinutes = 25).start()

        assertEquals(TimerPhase.FOCUS, state.phase)
        assertEquals(25 * 60_000L, state.totalDurationMillis)
        assertEquals(25 * 60_000L, state.remainingMillis)
        assertEquals(1f, state.progressFraction)
        assertFalse(state.isFinished)
    }

    @Test
    fun `tick reduces remaining time by elapsed amount`() {
        val e = engine()
        val started = e.start()

        val ticked = e.tick(started, elapsedSinceLastTickMillis = 60_000L)

        assertEquals(started.totalDurationMillis - 60_000L, ticked.remainingMillis)
    }

    @Test
    fun `tick never goes below zero`() {
        val e = engine(focusMinutes = 1)
        val started = e.start()

        val ticked = e.tick(started, elapsedSinceLastTickMillis = 10 * 60_000L)

        assertEquals(0L, ticked.remainingMillis)
        assertTrue(ticked.isFinished)
    }

    @Test
    fun `progressFraction reflects remaining proportion, not elapsed`() {
        // GÖREV 6 (design-mockup karşılaştırma turu): halka dolu başlayıp süre azaldıkça azalıyor —
        // elapsed/total DEĞİL, remaining/total. Yarı yarıya simetrik olduğu için asıl yönü kanıtlamak
        // amacıyla asimetrik bir oran (%80 geçti, %20 kaldı) kullanılıyor.
        val e = engine(focusMinutes = 10)
        val started = e.start()

        val ticked = e.tick(started, elapsedSinceLastTickMillis = 8 * 60_000L) // %80'i geçti, %20 kaldı

        assertEquals(0.2f, ticked.progressFraction, 0.001f)
    }

    @Test
    fun `progressFraction is full at start and empty when finished`() {
        val e = engine(focusMinutes = 10)
        val started = e.start()
        val finished = e.tick(started, elapsedSinceLastTickMillis = 10 * 60_000L)

        assertEquals(1f, started.progressFraction, 0.001f)
        assertEquals(0f, finished.progressFraction, 0.001f)
    }

    @Test
    fun `finished FOCUS phase advances to BREAK with its own duration`() {
        val e = engine(focusMinutes = 25, breakMinutes = 5)
        val finished = e.tick(e.start(), elapsedSinceLastTickMillis = 25 * 60_000L)

        val next = e.advancePhaseIfFinished(finished)

        assertEquals(TimerPhase.BREAK, next.phase)
        assertEquals(5 * 60_000L, next.totalDurationMillis)
        assertEquals(5 * 60_000L, next.remainingMillis)
        assertFalse(next.isFinished)
    }

    @Test
    fun `finished BREAK phase does not auto-restart FOCUS`() {
        val e = engine(focusMinutes = 25, breakMinutes = 5)
        val breakState = TimerState(TimerPhase.BREAK, totalDurationMillis = 5 * 60_000L, remainingMillis = 0L)

        val next = e.advancePhaseIfFinished(breakState)

        // Guilt-free ilkesi: mola bitince otomatik yeni bir FOCUS başlamıyor, kullanıcı karar veriyor.
        assertEquals(TimerPhase.BREAK, next.phase)
        assertTrue(next.isFinished)
    }

    @Test
    fun `not-yet-finished state is returned unchanged by advancePhaseIfFinished`() {
        val e = engine()
        val started = e.start()

        val result = e.advancePhaseIfFinished(started)

        assertEquals(started, result)
    }

    @Test
    fun `adjustable durations are applied correctly for both phases`() {
        val e = engine(focusMinutes = 50, breakMinutes = 15)

        val focusState = e.start()
        val breakState = e.advancePhaseIfFinished(
            e.tick(focusState, elapsedSinceLastTickMillis = 50 * 60_000L)
        )

        assertEquals(50 * 60_000L, focusState.totalDurationMillis)
        assertEquals(15 * 60_000L, breakState.totalDurationMillis)
    }
}
