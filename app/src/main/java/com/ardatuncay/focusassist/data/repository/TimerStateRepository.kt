package com.ardatuncay.focusassist.data.repository

import com.ardatuncay.focusassist.data.local.dao.TimerStateDao
import com.ardatuncay.focusassist.data.local.entity.TimerStateEntity
import com.ardatuncay.focusassist.domain.timer.TimerPhase
import com.ardatuncay.focusassist.domain.timer.TimerState
import com.ardatuncay.focusassist.domain.timer.TimerStateReconstructor

data class RestoredTimer(
    val state: TimerState,
    val focusDurationMillis: Long,
    val breakDurationMillis: Long
)

/**
 * Faz 4 güvenilirlik düzeltmesi: [com.ardatuncay.focusassist.ui.focus.FocusViewModel]'in bellekteki
 * ticker'ının yanı sıra, aktif fazın başlangıcını Room'a yazar ki uygulama process death sonrası
 * yeniden açıldığında (veya sadece arka plandan) doğru kalan süre yeniden kurulabilsin.
 *
 * Sadece FAZ BAŞLANGICINDA yazılır (bkz. `save`), her tick'te DEĞİL — kalan süre her zaman
 * (şimdi - başlangıç) hesabından türetilebildiği için gereksiz Room yazımından kaçınılıyor.
 */
class TimerStateRepository(private val dao: TimerStateDao) {

    suspend fun save(phase: TimerPhase, phaseStartedAtMillis: Long, focusDurationMillis: Long, breakDurationMillis: Long) {
        dao.upsert(
            TimerStateEntity(
                phase = phase.name,
                phaseStartedAtMillis = phaseStartedAtMillis,
                focusDurationMillis = focusDurationMillis,
                breakDurationMillis = breakDurationMillis
            )
        )
    }

    suspend fun clear() = dao.clear()

    /** Kalıcı state yoksa VEYA zamanlayıcı (odak+mola) tamamen bitmişse null döner. */
    suspend fun restore(nowMillis: Long = System.currentTimeMillis()): RestoredTimer? {
        val entity = dao.get() ?: return null
        val state = TimerStateReconstructor.reconstruct(
            persistedPhase = TimerPhase.valueOf(entity.phase),
            phaseStartedAtMillis = entity.phaseStartedAtMillis,
            focusDurationMillis = entity.focusDurationMillis,
            breakDurationMillis = entity.breakDurationMillis,
            nowMillis = nowMillis
        ) ?: return null
        return RestoredTimer(state, entity.focusDurationMillis, entity.breakDurationMillis)
    }
}
