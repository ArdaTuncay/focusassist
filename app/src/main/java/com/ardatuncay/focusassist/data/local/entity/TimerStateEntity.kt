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
    val breakDurationMillis: Long
) {
    companion object {
        const val SINGLETON_ID = 0
    }
}
