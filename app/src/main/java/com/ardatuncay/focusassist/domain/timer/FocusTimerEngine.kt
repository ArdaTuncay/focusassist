package com.ardatuncay.focusassist.domain.timer

/**
 * Odak/mola geçişlerini yöneten saf durum makinesi — Android/Compose'a bağımsız, unit test edilebilir
 * (bkz. roadmap.md Faz 4: "sade ve güvenilir" zamanlayıcı, karmaşık animasyon değil).
 *
 * Akış: FOCUS süresi biterse otomatik BREAK'e geçer (kullanıcıya nazik bir "mola zamanı" deneyimi
 * sunmak için). BREAK süresi bitince OTOMATİK yeni bir FOCUS BAŞLATMAZ — kullanıcı ne zaman hazır
 * olduğuna kendi karar verir (guilt-free ilkesi: zamanlayıcı kullanıcıyı zorlamaz).
 */
class FocusTimerEngine(
    private val focusDurationMillis: Long,
    private val breakDurationMillis: Long
) {
    fun start(): TimerState = TimerState(
        phase = TimerPhase.FOCUS,
        totalDurationMillis = focusDurationMillis,
        remainingMillis = focusDurationMillis
    )

    fun tick(current: TimerState, elapsedSinceLastTickMillis: Long): TimerState {
        require(elapsedSinceLastTickMillis >= 0) { "elapsedSinceLastTickMillis negatif olamaz" }
        val newRemaining = (current.remainingMillis - elapsedSinceLastTickMillis).coerceAtLeast(0)
        return current.copy(remainingMillis = newRemaining)
    }

    /** [current] bitmediyse aynen döner. Bittiyse FOCUS -> BREAK'e geçer; BREAK bittiyse aynı (bitmiş) state kalır. */
    fun advancePhaseIfFinished(current: TimerState): TimerState {
        if (!current.isFinished) return current
        return when (current.phase) {
            TimerPhase.FOCUS -> TimerState(
                phase = TimerPhase.BREAK,
                totalDurationMillis = breakDurationMillis,
                remainingMillis = breakDurationMillis
            )
            TimerPhase.BREAK -> current
        }
    }
}
