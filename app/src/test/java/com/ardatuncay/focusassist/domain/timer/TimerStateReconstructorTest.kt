package com.ardatuncay.focusassist.domain.timer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerStateReconstructorTest {

    private val focusMillis = 25 * 60_000L
    private val breakMillis = 5 * 60_000L

    @Test
    fun `still mid-FOCUS - 3 minutes into a 25 minute focus session`() {
        val startedAt = 0L
        val now = 3 * 60_000L

        val state = TimerStateReconstructor.reconstruct(
            persistedPhase = TimerPhase.FOCUS,
            phaseStartedAtMillis = startedAt,
            focusDurationMillis = focusMillis,
            breakDurationMillis = breakMillis,
            nowMillis = now
        )

        assertEquals(TimerPhase.FOCUS, state?.phase)
        assertEquals(focusMillis - 3 * 60_000L, state?.remainingMillis)
    }

    @Test
    fun `still mid-BREAK - 3 minutes after a 25 minute focus session ended, into a 5 minute break`() {
        val startedAt = 0L
        val now = focusMillis + 3 * 60_000L // FOCUS bitmiş, BREAK'in 3. dakikasındayız

        val state = TimerStateReconstructor.reconstruct(
            persistedPhase = TimerPhase.FOCUS, // son kaydedilen faz hâlâ FOCUS (ticker çalışmadı)
            phaseStartedAtMillis = startedAt,
            focusDurationMillis = focusMillis,
            breakDurationMillis = breakMillis,
            nowMillis = now
        )

        assertEquals(TimerPhase.BREAK, state?.phase)
        assertEquals(breakMillis - 3 * 60_000L, state?.remainingMillis)
    }

    @Test
    fun `both phases fully elapsed - app reopened the next day - returns null (idle)`() {
        val startedAt = 0L
        val now = focusMillis + breakMillis + TimeUnitDays(1) // ertesi gün

        val state = TimerStateReconstructor.reconstruct(
            persistedPhase = TimerPhase.FOCUS,
            phaseStartedAtMillis = startedAt,
            focusDurationMillis = focusMillis,
            breakDurationMillis = breakMillis,
            nowMillis = now
        )

        assertNull(state)
    }

    @Test
    fun `persisted phase already BREAK and still running`() {
        val breakStartedAt = 1_000_000L
        val now = breakStartedAt + 60_000L // 1 dakika geçti

        val state = TimerStateReconstructor.reconstruct(
            persistedPhase = TimerPhase.BREAK,
            phaseStartedAtMillis = breakStartedAt,
            focusDurationMillis = focusMillis,
            breakDurationMillis = breakMillis,
            nowMillis = now
        )

        assertEquals(TimerPhase.BREAK, state?.phase)
        assertEquals(breakMillis - 60_000L, state?.remainingMillis)
    }

    @Test
    fun `persisted phase BREAK and already elapsed returns null`() {
        val breakStartedAt = 0L
        val now = breakMillis + 60_000L

        val state = TimerStateReconstructor.reconstruct(
            persistedPhase = TimerPhase.BREAK,
            phaseStartedAtMillis = breakStartedAt,
            focusDurationMillis = focusMillis,
            breakDurationMillis = breakMillis,
            nowMillis = now
        )

        assertNull(state)
    }

    @Test
    fun `exactly at focus boundary cascades into a fresh BREAK`() {
        val startedAt = 0L
        val now = focusMillis // tam odak süresi kadar geçti

        val state = TimerStateReconstructor.reconstruct(
            persistedPhase = TimerPhase.FOCUS,
            phaseStartedAtMillis = startedAt,
            focusDurationMillis = focusMillis,
            breakDurationMillis = breakMillis,
            nowMillis = now
        )

        assertEquals(TimerPhase.BREAK, state?.phase)
        assertEquals(breakMillis, state?.remainingMillis)
        assertTrue(state != null && !state.isFinished)
    }

    @Test
    fun `reconstructed non-null state never reports isFinished`() {
        // reconstruct() ya remaining>0 olan bir state ya da null döndürür — hiçbir zaman
        // "bitmiş görünen" bir state döndürmemeli (UI'ın "sanki hâlâ sürüyormuş gibi" göstermesini önler).
        val startedAt = 0L
        val now = focusMillis + breakMillis - 1 // mola bitmesine 1ms kalmış

        val state = TimerStateReconstructor.reconstruct(
            persistedPhase = TimerPhase.FOCUS,
            phaseStartedAtMillis = startedAt,
            focusDurationMillis = focusMillis,
            breakDurationMillis = breakMillis,
            nowMillis = now
        )

        assertTrue(state != null && !state.isFinished)
    }

    @Test
    fun `paused state ignores wall clock entirely and returns the frozen remaining time`() {
        // design-mockup karşılaştırma turu: duraklatılmışken ne kadar duvar-saati zamanı geçtiği
        // (bu testte kasıtlı olarak devasa bir değer) sonucu HİÇ etkilememeli.
        val state = TimerStateReconstructor.reconstruct(
            persistedPhase = TimerPhase.FOCUS,
            phaseStartedAtMillis = 0L,
            focusDurationMillis = focusMillis,
            breakDurationMillis = breakMillis,
            isPaused = true,
            pausedRemainingMillis = 7 * 60_000L,
            nowMillis = focusMillis * 100 // aşırı uzun bir süre geçmiş olsun
        )

        assertEquals(TimerPhase.FOCUS, state?.phase)
        assertEquals(7 * 60_000L, state?.remainingMillis)
        assertTrue(state != null && !state.isFinished)
    }

    @Test
    fun `paused state with null pausedRemainingMillis falls back to the full phase duration`() {
        val state = TimerStateReconstructor.reconstruct(
            persistedPhase = TimerPhase.BREAK,
            phaseStartedAtMillis = 0L,
            focusDurationMillis = focusMillis,
            breakDurationMillis = breakMillis,
            isPaused = true,
            pausedRemainingMillis = null,
            nowMillis = 60_000L
        )

        assertEquals(breakMillis, state?.remainingMillis)
    }

    private fun TimeUnitDays(days: Long) = days * 24 * 60 * 60 * 1000
}
