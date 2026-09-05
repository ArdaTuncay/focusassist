package com.ardatuncay.focusassist.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Faz 4 güvenilirlik düzeltmesi: aktif zamanlayıcının (varsa) fazını ve o fazın başlangıç zamanını
 * kalıcı olarak saklar. Satır yoksa zamanlayıcı boşta demektir. `focusDurationMillis`/`breakDurationMillis`
 * oturum başında sabitlenip buraya kopyalanıyor (kullanıcı Ayarlar'ı sonradan değiştirse bile bu
 * oturumun süreleri tutarlı kalsın diye) — TimerStateReconstructor bu değerlerden "şimdi - başlangıç"
 * hesabıyla kalan süreyi yeniden kurar.
 */
@Entity(tableName = "timer_state")
data class TimerStateEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val phase: String, // TimerPhase.name
    val phaseStartedAtMillis: Long,
    val focusDurationMillis: Long,
    val breakDurationMillis: Long,
    // design-mockup karşılaştırma turu (2026-09-05): gerçek pause/resume desteği. Paused iken
    // TimerStateReconstructor artık duvar saatine hiç bakmıyor (aksi halde duraklatılmış süre de
    // "geçmiş" sayılırdı) — sabit [pausedRemainingMillis]'i döndürüyor. Resume'da phaseStartedAtMillis
    // "şimdi - o ana kadar geçen süre" olacak şekilde YENİDEN yazılıyor (bkz. FocusViewModel.resumeTimer),
    // bu yüzden duraklatma sonrası restore'lar da doğru kalıyor.
    val isPaused: Boolean = false,
    val pausedRemainingMillis: Long? = null
) {
    companion object {
        const val SINGLETON_ID = 0
    }
}
