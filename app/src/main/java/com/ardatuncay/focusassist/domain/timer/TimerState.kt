package com.ardatuncay.focusassist.domain.timer

enum class TimerPhase { FOCUS, BREAK }

data class TimerState(
    val phase: TimerPhase,
    val totalDurationMillis: Long,
    val remainingMillis: Long
) {
    val elapsedMillis: Long get() = totalDurationMillis - remainingMillis

    /** 0f (yeni başladı) .. 1f (tamamlandı) — dairesel zamanlayıcının dolum oranı. */
    val progressFraction: Float get() =
        if (totalDurationMillis <= 0) 0f else (elapsedMillis.toFloat() / totalDurationMillis).coerceIn(0f, 1f)

    val isFinished: Boolean get() = remainingMillis <= 0
}
