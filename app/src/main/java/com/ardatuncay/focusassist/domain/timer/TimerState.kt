package com.ardatuncay.focusassist.domain.timer

enum class TimerPhase { FOCUS, BREAK }

data class TimerState(
    val phase: TimerPhase,
    val totalDurationMillis: Long,
    val remainingMillis: Long
) {
    val elapsedMillis: Long get() = totalDurationMillis - remainingMillis

    /**
     * 1f (yeni başladı, halka dolu) .. 0f (tamamlandı, halka boş) — GÖREV 6 (design-mockup
     * karşılaştırma turu): mockup'ta halka dolu başlayıp süre azaldıkça azalan bir geri sayım/
     * tükenme hissi veriyordu (elapsed/total DEĞİL, remaining/total). Bilinçli bir davranış
     * değişikliği — CircularTimerView'a hiç dokunulmadı, sadece bu hesaplama değişti.
     */
    val progressFraction: Float get() =
        if (totalDurationMillis <= 0) 0f else (remainingMillis.toFloat() / totalDurationMillis).coerceIn(0f, 1f)

    val isFinished: Boolean get() = remainingMillis <= 0
}
